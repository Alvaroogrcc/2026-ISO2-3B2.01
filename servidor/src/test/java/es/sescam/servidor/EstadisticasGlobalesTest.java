package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.model.EstadisticasGlobales;
import es.sescam.servidor.model.FilaEstadistica;

class EstadisticasGlobalesTest {

    @Test
    void constructorVacioYGettersSetters() {
        EstadisticasGlobales estadisticas = new EstadisticasGlobales();
        estadisticas.setDesde(LocalDate.of(2026, 11, 1));
        estadisticas.setHasta(LocalDate.of(2026, 11, 30));
        estadisticas.setFilas(List.of(new FilaEstadistica("CITAS", "TODOS", "TODOS",
                "CONFIRMADA", 2)));
        assertEquals(LocalDate.of(2026, 11, 1), estadisticas.getDesde());
        assertEquals(LocalDate.of(2026, 11, 30), estadisticas.getHasta());
        assertEquals(1, estadisticas.getFilas().size());
        estadisticas.setFilas(null);
        assertTrue(estadisticas.getFilas().isEmpty());
    }

    @Test
    void constructorCompletoYCopiaDefensiva() {
        List<FilaEstadistica> filas = new ArrayList<>();
        filas.add(new FilaEstadistica("CITAS", "TODOS", "TODOS", "CONFIRMADA", 2));
        EstadisticasGlobales estadisticas = new EstadisticasGlobales(
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), filas);
        assertEquals(1, estadisticas.getFilas().size());
        filas.add(new FilaEstadistica("CITAS", "TODOS", "TODOS", "CANCELADA", 1));
        assertEquals(1, estadisticas.getFilas().size());
        assertTrue(new EstadisticasGlobales(null, null, null).getFilas().isEmpty());
    }
}
