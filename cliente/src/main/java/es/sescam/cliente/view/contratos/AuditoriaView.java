package es.sescam.cliente.view.contratos;

import java.util.List;

import es.sescam.cliente.model.AuditoriaDTO;

/**
 * Contrato de vista de la auditoría (CU-19).
 * <p>
 * La vista solo muestra pistas y mensajes; no aplica reglas de negocio ni accede
 * a servicios del servidor.
 * </p>
 */
public interface AuditoriaView {

    /**
     * Muestra las pistas encontradas.
     *
     * @param pistas pistas a mostrar
     */
    void mostrarPistas(List<AuditoriaDTO> pistas);

    /**
     * Muestra un mensaje informativo.
     *
     * @param mensaje texto a mostrar
     */
    void mostrarMensaje(String mensaje);

    /**
     * Muestra un error de operación.
     *
     * @param mensaje texto del error
     */
    void mostrarError(String mensaje);
}
