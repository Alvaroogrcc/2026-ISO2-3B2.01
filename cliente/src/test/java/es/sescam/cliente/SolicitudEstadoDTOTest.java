package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.EstadoSolicitud;
import es.sescam.cliente.model.PrioridadSolicitud;
import es.sescam.cliente.model.SolicitudEstadoDTO;

class SolicitudEstadoDTOTest {

    @Test
    void constructorVacioYGettersSetters() {
        SolicitudEstadoDTO dto = new SolicitudEstadoDTO();
        assertNull(dto.getSolicitudId());
        dto.setSolicitudId(1L);
        dto.setPacienteId(2L);
        dto.setPacienteNombre("Paciente Demo");
        dto.setTipoPruebaId(3L);
        dto.setTipoPruebaNombre("TAC");
        dto.setPrioridad(PrioridadSolicitud.URGENTE);
        dto.setEstado(EstadoSolicitud.CITADA);
        Instant fecha = Instant.parse("2026-11-20T09:00:00Z");
        dto.setFechaSolicitud(fecha);
        dto.setCitaId(4L);
        dto.setFechaCita(LocalDate.of(2026, 11, 30));
        dto.setHoraCita(LocalTime.of(8, 30));
        dto.setEstadoCita("CONFIRMADA");
        assertEquals(1L, dto.getSolicitudId());
        assertEquals(2L, dto.getPacienteId());
        assertEquals("Paciente Demo", dto.getPacienteNombre());
        assertEquals(3L, dto.getTipoPruebaId());
        assertEquals("TAC", dto.getTipoPruebaNombre());
        assertEquals(PrioridadSolicitud.URGENTE, dto.getPrioridad());
        assertEquals(EstadoSolicitud.CITADA, dto.getEstado());
        assertEquals(fecha, dto.getFechaSolicitud());
        assertEquals(4L, dto.getCitaId());
        assertEquals(LocalDate.of(2026, 11, 30), dto.getFechaCita());
        assertEquals(LocalTime.of(8, 30), dto.getHoraCita());
        assertEquals("CONFIRMADA", dto.getEstadoCita());
    }

    @Test
    void constructorCompleto() {
        SolicitudEstadoDTO dto = new SolicitudEstadoDTO(1L, 2L, "Paciente", 3L, "RX",
                PrioridadSolicitud.ORDINARIA, EstadoSolicitud.PENDIENTE,
                Instant.parse("2026-11-20T09:00:00Z"), null, null, null, null);
        assertEquals(1L, dto.getSolicitudId());
        assertEquals(EstadoSolicitud.PENDIENTE, dto.getEstado());
    }
}
