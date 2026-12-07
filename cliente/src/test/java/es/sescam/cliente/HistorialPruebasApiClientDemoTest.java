package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.EntradaHistorialPruebaDTO;
import es.sescam.cliente.service.api.HistorialPruebasApiClient;
import es.sescam.cliente.soporte.HistorialPruebasApiClientDemo;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

class HistorialPruebasApiClientDemoTest {

    private final HistorialPruebasApiClient api =
            new HistorialPruebasApiClientDemo("http://localhost");
    private final Solicitante paciente =
            new Solicitante("12345678Z", RolSolicitante.PACIENTE);

    @Test
    void devuelveElHistorialDeDemostracionSinContenido() {
        var historial = api.listarMisPruebas(paciente);

        assertEquals(3, historial.size());
        assertEquals(101L, historial.get(0).getSolicitudId());
        assertNotNull(historial.get(0).getInformeResumen());
        assertNull(historial.get(0).getInformeContenido());
        assertEquals("http://localhost", api.getBaseUrl());
    }

    @Test
    void devuelveElDetalleConContenido() {
        EntradaHistorialPruebaDTO entrada = api.obtenerDetalle(paciente, 101L);

        assertEquals(101L, entrada.getSolicitudId());
        assertNotNull(entrada.getInformeContenido());
    }

    @Test
    void rechazaSolicitanteNoPaciente() {
        Solicitante medico = new Solicitante("12345678Z", RolSolicitante.DOCTOR);
        Solicitante administrador = new Solicitante("12345678Z", RolSolicitante.ADMINISTRADOR);

        assertThrows(ApiException.class, () -> api.listarMisPruebas(medico));
        assertThrows(ApiException.class, () -> api.listarMisPruebas(administrador));
    }

    @Test
    void validaIdentificacionYParametros() {
        assertThrows(ApiException.class, () -> api.listarMisPruebas(null));
        Solicitante sinDni = new Solicitante("12345678Z", RolSolicitante.PACIENTE) {
            @Override
            public String getDni() {
                return null;
            }
        };
        Solicitante dniBlanco = new Solicitante("12345678Z", RolSolicitante.PACIENTE) {
            @Override
            public String getDni() {
                return " ";
            }
        };
        assertThrows(ApiException.class, () -> api.listarMisPruebas(sinDni));
        assertThrows(ApiException.class, () -> api.listarMisPruebas(dniBlanco));
        assertThrows(IllegalArgumentException.class, () -> new Solicitante(" ",
                RolSolicitante.PACIENTE));
        assertThrows(ApiException.class, () -> api.obtenerDetalle(paciente, null));
        assertThrows(ApiException.class, () -> api.obtenerDetalle(paciente, 999L));
    }
}
