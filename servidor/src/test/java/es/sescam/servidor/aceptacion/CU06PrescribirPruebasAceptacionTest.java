package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
import es.sescam.servidor.service.SolicitudPruebaServiceImpl;

/**
 * Aceptación CU-06: prescripción de pruebas diagnósticas por el médico.
 */
class CU06PrescribirPruebasAceptacionTest {

    private SolicitudPruebaServiceImpl servicio;
    private ServicioHCEStub hce;
    private AuditoriaStub auditoria;
    private PacienteRepositoryMemoria pacientes;
    private DoctorRepositoryMemoria doctores;
    private Paciente paciente;
    private Doctor doctor;
    private Usuario medico;

    @BeforeEach
    void setUp() {
        hce = new ServicioHCEStub();
        auditoria = new AuditoriaStub();
        pacientes = new PacienteRepositoryMemoria();
        doctores = new DoctorRepositoryMemoria();
        servicio = new SolicitudPruebaServiceImpl(new SolicitudPruebaRepositoryMemoria(), pacientes,
                doctores, new CatalogoPruebasStub(), hce, auditoria);

        paciente = pacientes.save(new Paciente(null, "Ana", "Lopez", "123", null, null, null, null, null));
        doctor = doctores.save(new Doctor(null, "Marta", "Sanchez", "789", "C-1", "Radio", null, null));
        medico = SoporteAceptacion.usuario("med-1", Rol.MEDICO);
    }

