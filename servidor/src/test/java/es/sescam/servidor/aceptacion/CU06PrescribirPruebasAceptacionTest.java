package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.EnumSet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.catalogo.CatalogoPruebasStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.hce.ServicioHCEStub;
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
    private Paciente paciente;
    private Doctor doctor;
    private Usuario medico;

    @BeforeEach
    void setUp() {
        hce = new ServicioHCEStub();
        auditoria = new AuditoriaStub();
        PacienteRepositoryMemoria pacientes = new PacienteRepositoryMemoria();
        DoctorRepositoryMemoria doctores = new DoctorRepositoryMemoria();
        servicio = new SolicitudPruebaServiceImpl(new SolicitudPruebaRepositoryMemoria(), pacientes,
                doctores, new CatalogoPruebasStub(), hce, auditoria);

        paciente = pacientes.save(new Paciente(null, "Ana", "Lopez", "123", null, null, null, null, null));
        doctor = doctores.save(new Doctor(null, "Marta", "Sanchez", "789", "C-1", "Radio", null, null));
        medico = SoporteAceptacion.usuario("med-1", Rol.MEDICO);
    }

    @Test
    void prescribirAplicaCatalogoYEnviaHce() {
        SolicitudPrueba guardada = servicio.prescribir(medico,
                nuevaSolicitud(1L, false, Prioridad.URGENTE));

        assertNotNull(guardada.getId());
        assertEquals(EstadoSolicitud.PENDIENTE, guardada.getEstado());
        assertNotNull(guardada.getFechaSolicitud());
        assertEquals(CatalogoPruebasStub.VERSION, guardada.getVersionCatalogo());
        assertEquals("med-1", guardada.getUsuarioValidador());
        assertEquals(1, hce.getSolicitudesEnviadas().size());
        assertEquals(true, auditoria.getEventos().stream().anyMatch(e -> e.contains("PRESCRIPCION")));
    }

    @Test
    void consentimientoInformadoYControlDeAcceso() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.prescribir(medico, nuevaSolicitud(2L, false, Prioridad.PREFERENTE)));
        assertEquals(true, hce.getSolicitudesEnviadas().isEmpty());

        SolicitudPrueba conConsentimiento = servicio.prescribir(medico,
                nuevaSolicitud(2L, true, Prioridad.PREFERENTE));
        assertEquals(true, conConsentimiento.getUsoContraste());
        assertEquals(true, conConsentimiento.getRequiereConsentimientoInformado());

        Usuario administrativo = SoporteAceptacion.usuario("adm-1", Rol.ADMINISTRATIVO);
        assertThrows(AccesoDenegado.class,
                () -> servicio.prescribir(administrativo, nuevaSolicitud(1L, false, Prioridad.ORDINARIA)));
    }

    private SolicitudPrueba nuevaSolicitud(Long tipoId, boolean consentimiento, Prioridad prioridad) {
        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setPaciente(paciente);
        solicitud.setDoctor(doctor);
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
