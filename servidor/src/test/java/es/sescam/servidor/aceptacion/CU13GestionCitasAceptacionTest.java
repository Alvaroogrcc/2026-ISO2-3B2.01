package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.CitaService;
import es.sescam.servidor.service.CitaServiceImpl;

/**
 * Aceptación CU-13: gestión de citas (asignación, reprogramación y cancelación).
 */
class CU13GestionCitasAceptacionTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 11, 23);
    private static final LocalTime HORA = LocalTime.of(10, 0);

    private CitaRepositoryMemoria repositorio;
    private AuditoriaStub auditoria;
    private CitaService servicio;
    private Doctor doctor;
    private Usuario administrativo;

    @BeforeEach
    void setUp() {
        repositorio = new CitaRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new CitaServiceImpl(repositorio, auditoria);
        doctor = SoporteAceptacion.doctor(2L, "00000004D");
        administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
    }

    @Test
    void asignaReprogramaYCancelaLaCitaAuditandoCadaOperacion() {
        Cita pendiente = repositorio.save(cita("PENDIENTE"));

        Cita asignada = servicio.asignarCita(pendiente.getId(), FECHA, HORA, administrativo);
        assertEquals("CONFIRMADA", asignada.getEstado());
        assertEquals(FECHA, asignada.getFecha());
        assertEquals(HORA, asignada.getHora());

        Cita reprogramada = servicio.reprogramarCita(asignada.getId(), FECHA.plusDays(1),
                HORA.plusHours(1), administrativo);
        assertEquals(FECHA.plusDays(1), reprogramada.getFecha());
        assertEquals(HORA.plusHours(1), reprogramada.getHora());

        Cita cancelada = servicio.cancelarCita(reprogramada.getId(), administrativo);
        assertEquals("CANCELADA", cancelada.getEstado());

        assertEquals(3, auditoria.getEventos().size());
        assertTrue(auditoria.getEventos().get(0).contains("ASIGNAR"));
        assertTrue(auditoria.getEventos().get(1).contains("REPROGRAMAR"));
        assertTrue(auditoria.getEventos().get(2).contains("CANCELAR"));
    }

    @Test
    void aplicaElControlDeAccesoYLasValidaciones() {
        Cita pendiente = repositorio.save(cita("PENDIENTE"));
        Usuario medico = SoporteAceptacion.usuario("u-med-1", Rol.MEDICO);

        assertThrows(AccesoDenegado.class,
                () -> servicio.asignarCita(pendiente.getId(), FECHA, HORA, medico));
        assertThrows(AccesoDenegado.class,
                () -> servicio.cancelarCita(pendiente.getId(), null));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.asignarCita(null, FECHA, HORA, administrativo));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.asignarCita(pendiente.getId(), null, HORA, administrativo));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reprogramarCita(pendiente.getId(), FECHA, HORA, administrativo));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.cancelarCita(999L, administrativo));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.listarPorPaciente(null));

        servicio.asignarCita(pendiente.getId(), FECHA, HORA, administrativo);
        Cita segunda = repositorio.save(cita("PENDIENTE"));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.asignarCita(segunda.getId(), FECHA, HORA, administrativo));

        Cita yaCancelada = repositorio.save(cita("CANCELADA"));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.cancelarCita(yaCancelada.getId(), administrativo));
    }

    private Cita cita(String estado) {
        return new Cita(null, null, null, estado,
                SoporteAceptacion.paciente(1L, "00000001A"), doctor);
    }
}
