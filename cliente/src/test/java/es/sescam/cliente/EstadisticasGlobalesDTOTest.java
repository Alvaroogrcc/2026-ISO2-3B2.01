package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.EstadisticasGlobalesDTO;
import es.sescam.cliente.model.FilaEstadisticaDTO;

class EstadisticasGlobalesDTOTest {

    @Test
    void constructorVacioYGettersSetters() {
        EstadisticasGlobalesDTO dto = new EstadisticasGlobalesDTO();
        dto.setDesde(LocalDate.of(2026, 11, 1));
        dto.setHasta(LocalDate.of(2026, 11, 30));
        dto.setFilas(List.of(new FilaEstadisticaDTO("CITAS", "TODOS", "TODOS",
                "CONFIRMADA", 2)));
        dto.setCsv("csv");
        assertEquals(LocalDate.of(2026, 11, 1), dto.getDesde());
        assertEquals(LocalDate.of(2026, 11, 30), dto.getHasta());
        assertEquals(1, dto.getFilas().size());
        assertEquals("csv", dto.getCsv());
        dto.setFilas(null);
        assertTrue(dto.getFilas().isEmpty());
    }

    @Test
    void constructorCompletoYCopiaDefensiva() {
        List<FilaEstadisticaDTO> filas = new ArrayList<>();
        filas.add(new FilaEstadisticaDTO("CITAS", "TODOS", "TODOS", "CONFIRMADA", 2));
        EstadisticasGlobalesDTO dto = new EstadisticasGlobalesDTO(
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), filas, "csv");
        assertEquals(1, dto.getFilas().size());
        filas.add(new FilaEstadisticaDTO("CITAS", "TODOS", "TODOS", "CANCELADA", 1));
        assertEquals(1, dto.getFilas().size());
        assertTrue(new EstadisticasGlobalesDTO(null, null, null, null).getFilas().isEmpty());
    }
}
