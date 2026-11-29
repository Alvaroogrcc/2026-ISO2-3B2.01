package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.EstadoSeguimiento;
import es.sescam.cliente.model.InformacionSeguimientoDTO;

/**
 * Pruebas del DTO de información de seguimiento del cliente (CU-05).
 */
class InformacionSeguimientoDTOTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 12, 10);

    @Test
    void elConstructorVacioCreaUnSeguimientoSinDatos() {
        InformacionSeguimientoDTO dto = new InformacionSeguimientoDTO();

        assertNull(dto.getSeguimientoId());
        assertNull(dto.getReglaId());
        assertNull(dto.getCitaId());
        assertNull(dto.getPacienteId());
        assertNull(dto.getTipoPruebaId());
        assertNull(dto.getTipoPruebaNombre());
        assertEquals(0, dto.getNumeroOrden());
        assertNull(dto.getFechaPrevista());
        assertNull(dto.getEstado());
        assertNull(dto.getRecomendaciones());
        assertNull(dto.getPreparacionPrevia());
        assertNull(dto.getRequisitosSeguridad());
    }

    @Test
    void losAccesoresGuardanYDevuelvenTodosLosDatos() {
        InformacionSeguimientoDTO dto = new InformacionSeguimientoDTO();
        dto.setSeguimientoId(1L);
        dto.setReglaId(2L);
        dto.setCitaId(3L);
        dto.setPacienteId(101L);
        dto.setTipoPruebaId(4L);
        dto.setTipoPruebaNombre("TAC abdominal con contraste");
        dto.setNumeroOrden(2);
        dto.setFechaPrevista(FECHA);
        dto.setEstado(EstadoSeguimiento.REPROGRAMADO);
        dto.setRecomendaciones("Recomendaciones de la prueba");
        dto.setPreparacionPrevia("Ayuno de 6 horas");
        dto.setRequisitosSeguridad("Comprobar función renal");

        assertEquals(1L, dto.getSeguimientoId());
        assertEquals(2L, dto.getReglaId());
        assertEquals(3L, dto.getCitaId());
        assertEquals(101L, dto.getPacienteId());
        assertEquals(4L, dto.getTipoPruebaId());
        assertEquals("TAC abdominal con contraste", dto.getTipoPruebaNombre());
        assertEquals(2, dto.getNumeroOrden());
        assertEquals(FECHA, dto.getFechaPrevista());
        assertEquals(EstadoSeguimiento.REPROGRAMADO, dto.getEstado());
        assertEquals("Recomendaciones de la prueba", dto.getRecomendaciones());
        assertEquals("Ayuno de 6 horas", dto.getPreparacionPrevia());
        assertEquals("Comprobar función renal", dto.getRequisitosSeguridad());
    }

    @Test
    void elEnumContieneLosTresEstadosDelSeguimiento() {
        assertEquals(3, EstadoSeguimiento.values().length);
        assertEquals(EstadoSeguimiento.PENDIENTE, EstadoSeguimiento.valueOf("PENDIENTE"));
        assertEquals(EstadoSeguimiento.CANCELADO, EstadoSeguimiento.valueOf("CANCELADO"));
        assertEquals(EstadoSeguimiento.REPROGRAMADO, EstadoSeguimiento.valueOf("REPROGRAMADO"));
    }
}
