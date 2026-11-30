package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.model.EntradaHistorialPrueba;
import es.sescam.servidor.model.EstadoSolicitud;

class EntradaHistorialPruebaTest {

    @Test
    void constructorVacioYPermisosDeAcceso() {
        EntradaHistorialPrueba entrada = new EntradaHistorialPrueba();
        assertNull(entrada.getSolicitudId());
        entrada.setSolicitudId(1L);
        entrada.setCitaId(2L);
        entrada.setTipoPruebaId(3L);
        entrada.setTipoPruebaNombre("TAC");
        entrada.setModalidad("TAC");
        Instant fechaSolicitud = Instant.parse("2026-11-01T10:00:00Z");
        Instant fechaRealizacion = Instant.parse("2026-11-02T10:00:00Z");
        entrada.setFechaSolicitud(fechaSolicitud);
        entrada.setFechaRealizacion(fechaRealizacion);
        entrada.setEstado(EstadoSolicitud.INFORMADA);
        entrada.setInformeId(4L);
        entrada.setInformeResumen("Sin hallazgos");
        entrada.setInformeContenido("Contenido completo");
        assertEquals(1L, entrada.getSolicitudId());
        assertEquals(2L, entrada.getCitaId());
        assertEquals(3L, entrada.getTipoPruebaId());
        assertEquals("TAC", entrada.getTipoPruebaNombre());
        assertEquals("TAC", entrada.getModalidad());
        assertEquals(fechaSolicitud, entrada.getFechaSolicitud());
        assertEquals(fechaRealizacion, entrada.getFechaRealizacion());
        assertEquals(EstadoSolicitud.INFORMADA, entrada.getEstado());
        assertEquals(4L, entrada.getInformeId());
        assertEquals("Sin hallazgos", entrada.getInformeResumen());
        assertEquals("Contenido completo", entrada.getInformeContenido());
    }

    @Test
    void constructorCompleto() {
        EntradaHistorialPrueba entrada = new EntradaHistorialPrueba(10L, 20L, 30L,
                "Radiografía", "RX", Instant.parse("2026-10-01T08:00:00Z"),
                Instant.parse("2026-10-02T09:00:00Z"), EstadoSolicitud.REALIZADA,
                40L, "Resumen", "Contenido");
        assertEquals(10L, entrada.getSolicitudId());
        assertEquals(20L, entrada.getCitaId());
        assertEquals(30L, entrada.getTipoPruebaId());
        assertEquals("Radiografía", entrada.getTipoPruebaNombre());
        assertEquals("RX", entrada.getModalidad());
        assertEquals(EstadoSolicitud.REALIZADA, entrada.getEstado());
        assertEquals(40L, entrada.getInformeId());
        assertEquals("Resumen", entrada.getInformeResumen());
        assertEquals("Contenido", entrada.getInformeContenido());
    }
}
