package es.sescam.cliente.view.contratos;

import es.sescam.cliente.model.InformeOperativoDTO;

/**
 * Contrato de vista de informes operativos (CU-16).
 */
public interface InformeOperativoView {

    /**
     * Muestra un informe generado.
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
