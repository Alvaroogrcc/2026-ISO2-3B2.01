package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.Instant;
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
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.HuecoAgenda;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudEstado;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.DoctorRepositoryMemoria;
import es.sescam.servidor.repository.ParametrosMaestrosRepositoryMemoria;
import es.sescam.servidor.repository.RegistroRealizacionRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.EstadoSolicitudesService;
import es.sescam.servidor.service.EstadoSolicitudesServiceImpl;

/**
 * Aceptación CU-08: consulta del estado de solicitudes y agendas.
 */
class CU08EstadoSolicitudesAceptacionTest {

    private static final LocalDate LUNES = LocalDate.of(2026, 11, 30);

    private SolicitudPruebaRepositoryMemoria solicitudes;
    private DoctorRepositoryMemoria doctores;
    private CitaRepositoryMemoria citas;
    private ParametrosMaestrosRepositoryMemoria parametros;
    private AuditoriaStub auditoria;
    private EstadoSolicitudesService servicio;
    private Doctor doctor;
    private SolicitudPrueba solicitud;
    private Usuario medico;
    private Usuario administrativo;

    @BeforeEach
    void setUp() {
        solicitudes = new SolicitudPruebaRepositoryMemoria();
        doctores = new DoctorRepositoryMemoria();
        citas = new CitaRepositoryMemoria();
        parametros = new ParametrosMaestrosRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new EstadoSolicitudesServiceImpl(solicitudes, doctores, citas,
                new RegistroRealizacionRepositoryMemoria(), parametros, auditoria);

        doctor = SoporteAceptacion.doctor(1L, "00000002B");
        doctores.save(doctor);
        Paciente paciente = SoporteAceptacion.paciente(1L, "00000001A");
        TipoPrueba tipo = new TipoPrueba(10L, "Radiografía de tórax", null, "Sala RX-1", 30,
                null, false, false, null, Prioridad.ORDINARIA, true);

        solicitud = solicitudes.save(new SolicitudPrueba(null,
                Instant.parse("2026-11-20T09:00:00Z"), Prioridad.ORDINARIA,
                "Indicación clínica ficticia", "Justificación clínica ficticia",
                EstadoSolicitud.PENDIENTE, paciente, doctor, tipo, false, null, false, false,
                "v1", "medico-demo"));
        citas.save(new Cita(null, LUNES, LocalTime.of(8, 0), "CONFIRMADA", paciente, doctor));
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY, LocalTime.of(8, 0),
                LocalTime.of(10, 0), 30, true));

        medico = SoporteAceptacion.usuarioConDni("u-med-1", "00000002B", Rol.MEDICO);
        administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
    }

    @Test
    void elMedicoVeElEstadoActualizadoYSuAgenda() {
        SolicitudEstado antes = servicio.listarMisSolicitudes(medico).get(0);
        assertEquals(EstadoSolicitud.PENDIENTE, antes.getEstado());
        assertEquals(solicitud.getId(), antes.getSolicitudId());

        SolicitudEstado despues = servicio.actualizarEstado(administrativo, solicitud.getId(),
                EstadoSolicitud.CITADA);
        assertEquals(EstadoSolicitud.CITADA, despues.getEstado());
        assertEquals(EstadoSolicitud.CITADA,
                servicio.obtenerDetalle(medico, solicitud.getId()).getEstado());

        HuecoAgenda agenda = servicio.listarDisponibilidadAgenda(medico, LUNES, LUNES).get(0);
        assertEquals(4, agenda.getSlotsTotales());
        assertEquals(1, agenda.getSlotsOcupados());
        assertFalse(agenda.getHorasLibres().isEmpty());

        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|LECTURA")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|CAMBIO_ESTADO")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|LECTURA_AGENDA")));
    }

    @Test
    void aplicaElControlDeAccesoYLasValidaciones() {
        Doctor otroDoctor = SoporteAceptacion.doctor(2L, "00000003C");
        doctores.save(otroDoctor);
        Usuario otroMedico = SoporteAceptacion.usuarioConDni("u-med-2", "00000003C", Rol.MEDICO);

        assertThrows(AccesoDenegado.class, () -> servicio.listarMisSolicitudes(administrativo));
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerDetalle(otroMedico, solicitud.getId()));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.obtenerDetalle(medico, null));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.obtenerDetalle(medico, 999L));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.actualizarEstado(administrativo, solicitud.getId(),
                        EstadoSolicitud.REALIZADA));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.actualizarEstado(administrativo, null, EstadoSolicitud.CITADA));
        assertThrows(AccesoDenegado.class,
                () -> servicio.actualizarEstado(medico, solicitud.getId(),
                        EstadoSolicitud.CITADA));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico, LUNES, LUNES.minusDays(1)));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico, null, LUNES));
    }
}
