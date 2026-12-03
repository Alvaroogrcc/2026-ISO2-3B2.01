package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.model.FilaEstadistica;

class FilaEstadisticaTest {

    @Test
    void constructorVacioYGettersSetters() {
        FilaEstadistica fila = new FilaEstadistica();
        assertNull(fila.getModulo());
        fila.setModulo("CITAS");
        fila.setRol("TODOS");
        fila.setTipoPrueba("TODOS");
        fila.setEstado("CONFIRMADA");
        fila.setCantidad(5);
        assertEquals("CITAS", fila.getModulo());
        assertEquals("TODOS", fila.getRol());
        assertEquals("TODOS", fila.getTipoPrueba());
        assertEquals("CONFIRMADA", fila.getEstado());
        assertEquals(5, fila.getCantidad());
    }

    @Test
    void constructorCompleto() {
        FilaEstadistica fila = new FilaEstadistica("SOLICITUDES", "TODOS", "TAC", "PENDIENTE", 3);
        assertEquals("SOLICITUDES", fila.getModulo());
        assertEquals("TAC", fila.getTipoPrueba());
        assertEquals("PENDIENTE", fila.getEstado());
        assertEquals(3, fila.getCantidad());
    }
}