    @Test
    @DisplayName("TC-CU-06-01 - Prescribir correctamente, aplicar catálogo y enviar a la HCE")
    void prescripcionCorrecta() {
        SolicitudPrueba guardada = servicio.prescribir(medico,
                nuevaSolicitud(1L, false, Prioridad.URGENTE, paciente, doctor));

        assertNotNull(guardada.getId());
        assertEquals(EstadoSolicitud.PENDIENTE, guardada.getEstado());
        assertNotNull(guardada.getFechaSolicitud());
        assertEquals(CatalogoPruebasStub.VERSION, guardada.getVersionCatalogo());
        assertEquals("med-1", guardada.getUsuarioValidador());
        assertEquals(1, hce.getSolicitudesEnviadas().size());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("PRESCRIPCION")));
    }

    @Test
    @DisplayName("TC-CU-06-02 - Se aplican preparación, contraste y consentimiento del catálogo")
    void aplicaAtributosDelCatalogo() {
        SolicitudPrueba conConsentimiento = servicio.prescribir(medico,
                nuevaSolicitud(2L, true, Prioridad.PREFERENTE, paciente, doctor));

        assertEquals(true, conConsentimiento.getUsoContraste());
        assertEquals(true, conConsentimiento.getRequiereConsentimientoInformado());
        assertEquals("Ayuno de 6 horas y analítica renal reciente.",
                conConsentimiento.getPreparacionPrevia());
    }

    @Test
    @DisplayName("TC-CU-06-03 - Un tipo con consentimiento obligatorio no se prescribe sin aceptarlo")
    void consentimientoObligatorio() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.prescribir(medico,
                nuevaSolicitud(2L, false, Prioridad.PREFERENTE, paciente, doctor)));
        assertTrue(hce.getSolicitudesEnviadas().isEmpty());
    }

    @Test
    @DisplayName("TC-CU-06-04 - El administrativo no prescribe")
    void administrativoNoPrescribe() {
        Usuario administrativo = SoporteAceptacion.usuario("adm-1", Rol.ADMINISTRATIVO);

        assertThrows(AccesoDenegado.class, () -> servicio.prescribir(administrativo,
                nuevaSolicitud(1L, false, Prioridad.ORDINARIA, paciente, doctor)));
    }

    @Test
    @DisplayName("TC-CU-06-05 - Un usuario nulo no prescribe")
    void usuarioNuloNoPrescribe() {
        assertThrows(AccesoDenegado.class, () -> servicio.prescribir(null,
                nuevaSolicitud(1L, false, Prioridad.ORDINARIA, paciente, doctor)));
    }

    @Test
    @DisplayName("TC-CU-06-06 - Prioridad nula rechazada")
    void prioridadNulaRechazada() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.prescribir(medico,
                nuevaSolicitud(1L, false, null, paciente, doctor)));
    }

    @Test
    @DisplayName("TC-CU-06-07 - Indicación clínica en blanco rechazada")
    void indicacionBlancaRechazada() {
        SolicitudPrueba solicitud = nuevaSolicitud(1L, false, Prioridad.ORDINARIA,
                paciente, doctor);
        solicitud.setIndicacionClinica(" ");

        assertThrows(ValidacionIncorrecta.class, () -> servicio.prescribir(medico, solicitud));
    }

    @Test
    @DisplayName("TC-CU-06-08 - Justificación en blanco rechazada")
    void justificacionBlancaRechazada() {
        SolicitudPrueba solicitud = nuevaSolicitud(1L, false, Prioridad.ORDINARIA,
                paciente, doctor);
        solicitud.setJustificacion(null);

        assertThrows(ValidacionIncorrecta.class, () -> servicio.prescribir(medico, solicitud));
    }

    @Test
    @DisplayName("TC-CU-06-09 - Paciente inexistente")
    void pacienteInexistente() {
        Paciente noGuardado = new Paciente(null, "Sin", "Registro", "999", null, null, null,
                null, null);

        assertThrows(EntidadNoEncontrada.class, () -> servicio.prescribir(medico,
                nuevaSolicitud(1L, false, Prioridad.ORDINARIA, noGuardado, doctor)));
    }

    @Test
    @DisplayName("TC-CU-06-10 - Paciente dado de baja")
    void pacienteInactivo() {
        Paciente inactivo = pacientes.save(new Paciente(null, "Baja", "Temporal", "456", null,
                null, null, null, null));
        inactivo.setFechaBaja(LocalDate.now());
        pacientes.save(inactivo);

        assertThrows(ValidacionIncorrecta.class, () -> servicio.prescribir(medico,
                nuevaSolicitud(1L, false, Prioridad.ORDINARIA, inactivo, doctor)));
    }

    @Test
    @DisplayName("TC-CU-06-11 - Médico inexistente")
    void medicoInexistente() {
        Doctor noGuardado = new Doctor(null, "Sin", "Registro", "000", "C-0", "Radio", null,
                null);

        assertThrows(EntidadNoEncontrada.class, () -> servicio.prescribir(medico,
                nuevaSolicitud(1L, false, Prioridad.ORDINARIA, paciente, noGuardado)));
    }

    @Test
    @DisplayName("TC-CU-06-12 - Tipo de prueba inexistente")
    void tipoInexistente() {
        assertThrows(EntidadNoEncontrada.class, () -> servicio.prescribir(medico,
                nuevaSolicitud(999L, false, Prioridad.ORDINARIA, paciente, doctor)));
    }

    @Test
    @DisplayName("TC-CU-06-13 - El médico lista las solicitudes pendientes")
    void listaPendientes() {
        servicio.prescribir(medico, nuevaSolicitud(1L, false, Prioridad.ORDINARIA,
                paciente, doctor));

        assertEquals(1, servicio.listarPendientes(medico).size());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("solicitudPrueba|LECTURA")));
    }

    @Test
    @DisplayName("TC-CU-06-14 - Identificador nulo en la consulta de solicitud")
    void obtenerIdNulo() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerPorId(medico, null));
    }

    @Test
    @DisplayName("TC-CU-06-15 - El médico lista el catálogo de pruebas")
    void listaCatalogo() {
        assertEquals(3, servicio.listarTiposPrueba(medico).size());
    }

    @Test
    @DisplayName("TC-CU-06-16 - Un paciente no consulta solicitudes pendientes")
    void pacienteNoListaPendientes() {
        Usuario pacienteSesion = SoporteAceptacion.usuario("pac-1", Rol.PACIENTE);

        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPendientes(pacienteSesion));
    }

    private SolicitudPrueba nuevaSolicitud(Long tipoId, boolean consentimiento, Prioridad prioridad,
            Paciente pacienteSolicitud, Doctor doctorSolicitud) {
        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setPaciente(pacienteSolicitud);
        solicitud.setDoctor(doctorSolicitud);
        TipoPrueba tipo = new TipoPrueba();
        tipo.setId(tipoId);
        solicitud.setTipoPrueba(tipo);
        solicitud.setPrioridad(prioridad);
        solicitud.setIndicacionClinica("Indicacion clinica de prueba");
        solicitud.setJustificacion("Justificacion clinica de prueba");
        solicitud.setConsentimientoInformadoAceptado(consentimiento);
        return solicitud;
    }
}
