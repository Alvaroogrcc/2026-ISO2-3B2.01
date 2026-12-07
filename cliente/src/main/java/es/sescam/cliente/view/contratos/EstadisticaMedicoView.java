package es.sescam.cliente.view.contratos;

import es.sescam.cliente.model.EstadisticasMedicoDTO;

/**
 * Contrato de vista de estadísticas personales del médico (CU-11).
 */
public interface EstadisticaMedicoView {

    /**
     * Muestra las estadísticas del médico.
     *
     * @param estadisticas estadísticas obtenidas
     */
    void mostrarEstadisticas(EstadisticasMedicoDTO estadisticas);

    /**
     * Muestra un mensaje informativo o de error.
     *
     * @param mensaje texto del mensaje
     */
    void mostrarMensaje(String mensaje);
}
