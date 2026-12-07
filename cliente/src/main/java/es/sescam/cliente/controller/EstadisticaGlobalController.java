package es.sescam.cliente.controller;

import java.time.LocalDate;

import es.sescam.cliente.model.EstadisticasGlobalesDTO;
import es.sescam.cliente.model.RolEstadistica;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Contrato del controlador de presentación de estadísticas globales (CU-21).
 */
public interface EstadisticaGlobalController {

    /**
     * Consulta las estadísticas globales.
     *
     * @param solicitante administrador del sistema
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @param modulo módulo por el que filtrar
     * @param rol rol por el que filtrar
     * @param tipoPruebaId tipo de prueba por el que filtrar
     */
    void consultarEstadisticas(Solicitante solicitante, LocalDate desde, LocalDate hasta,
                               String modulo, RolEstadistica rol, Long tipoPruebaId);

    /**
     * Exporta las estadísticas a CSV.
     *
     * @param solicitante administrador del sistema
     * @param estadisticas estadísticas a exportar
     */
    void exportar(Solicitante solicitante, EstadisticasGlobalesDTO estadisticas);

    /**
     * Muestra las estadísticas.
     *
     * @param estadisticas estadísticas obtenidas
     */
    void mostrarEstadisticas(EstadisticasGlobalesDTO estadisticas);

    /**
     * Muestra el CSV de las estadísticas.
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
