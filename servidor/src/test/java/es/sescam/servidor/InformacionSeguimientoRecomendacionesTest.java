package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.model.InformacionSeguimiento;
import es.sescam.servidor.model.Protocolo;
import es.sescam.servidor.model.Seguimiento;
import es.sescam.servidor.model.EstadoSeguimiento;

/**
 * Pruebas de recomendaciones, protocolo y datos del servicio de información de seguimiento (CU-05).
 */
class InformacionSeguimientoRecomendacionesTest extends InformacionSeguimientoServiceTestBase {

    @Test
    void usaElProtocoloCuandoExisteParaConstruirLasRecomendaciones() {
        InformacionSeguimiento informacion =
                servicio.obtenerDetalle(usuarioAna, seguimientoAna2.getId());

        assertEquals("Descripción del protocolo 1. Paso uno; 2. Paso dos",
                informacion.getRecomendaciones());
    }

    @Test
    void usaLosDatosDelCatalogoCuandoNoHayProtocolo() {
        Seguimiento seguimiento = guardarConRegla(pacienteAna.getId(), 2L, 2L,
                INICIO.plusDays(90), EstadoSeguimiento.PENDIENTE);

        InformacionSeguimiento informacion =
                servicio.obtenerDetalle(usuarioAna, seguimiento.getId());

        assertEquals("TAC abdominal con contraste", informacion.getTipoPruebaNombre());
        assertEquals("Ayuno de 6 horas y analítica renal reciente. "
                + "Comprobar función renal y alergias al contraste",
                informacion.getRecomendaciones());
        assertEquals("Ayuno de 6 horas y analítica renal reciente.",
                informacion.getPreparacionPrevia());
        assertEquals("Comprobar función renal y alergias al contraste",
                informacion.getRequisitosSeguridad());
    }

    @Test
    void usaUnTextoGenericoCuandoNoHayDatosSuficientes() {
        Seguimiento sinCatalogo = guardarConRegla(pacienteAna.getId(), 99L, 3L,
                INICIO.plusDays(120), EstadoSeguimiento.PENDIENTE);
        InformacionSeguimiento informacionSinCatalogo =
                servicio.obtenerDetalle(usuarioAna, sinCatalogo.getId());
        assertEquals(RECOMENDACION_GENERICA, informacionSinCatalogo.getRecomendaciones());
        assertNull(informacionSinCatalogo.getTipoPruebaNombre());
        assertNull(informacionSinCatalogo.getPreparacionPrevia());
        assertNull(informacionSinCatalogo.getRequisitosSeguridad());

        Seguimiento sinTipo = guardarConRegla(pacienteAna.getId(), null, 3L,
                INICIO.plusDays(150), EstadoSeguimiento.PENDIENTE);
        assertEquals(RECOMENDACION_GENERICA,
                servicio.obtenerDetalle(usuarioAna, sinTipo.getId()).getRecomendaciones());

        Seguimiento sinRegla = guardar(999L, null, pacienteAna.getId(), 1,
                INICIO.plusDays(180), EstadoSeguimiento.PENDIENTE);
        InformacionSeguimiento informacionSinRegla =
                servicio.obtenerDetalle(usuarioAna, sinRegla.getId());
        assertEquals(RECOMENDACION_GENERICA, informacionSinRegla.getRecomendaciones());
        assertNull(informacionSinRegla.getTipoPruebaId());
        assertNull(informacionSinRegla.getTipoPruebaNombre());

        Seguimiento sinReglaId = guardar(null, null, pacienteAna.getId(), 1,
                INICIO.plusDays(240), EstadoSeguimiento.PENDIENTE);
        assertEquals(RECOMENDACION_GENERICA,
                servicio.obtenerDetalle(usuarioAna, sinReglaId.getId()).getRecomendaciones());
    }

    @Test
    void unProtocoloSinTextoUsaElTextoGenerico() {
        parametrosRepository.saveProtocolo(new Protocolo(null, 3L, "Protocolo vacío", null,
                "   ", true));
        Seguimiento seguimiento = guardarConRegla(pacienteAna.getId(), 3L, 3L,
                INICIO.plusDays(210), EstadoSeguimiento.PENDIENTE);

        InformacionSeguimiento informacion =
                servicio.obtenerDetalle(usuarioAna, seguimiento.getId());

        assertEquals(RECOMENDACION_GENERICA, informacion.getRecomendaciones());
        assertEquals("Resonancia magnética lumbar", informacion.getTipoPruebaNombre());
    }
}
