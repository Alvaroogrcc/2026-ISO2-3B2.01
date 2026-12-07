package es.sescam.cliente.view;

import es.sescam.cliente.model.EstadisticasGlobalesDTO;

/**
 * Implementación de referencia sin interfaz gráfica de la vista de estadísticas
 * globales (CU-21).
 */
public class EstadisticaGlobalViewImpl implements EstadisticaGlobalView {

    @Override
    public void mostrarEstadisticas(EstadisticasGlobalesDTO estadisticas) {
        // Implementación de vista pendiente (escritorio/móvil/web)
    }

    @Override
    public void mostrarCsv(String csv) {
        // Implementación de vista pendiente
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        // Implementación de vista pendiente
    }

    @Override
    public void mostrarConfirmacion(String mensaje) {
        // Implementación de vista pendiente
    }

    @Override
    public void mostrarError(String mensaje) {
        // Implementación de vista pendiente
    }
}
