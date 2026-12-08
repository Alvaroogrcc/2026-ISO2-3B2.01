package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.catalogo.CatalogoPruebasStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.integracion.stubs.hce.ServicioHCEStub;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.DoctorRepositoryMemoria;
import es.sescam.servidor.repository.PacienteRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.SolicitudPruebaService;
import es.sescam.servidor.service.SolicitudPruebaServiceImpl;

class PrescribirPruebasServiceTest {

    private SolicitudPruebaRepositoryMemoria solicitudes;
    private PacienteRepositoryMemoria pacientes;
    private DoctorRepositoryMemoria doctores;
    private ServicioHCEStub hce;
    private AuditoriaStub auditoria;
    private SolicitudPruebaService servicio;
    private Paciente paciente;
    private Paciente inactivo;
    private Doctor doctor;
    private Usuario medico;
    private Usuario administrativo;
    private Usuario administrador;

    @BeforeEach
    void setUp() {
        solicitudes = new SolicitudPruebaRepositoryMemoria();
        pacientes = new PacienteRepositoryMemoria();
        doctores = new DoctorRepositoryMemoria();
        hce = new ServicioHCEStub();
        auditoria = new AuditoriaStub();
        servicio = new SolicitudPruebaServiceImpl(solicitudes, pacientes, doctores,
                new CatalogoPruebasStub(), hce, auditoria);

        paciente = pacientes.save(new Paciente(null, "Ana", "Lopez", "123", null, null, null, null, null));
        inactivo = pacientes.save(new Paciente(null, "Luis", "Perez", "456", null, null, null, null, null));
        inactivo.setFechaBaja(java.time.LocalDate.now());
        pacientes.save(inactivo);
        doctor = doctores.save(new Doctor(null, "Marta", "Sanchez", "789", "C-1", "Radio", null, null));
        medico = new Usuario("med-1", "med", "Med", EnumSet.of(Rol.MEDICO));
        administrativo = new Usuario("adm-1", "adm", "Adm", EnumSet.of(Rol.ADMINISTRATIVO));
        administrador = new Usuario("sys-1", "sys", "Sys", EnumSet.of(Rol.ADMINISTRADOR_SISTEMA));
    }

    @Test
    void prescribirNormalAplicaCatalogoAuditaYEnviaHce() {
        SolicitudPrueba guardada = servicio.prescribir(medico, solicitud(paciente, doctor, 1L,
                Prioridad.URGENTE, "  Dolor torácico  ", "  Descartar neumonía  ", false));

        assertNotNull(guardada.getId());
        assertEquals(EstadoSolicitud.PENDIENTE, guardada.getEstado());
        assertNotNull(guardada.getFechaSolicitud());
        assertEquals("Dolor torácico", guardada.getIndicacionClinica());
        assertEquals("Descartar neumonía", guardada.getJustificacion());
        assertEquals("No requiere preparación previa.", guardada.getPreparacionPrevia());
        assertEquals(false, guardada.getUsoContraste());
        assertEquals(false, guardada.getRequiereConsentimientoInformado());
        assertEquals(CatalogoPruebasStub.VERSION, guardada.getVersionCatalogo());
        assertEquals("med", guardada.getUsuarioValidador());
        assertEquals(1, hce.getSolicitudesEnviadas().size());
        assertTrue(auditoria.getEventos().get(0).contains("PRESCRIPCION"));
    }

    @Test
    void prescribirConConsentimientoExigeAceptacion() {
        SolicitudPrueba sinConsentimiento = solicitud(paciente, doctor, 2L,
                Prioridad.PREFERENTE, "Dolor abdominal", "Estudio de masa", false);
        assertThrows(ValidacionIncorrecta.class, () -> servicio.prescribir(medico, sinConsentimiento));
        assertTrue(hce.getSolicitudesEnviadas().isEmpty());

        SolicitudPrueba conConsentimiento = solicitud(paciente, doctor, 2L,
                Prioridad.PREFERENTE, "Dolor abdominal", "Estudio de masa", true);
        SolicitudPrueba guardada = servicio.prescribir(medico, conConsentimiento);

        assertEquals(true, guardada.getUsoContraste());
        assertEquals(true, guardada.getRequiereConsentimientoInformado());
        assertEquals(1, hce.getSolicitudesEnviadas().size());
    }

