package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.AuditoriaDTO;
import es.sescam.cliente.model.FiltroAuditoriaDTO;
import es.sescam.cliente.service.api.AuditoriaApiClient;
import es.sescam.cliente.soporte.AuditoriaApiClientDemo;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

/**
 * Pruebas del contrato API de auditoría (CU-19).
 */
class AuditoriaApiClientDemoTest {

    private final AuditoriaApiClient api = new AuditoriaApiClientDemo("http://localhost:8080/api");
    private final Solicitante administrador =
            new Solicitante("12345678A", RolSolicitante.ADMINISTRADOR);

    @Test
    void administradorConsultayFiltraPistas() {
        List<AuditoriaDTO> todas = api.consultarPistas(administrador, null);
        assertEquals(4, todas.size());

        List<AuditoriaDTO> porRecurso = api.consultarPistas(administrador,
                new FiltroAuditoriaDTO(null, "cita", null, null, null));
        assertEquals(1, porRecurso.size());
        assertEquals("cita/7", porRecurso.get(0).getRecurso());

        List<AuditoriaDTO> porFecha = api.consultarPistas(administrador,
                new FiltroAuditoriaDTO(null, null, null,
                        Instant.parse("2026-11-21T00:00:00Z"), null));
        assertEquals(2, porFecha.size());
    }

    @Test
    void devuelveListaInmutable() {
        List<AuditoriaDTO> pistas = api.consultarPistas(administrador, FiltroAuditoriaDTO.todo());
        assertThrows(UnsupportedOperationException.class, () -> pistas.clear());
    }

    @Test
    void rechazaConsultasNoAutorizadas() {
        Solicitante medico = new Solicitante("12345678B", RolSolicitante.DOCTOR);
        ApiException forbidden = assertThrows(ApiException.class,
                () -> api.consultarPistas(medico, null));
        assertEquals(403, forbidden.getError().getStatus());
        assertEquals("FORBIDDEN", forbidden.getError().getCode());

        ApiException unauthorized = assertThrows(ApiException.class,
                () -> api.consultarPistas(null, null));
        assertEquals(401, unauthorized.getError().getStatus());
    }

    @Test
    void validaRangoDeFechas() {
        FiltroAuditoriaDTO filtro = new FiltroAuditoriaDTO(null, null, null,
                Instant.parse("2026-11-22T00:00:00Z"),
                Instant.parse("2026-11-21T00:00:00Z"));
        ApiException excepcion = assertThrows(ApiException.class,
                () -> api.consultarPistas(administrador, filtro));
        assertEquals(400, excepcion.getError().getStatus());
        assertTrue(excepcion.getError().getMessage().contains("desde"));
    }

    @Test
    void exponeUrlBase() {
        assertEquals("http://localhost:8080/api", api.getBaseUrl());
    }
}
