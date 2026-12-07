package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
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

class EstadoSolicitudesAceptacionTest {

    @Test
    void elMedicoVeElEstadoActualizadoYSuAgenda() {
        SolicitudPruebaRepositoryMemoria solicitudes = new SolicitudPruebaRepositoryMemoria();
        DoctorRepositoryMemoria doctores = new DoctorRepositoryMemoria();
        CitaRepositoryMemoria citas = new CitaRepositoryMemoria();
        RegistroRealizacionRepositoryMemoria registros =
                new RegistroRealizacionRepositoryMemoria();
        ParametrosMaestrosRepositoryMemoria parametros =
                new ParametrosMaestrosRepositoryMemoria();
        AuditoriaStub auditoria = new AuditoriaStub();
        EstadoSolicitudesService servicio = new EstadoSolicitudesServiceImpl(solicitudes,
                doctores, citas, registros, parametros, auditoria);

        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setDni("00000002B");
        doctor.setNombre("Médico");
        doctor.setApellidos("Demo");
        doctores.save(doctor);

        Paciente paciente = new Paciente();
        paciente.setId(1L);
        paciente.setDni("00000001A");
        paciente.setNombre("Paciente");
        paciente.setApellidos("Demo");

        TipoPrueba tipo = new TipoPrueba();
        tipo.setId(1L);
        tipo.setNombre("Radiografía de tórax");

        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setDoctor(doctor);
        solicitud.setPaciente(paciente);
        solicitud.setTipoPrueba(tipo);
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);
        solicitud.setPrioridad(Prioridad.ORDINARIA);
        solicitud.setFechaSolicitud(Instant.parse("2026-11-20T09:00:00Z"));
        solicitud.setIndicacionClinica("Indicación ficticia");
        solicitud.setJustificacion("Justificación ficticia");
        solicitud = solicitudes.save(solicitud);

        LocalDate lunes = LocalDate.of(2026, 11, 30);
        citas.save(new Cita(null, lunes, LocalTime.of(8, 0), "CONFIRMADA", paciente, doctor));
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(8, 0), LocalTime.of(10, 0), 30, true));

        Usuario medico = new Usuario("u-medico", "medico", "Médico",
                "00000002B", EnumSet.of(Rol.MEDICO));
        Usuario administrativo = new Usuario("u-adm", "admision", "Admisión",
                EnumSet.of(Rol.ADMINISTRATIVO));

        SolicitudEstado antes = servicio.listarMisSolicitudes(medico).get(0);
        assertEquals(EstadoSolicitud.PENDIENTE, antes.getEstado());

        SolicitudEstado despues = servicio.actualizarEstado(administrativo, solicitud.getId(),
                EstadoSolicitud.CITADA);
        assertEquals(EstadoSolicitud.CITADA, despues.getEstado());
        assertEquals(EstadoSolicitud.CITADA,
                servicio.listarMisSolicitudes(medico).get(0).getEstado());

        HuecoAgenda agenda = servicio.listarDisponibilidadAgenda(medico, lunes, lunes).get(0);
        assertEquals(4, agenda.getSlotsTotales());
        assertEquals(1, agenda.getSlotsOcupados());
        assertFalse(agenda.getHorasLibres().isEmpty());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|LECTURA_AGENDA")));
    }
}
