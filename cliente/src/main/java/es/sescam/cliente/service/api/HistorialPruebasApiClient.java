package es.sescam.cliente.service.api;

import java.util.List;

import es.sescam.cliente.model.EntradaHistorialPruebaDTO;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Contrato API del historial de pruebas diagnósticas (CU-03).
 * <p>
 * Solo un paciente puede consultar su propio historial. El solicitante se
 * identifica por DNI y la autorización fina se aplica en el servidor.
 * </p>
 */
public interface HistorialPruebasApiClient {

    /**
     * Devuelve la URL base configurada para la API.
     *
     * @return URL base
     */
    String getBaseUrl();

    /**
     * Devuelve el historial de pruebas del paciente autenticado.
     *
     * @param solicitante paciente autenticado
     * @return entradas del historial
     */
    List<EntradaHistorialPruebaDTO> listarMisPruebas(Solicitante solicitante);

    /**
     * Devuelve el detalle de una prueba del historial propio.
     *
     * @param solicitante paciente autenticado
     * @param solicitudId identificador de la solicitud
     * @return entrada con el detalle del informe
     */
    EntradaHistorialPruebaDTO obtenerDetalle(Solicitante solicitante, Long solicitudId);
}
