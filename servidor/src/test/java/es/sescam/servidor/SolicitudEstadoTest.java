package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudEstado;

class SolicitudEstadoTest {

    @Test
    void constructorVacioYGettersSetters() {
        SolicitudEstado estado = new SolicitudEstado();
        assertNull(estado.getSolicitudId());
        estado.setSolicitudId(1L);
        estado.setPacienteId(2L);
        estado.setPacienteNombre("Paciente Demo");
        estado.setTipoPruebaId(3L);
        estado.setTipoPruebaNombre("TAC");
        estado.setPrioridad(Prioridad.URGENTE);
        estado.setEstado(EstadoSolicitud.CITADA);
        Instant fecha = Instant.parse("2026-11-20T09:00:00Z");
        estado.setFechaSolicitud(fecha);
        estado.setCitaId(4L);
        estado.setFechaCita(LocalDate.of(2026, 11, 30));
        estado.setHoraCita(LocalTime.of(8, 30));
        estado.setEstadoCita("CONFIRMADA");
        assertEquals(1L, estado.getSolicitudId());
        assertEquals(2L, estado.getPacienteId());
        assertEquals("Paciente Demo", estado.getPacienteNombre());
        assertEquals(3L, estado.getTipoPruebaId());
        assertEquals("TAC", estado.getTipoPruebaNombre());
        assertEquals(Prioridad.URGENTE, estado.getPrioridad());
        assertEquals(EstadoSolicitud.CITADA, estado.getEstado());
        assertEquals(fecha, estado.getFechaSolicitud());
        assertEquals(4L, estado.getCitaId());
        assertEquals(LocalDate.of(2026, 11, 30), estado.getFechaCita());
        assertEquals(LocalTime.of(8, 30), estado.getHoraCita());
        assertEquals("CONFIRMADA", estado.getEstadoCita());
    }

    @Test
    void constructorCompleto() {
        Instant fecha = Instant.parse("2026-11-20T09:00:00Z");
        SolicitudEstado estado = new SolicitudEstado(1L, 2L, "Paciente", 3L, "RX",
                Prioridad.ORDINARIA, EstadoSolicitud.PENDIENTE, fecha, null, null, null, null);
        assertEquals(1L, estado.getSolicitudId());
        assertEquals("RX", estado.getTipoPruebaNombre());
        assertEquals(EstadoSolicitud.PENDIENTE, estado.getEstado());
        assertEquals(fecha, estado.getFechaSolicitud());
        assertNull(estado.getCitaId());
    }
}
