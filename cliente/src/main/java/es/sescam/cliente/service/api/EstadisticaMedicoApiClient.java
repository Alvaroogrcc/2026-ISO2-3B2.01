package es.sescam.cliente.service.api;

import java.time.LocalDate;

import es.sescam.cliente.model.EstadisticasMedicoDTO;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Contrato API de las estadísticas personales del médico (CU-11).
 */
public interface EstadisticaMedicoApiClient {

    /**
     * Devuelve la URL base de la API.
     *
     * @return URL base
     */
    String getBaseUrl();

    /**
     * Obtiene las estadísticas del médico autenticado.
     *
     * @param solicitante médico autenticado
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @return estadísticas del médico
     */
    EstadisticasMedicoDTO obtenerEstadisticas(Solicitante solicitante, LocalDate desde, LocalDate hasta);
}
