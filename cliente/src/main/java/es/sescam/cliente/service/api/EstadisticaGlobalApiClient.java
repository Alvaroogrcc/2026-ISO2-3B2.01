package es.sescam.cliente.service.api;

import java.time.LocalDate;

import es.sescam.cliente.model.EstadisticasGlobalesDTO;
import es.sescam.cliente.model.RolEstadistica;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Contrato API de las estadísticas globales (CU-21).
 */
public interface EstadisticaGlobalApiClient {

    /**
     * Devuelve la URL base de la API.
     *
     * @return URL base
     */
    String getBaseUrl();

    /**
     * Obtiene las estadísticas globales filtradas.
     *
     * @param solicitante administrador del sistema
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @param modulo módulo por el que filtrar
     * @param rol rol por el que filtrar
     * @param tipoPruebaId tipo de prueba por el que filtrar
     * @return estadísticas agregadas
     */
    EstadisticasGlobalesDTO obtenerEstadisticas(Solicitante solicitante, LocalDate desde,
                                                LocalDate hasta, String modulo,
                                                RolEstadistica rol, Long tipoPruebaId);

    /**
     * Exporta las estadísticas a CSV.
     *
     * @param solicitante administrador del sistema
     * @param estadisticas estadísticas a exportar
     * @return contenido CSV
     */
    String exportar(Solicitante solicitante, EstadisticasGlobalesDTO estadisticas);
}
