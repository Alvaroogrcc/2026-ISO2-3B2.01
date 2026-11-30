package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.EntradaHistorialPruebaDTO;
import es.sescam.cliente.model.EstadoSolicitud;

class EntradaHistorialPruebaDTOTest {

    @Test
    void constructorVacioYGettersSetters() {
        EntradaHistorialPruebaDTO entrada = new EntradaHistorialPruebaDTO();
        assertNull(entrada.getSolicitudId());
        Instant solicitud = Instant.parse("2026-11-01T08:00:00Z");
        Instant realizacion = Instant.parse("2026-11-02T09:00:00Z");
        entrada.setSolicitudId(1L);
        entrada.setCitaId(2L);
        entrada.setTipoPruebaId(3L);
        entrada.setTipoPruebaNombre("TAC");
        entrada.setModalidad("TAC");
        entrada.setFechaSolicitud(solicitud);
        entrada.setFechaRealizacion(realizacion);
        entrada.setEstado(EstadoSolicitud.INFORMADA);
        entrada.setInformeId(4L);
        entrada.setInformeResumen("Resumen");
        entrada.setInformeContenido("Contenido");
        assertEquals(1L, entrada.getSolicitudId());
        assertEquals(2L, entrada.getCitaId());
        assertEquals(3L, entrada.getTipoPruebaId());
        assertEquals("TAC", entrada.getTipoPruebaNombre());
        assertEquals("TAC", entrada.getModalidad());
        assertEquals(solicitud, entrada.getFechaSolicitud());
        assertEquals(realizacion, entrada.getFechaRealizacion());
        assertEquals(EstadoSolicitud.INFORMADA, entrada.getEstado());
        assertEquals(4L, entrada.getInformeId());
        assertEquals("Resumen", entrada.getInformeResumen());
        assertEquals("Contenido", entrada.getInformeContenido());
    }

    @Test
    void constructorCompleto() {
        EntradaHistorialPruebaDTO entrada = new EntradaHistorialPruebaDTO(10L, 20L, 30L,
                "Radiografía", "RX", Instant.parse("2026-10-01T08:00:00Z"),
                Instant.parse("2026-10-02T09:00:00Z"), EstadoSolicitud.REALIZADA,
                40L, "Resumen", "Contenido");
        assertEquals(10L, entrada.getSolicitudId());
        assertEquals(20L, entrada.getCitaId());
        assertEquals(30L, entrada.getTipoPruebaId());
        assertEquals("Radiografía", entrada.getTipoPruebaNombre());
        assertEquals(EstadoSolicitud.REALIZADA, entrada.getEstado());
        assertEquals(40L, entrada.getInformeId());
    }
}
