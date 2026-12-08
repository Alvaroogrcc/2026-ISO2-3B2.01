package es.sescam.cliente.view.contratos;

import es.sescam.cliente.model.EstadisticasGlobalesDTO;

/**
 * Contrato de vista de estadísticas globales (CU-21).
 */
public interface EstadisticaGlobalView {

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