    @Test
    void prescribirValidaPrioridadIndicacionYJustificacion() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.prescribir(medico, null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.prescribir(medico,
                solicitud(paciente, doctor, 1L, null, "Indicación", "Justificación", false)));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.prescribir(medico,
                solicitud(paciente, doctor, 1L, Prioridad.ORDINARIA, null, "Justificación", false)));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.prescribir(medico,
                solicitud(paciente, doctor, 1L, Prioridad.ORDINARIA, "  ", "Justificación", false)));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.prescribir(medico,
                solicitud(paciente, doctor, 1L, Prioridad.ORDINARIA, "Indicación", null, false)));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.prescribir(medico,
                solicitud(paciente, doctor, 1L, Prioridad.ORDINARIA, "Indicación", "  ", false)));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    void prescribirResuelvePacienteMedicoYTipoPrueba() {
        SolicitudPrueba sinPaciente = solicitud(null, doctor, 1L, Prioridad.ORDINARIA, "I", "J", false);
        assertThrows(EntidadNoEncontrada.class, () -> servicio.prescribir(medico, sinPaciente));

        SolicitudPrueba pacienteSinId = solicitud(new Paciente(), doctor, 1L, Prioridad.ORDINARIA, "I", "J", false);
        assertThrows(EntidadNoEncontrada.class, () -> servicio.prescribir(medico, pacienteSinId));

        SolicitudPrueba pacienteInexistente = solicitud(
                new Paciente(99L, "X", "Y", "999", null, null, null, null, null), doctor, 1L,
                Prioridad.ORDINARIA, "I", "J", false);
        assertThrows(EntidadNoEncontrada.class, () -> servicio.prescribir(medico, pacienteInexistente));

        SolicitudPrueba pacienteInactivo = solicitud(inactivo, doctor, 1L, Prioridad.ORDINARIA, "I", "J", false);
        assertThrows(ValidacionIncorrecta.class, () -> servicio.prescribir(medico, pacienteInactivo));

        SolicitudPrueba sinMedico = solicitud(paciente, null, 1L, Prioridad.ORDINARIA, "I", "J", false);
        assertThrows(EntidadNoEncontrada.class, () -> servicio.prescribir(medico, sinMedico));

        SolicitudPrueba medicoSinId = solicitud(paciente, new Doctor(), 1L, Prioridad.ORDINARIA, "I", "J", false);
        assertThrows(EntidadNoEncontrada.class, () -> servicio.prescribir(medico, medicoSinId));

        SolicitudPrueba medicoInexistente = solicitud(paciente,
                new Doctor(99L, "X", "Y", "999", "C-9", "Radio", null, null), 1L,
                Prioridad.ORDINARIA, "I", "J", false);
        assertThrows(EntidadNoEncontrada.class, () -> servicio.prescribir(medico, medicoInexistente));

        SolicitudPrueba sinTipo = solicitud(paciente, doctor, null, Prioridad.ORDINARIA, "I", "J", false);
        assertThrows(EntidadNoEncontrada.class, () -> servicio.prescribir(medico, sinTipo));

        SolicitudPrueba tipoSinId = solicitud(paciente, doctor, 1L, Prioridad.ORDINARIA, "I", "J", false);
        tipoSinId.setTipoPrueba(new TipoPrueba());
        assertThrows(EntidadNoEncontrada.class, () -> servicio.prescribir(medico, tipoSinId));

        SolicitudPrueba tipoInexistente = solicitud(paciente, doctor, 99L, Prioridad.ORDINARIA, "I", "J", false);
        assertThrows(EntidadNoEncontrada.class, () -> servicio.prescribir(medico, tipoInexistente));
    }

    @Test
    void prescribirSoloPermiteMedicos() {
        SolicitudPrueba solicitud = solicitud(paciente, doctor, 1L, Prioridad.ORDINARIA, "I", "J", false);

        assertThrows(AccesoDenegado.class, () -> servicio.prescribir(null, solicitud));
        assertThrows(AccesoDenegado.class, () -> servicio.prescribir(administrativo, solicitud));
        assertThrows(AccesoDenegado.class, () -> servicio.prescribir(administrador, solicitud));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    void listarPendientesFiltraYValidaRol() {
        servicio.prescribir(medico, solicitud(paciente, doctor, 1L, Prioridad.ORDINARIA, "I", "J", false));
        SolicitudPrueba citada = solicitud(paciente, doctor, 1L, Prioridad.ORDINARIA, "I", "J", false);
        citada.setEstado(EstadoSolicitud.CITADA);
        solicitudes.save(citada);

        assertEquals(1, servicio.listarPendientes(medico).size());
        assertEquals(1, servicio.listarPendientes(administrativo).size());
        assertEquals(1, servicio.listarPendientes(administrador).size());
        assertThrows(AccesoDenegado.class, () -> servicio.listarPendientes(null));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPendientes(new Usuario("x", "x", "X", EnumSet.noneOf(Rol.class))));
    }

    @Test
    void obtenerPorIdValidaRolEIdentificador() {
        SolicitudPrueba guardada = servicio.prescribir(medico,
                solicitud(paciente, doctor, 1L, Prioridad.ORDINARIA, "I", "J", false));

        assertEquals(guardada.getId(), servicio.obtenerPorId(administrativo, guardada.getId()).orElseThrow().getId());
        assertTrue(servicio.obtenerPorId(administrador, 99L).isEmpty());
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerPorId(medico, null));
        assertThrows(AccesoDenegado.class, () -> servicio.obtenerPorId(null, 1L));
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerPorId(new Usuario("x", "x", "X", EnumSet.noneOf(Rol.class)), 1L));
    }

    @Test
    void listarTiposPruebaValidaRolYDevuelveCatalogo() {
        List<TipoPrueba> tipos = servicio.listarTiposPrueba(medico);

        assertEquals(3, tipos.size());
        assertEquals(3, servicio.listarTiposPrueba(administrativo).size());
        assertFalse(tipos.isEmpty());
        assertThrows(AccesoDenegado.class, () -> servicio.listarTiposPrueba(null));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarTiposPrueba(new Usuario("x", "x", "X", EnumSet.noneOf(Rol.class))));
    }

    private SolicitudPrueba solicitud(Paciente paciente, Doctor doctor, Long tipoId, Prioridad prioridad,
                                      String indicacion, String justificacion, boolean consentimiento) {
        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setPaciente(paciente);
        solicitud.setDoctor(doctor);
        if (tipoId != null) {
            TipoPrueba tipo = new TipoPrueba();
            tipo.setId(tipoId);
            solicitud.setTipoPrueba(tipo);
        }
        solicitud.setPrioridad(prioridad);
        solicitud.setIndicacionClinica(indicacion);
        solicitud.setJustificacion(justificacion);
        solicitud.setConsentimientoInformadoAceptado(consentimiento);
        return solicitud;
    }
}
