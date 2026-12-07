package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.EstadisticasGlobalesDTO;
import es.sescam.cliente.model.RolEstadistica;
import es.sescam.cliente.service.api.EstadisticaGlobalApiClient;
import es.sescam.cliente.soporte.EstadisticaGlobalApiClientDemo;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

class EstadisticaGlobalApiClientDemoTest {

    private final EstadisticaGlobalApiClient api =
            new EstadisticaGlobalApiClientDemo("http://localhost");
    private final Solicitante administrador =
            new Solicitante("00000001A", RolSolicitante.ADMINISTRADOR);
    private final LocalDate desde = LocalDate.of(2026, 11, 1);
    private final LocalDate hasta = LocalDate.of(2026, 11, 30);

    @Test
    void consultaYExportaElReporte() {
        EstadisticasGlobalesDTO estadisticas = api.obtenerEstadisticas(administrador, desde,
                hasta, null, null, null);
        assertEquals(15, estadisticas.getFilas().size());
        assertTrue(estadisticas.getCsv().startsWith("Modulo;Rol;"));

        assertEquals(2, api.obtenerEstadisticas(administrador, desde, hasta, " citas ",
                null, null).getFilas().size());
        assertEquals(1, api.obtenerEstadisticas(administrador, desde, hasta, null,
                RolEstadistica.MEDICO, null).getFilas().size());
        assertEquals(2, api.obtenerEstadisticas(administrador, desde, hasta, null, null,
                2L).getFilas().size());
        assertEquals(15, api.obtenerEstadisticas(administrador, desde, hasta, " ",
                null, null).getFilas().size());

        assertTrue(api.exportar(administrador, estadisticas).contains("PACIENTES"));
        assertEquals("http://localhost", api.getBaseUrl());

        EstadisticasGlobalesDTO sinCsv = api.obtenerEstadisticas(administrador, desde, hasta,
                "CITAS", null, null);
        sinCsv.setCsv(null);
        assertTrue(api.exportar(administrador, sinCsv).startsWith("Modulo;Rol;"));
    }

    @Test
    void validaAdministradorPeriodoTipoYExportacion() {
        Solicitante medico = new Solicitante("00000002B", RolSolicitante.DOCTOR);
        assertThrows(ApiException.class, () -> api.obtenerEstadisticas(medico, desde, hasta,
                null, null, null));
        assertThrows(ApiException.class, () -> api.obtenerEstadisticas(null, desde, hasta,
                null, null, null));
        assertThrows(ApiException.class, () -> api.obtenerEstadisticas(administrador, null,
                hasta, null, null, null));
        assertThrows(ApiException.class, () -> api.obtenerEstadisticas(administrador, hasta,
                desde, null, null, null));
        assertThrows(ApiException.class, () -> api.obtenerEstadisticas(administrador, desde,
                hasta, null, null, 99L));
        assertThrows(ApiException.class, () -> api.exportar(medico,
                new EstadisticasGlobalesDTO()));
        assertThrows(ApiException.class, () -> api.exportar(administrador, null));
        Solicitante sinDni = new Solicitante("00000001A", RolSolicitante.ADMINISTRADOR) {
            @Override
            public String getDni() {
                return null;
            }
        };
        Solicitante dniBlanco = new Solicitante("00000001A", RolSolicitante.ADMINISTRADOR) {
            @Override
            public String getDni() {
                return " ";
            }
        };
        assertThrows(ApiException.class, () -> api.obtenerEstadisticas(sinDni, desde, hasta,
                null, null, null));
        assertThrows(ApiException.class, () -> api.obtenerEstadisticas(dniBlanco, desde, hasta,
                null, null, null));
    }
}
