package es.sescam.cliente.view.contratos;

import java.util.List;

import es.sescam.cliente.model.InformacionSeguimientoDTO;

/**
 * Contrato de vista de la información de seguimiento y revisiones (CU-05).
 * <p>
 * La vista solo muestra datos y mensajes; no aplica reglas de negocio ni accede
 * a servicios del servidor.
 * </p>
 */
public interface InformacionSeguimientoView {

    /**
     * Muestra un listado de seguimientos.
     *
     * @param seguimientos seguimientos a mostrar
     */
    void mostrarInformacionSeguimientos(List<InformacionSeguimientoDTO> seguimientos);

    /**
     * Muestra un seguimiento concreto.
     *
     * @param seguimiento seguimiento a mostrar
     */
    void mostrarInformacionSeguimiento(InformacionSeguimientoDTO seguimiento);

    /**
     * Muestra un mensaje informativo.
     *
     * @param mensaje texto a mostrar
     */
    void mostrarMensaje(String mensaje);

    /**
     * Muestra una confirmación de operación correcta.
     *
     * @param mensaje texto de confirmación
     */
    void mostrarConfirmacion(String mensaje);

    /**
     * Muestra un error de operación.
     *
     * @param mensaje texto del error
     */
    void mostrarError(String mensaje);
}
