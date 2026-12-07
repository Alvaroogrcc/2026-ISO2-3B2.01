package es.sescam.cliente.controller;

import java.time.LocalDate;

import es.sescam.cliente.model.InformeOperativoDTO;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Contrato del controlador de presentación de informes operativos (CU-16).
 */
public interface InformeOperativoController {

    /**
     * Genera el informe de ocupación.
     *
     * @param solicitante usuario administrativo
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     */
    void generarOcupacion(Solicitante solicitante, LocalDate desde, LocalDate hasta);

    /**
     * Genera el informe de tiempos de espera.
     *
     * @param solicitante usuario administrativo
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     */
    void generarTiemposEspera(Solicitante solicitante, LocalDate desde, LocalDate hasta);

    /**
     * Genera el informe de cancelaciones.
     *
     * @param solicitante usuario administrativo
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     */
    void generarCancelaciones(Solicitante solicitante, LocalDate desde, LocalDate hasta);

    /**
     * Exporta un informe a CSV.
     *
     * @param solicitante usuario administrativo
     * @param informe informe a exportar
     */
    void exportar(Solicitante solicitante, InformeOperativoDTO informe);

    /**
     * Muestra un informe.
     *
     * @param informe informe generado
     */
    void mostrarInforme(InformeOperativoDTO informe);

    /**
     * Muestra el CSV de un informe.
     *
     * @param csv contenido CSV
     */
    void mostrarCsv(String csv);

    /**
     * Muestra un mensaje informativo.
     *
     * @param mensaje texto del mensaje
     */
    void mostrarMensaje(String mensaje);

    /**
     * Muestra una confirmación.
     *
     * @param mensaje texto de confirmación
     */
    void mostrarConfirmacion(String mensaje);

    /**
     * Muestra un error.
     *
     * @param mensaje texto del error
     */
    void mostrarError(String mensaje);
}
