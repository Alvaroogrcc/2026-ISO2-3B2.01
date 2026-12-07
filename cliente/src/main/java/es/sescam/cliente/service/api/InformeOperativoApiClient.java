package es.sescam.cliente.service.api;

import java.time.LocalDate;

import es.sescam.cliente.model.InformeOperativoDTO;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Contrato API de los informes operativos (CU-16).
 */
public interface InformeOperativoApiClient {

    /**
     * Devuelve la URL base de la API.
     *
     * @return URL base
     */
    String getBaseUrl();

    /**
     * Genera el informe de ocupación.
     *
     * @param solicitante usuario administrativo
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @return informe de ocupación
     */
    InformeOperativoDTO generarOcupacion(Solicitante solicitante, LocalDate desde,
                                         LocalDate hasta);

    /**
     * Genera el informe de tiempos de espera.
     *
     * @param solicitante usuario administrativo
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @return informe de tiempos de espera
     */
    InformeOperativoDTO generarTiemposEspera(Solicitante solicitante, LocalDate desde,
                                             LocalDate hasta);

    /**
     * Genera el informe de cancelaciones.
     *
     * @param solicitante usuario administrativo
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @return informe de cancelaciones
     */
    InformeOperativoDTO generarCancelaciones(Solicitante solicitante, LocalDate desde,
                                             LocalDate hasta);

    /**
     * Exporta un informe a CSV.
     *
     * @param solicitante usuario administrativo
     * @param informe informe a exportar
     * @return contenido CSV
     */
    String exportar(Solicitante solicitante, InformeOperativoDTO informe);
}
