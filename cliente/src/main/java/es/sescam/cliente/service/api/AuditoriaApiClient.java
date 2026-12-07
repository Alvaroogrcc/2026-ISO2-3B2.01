package es.sescam.cliente.service.api;

import java.util.List;

import es.sescam.cliente.model.AuditoriaDTO;
import es.sescam.cliente.model.FiltroAuditoriaDTO;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

/**
 * Contrato API de la consulta de auditoría (CU-19).
 * <p>
 * Solo un solicitante autenticado con rol {@code ADMINISTRADOR} puede consultar
 * las pistas. La autorización definitiva se aplica también en el servidor.
 * </p>
 */
public interface AuditoriaApiClient {

    /**
     * Devuelve la URL base de la API.
     *
     * @return URL base configurada
     */
    String getBaseUrl();

    /**
     * Consulta las pistas que cumplen los filtros indicados.
     *
     * @param solicitante usuario administrativo que realiza la petición
     * @param filtro criterios de búsqueda, o {@code null} para obtener todas las pistas
     * @return lista inmutable de pistas
     * @throws ApiException si el solicitante no está autorizado o el rango de
     *         fechas no es válido
     */
    List<AuditoriaDTO> consultarPistas(Solicitante solicitante, FiltroAuditoriaDTO filtro);
}
