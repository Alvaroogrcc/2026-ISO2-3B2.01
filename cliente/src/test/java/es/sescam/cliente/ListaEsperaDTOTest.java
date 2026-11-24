package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.ListaEsperaDTO;
import es.sescam.cliente.model.PrioridadSolicitud;

/**
 * Pruebas del DTO de listas de espera del cliente (CU-15).
 */
class ListaEsperaDTOTest {

    private static final Instant ENTRADA = Instant.parse("2026-11-20T08:00:00Z");
    private static final Instant ASIGNACION = Instant.parse("2026-11-21T09:30:00Z");

    @Test
    void elConstructorVacioCreaUnaEntradaSinDatos() {
        ListaEsperaDTO dto = new ListaEsperaDTO();

        assertNull(dto.getId());
        assertNull(dto.getPacienteId());
        assertNull(dto.getSolicitudId());
        assertNull(dto.getCitaId());
        assertNull(dto.getTipoPruebaId());
        assertNull(dto.getTipoPruebaNombre());
        assertNull(dto.getPrioridad());
        assertNull(dto.getFechaEntrada());
        assertNull(dto.getEstado());
        assertNull(dto.getFechaAsignacion());
    }

    @Test
    void losAccesoresGuardanYDevuelvenTodosLosDatos() {
        ListaEsperaDTO dto = new ListaEsperaDTO();
        dto.setId(1L);
        dto.setPacienteId(10L);
        dto.setSolicitudId(20L);
        dto.setCitaId(30L);
        dto.setTipoPruebaId(40L);
        dto.setTipoPruebaNombre("Radiografía de tórax");
        dto.setPrioridad(PrioridadSolicitud.PREFERENTE);
        dto.setFechaEntrada(ENTRADA);
        dto.setEstado("EN_ESPERA");
        dto.setFechaAsignacion(ASIGNACION);

        assertEquals(1L, dto.getId());
        assertEquals(10L, dto.getPacienteId());
        assertEquals(20L, dto.getSolicitudId());
        assertEquals(30L, dto.getCitaId());
        assertEquals(40L, dto.getTipoPruebaId());
        assertEquals("Radiografía de tórax", dto.getTipoPruebaNombre());
        assertEquals(PrioridadSolicitud.PREFERENTE, dto.getPrioridad());
        assertEquals(ENTRADA, dto.getFechaEntrada());
        assertEquals("EN_ESPERA", dto.getEstado());
        assertEquals(ASIGNACION, dto.getFechaAsignacion());
    }

    @Test
    void elConstructorConDatosAsignaTodosLosCampos() {
        ListaEsperaDTO dto = new ListaEsperaDTO(1L, 10L, 20L, 30L, 40L, "TAC abdominal",
                PrioridadSolicitud.URGENTE, ENTRADA, "ASIGNADA", ASIGNACION);

        assertEquals(1L, dto.getId());
        assertEquals(10L, dto.getPacienteId());
        assertEquals(20L, dto.getSolicitudId());
        assertEquals(30L, dto.getCitaId());
        assertEquals(40L, dto.getTipoPruebaId());
        assertEquals("TAC abdominal", dto.getTipoPruebaNombre());
        assertEquals(PrioridadSolicitud.URGENTE, dto.getPrioridad());
        assertEquals(ENTRADA, dto.getFechaEntrada());
        assertEquals("ASIGNADA", dto.getEstado());
        assertEquals(ASIGNACION, dto.getFechaAsignacion());
    }
}
