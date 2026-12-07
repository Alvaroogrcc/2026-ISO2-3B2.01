package es.sescam.cliente.view.contratos;

import java.util.List;

import es.sescam.cliente.model.EntradaHistorialPruebaDTO;

/**
 * Contrato de vista del historial de pruebas diagnósticas (CU-03).
 * <p>
 * La vista solo muestra datos y recoge entradas; no aplica reglas de negocio ni
 * accede a servicios o repositorios del servidor.
 * </p>
 */
public interface HistorialPruebasView {

    /**
     * Muestra el historial completo del paciente.
     *
     * @param historial entradas del historial
     */
    void mostrarHistorial(List<EntradaHistorialPruebaDTO> historial);

    /**
     * Muestra el detalle de una prueba.
     *
     * @param entrada entrada del historial
     */
    void mostrarDetalle(EntradaHistorialPruebaDTO entrada);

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
