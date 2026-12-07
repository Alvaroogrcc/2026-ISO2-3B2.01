package es.sescam.cliente.soporte;


import java.util.List;

import es.sescam.cliente.model.NotificacionDTO;
import es.sescam.cliente.view.contratos.NotificacionView;

/**
 * Implementación sin interfaz gráfica de la vista de notificaciones (CU-02).
 * <p>
 * Sirve como implementación de referencia para los clientes que todavía no
 * disponen de interfaz gráfica. La vista de escritorio se implementa en
 * {@link NotificacionViewSwing}.
 * </p>
 */
public class NotificacionViewImpl implements NotificacionView {

    /**
     * Crea una vista de notificaciones sin comportamiento gráfico.
     */
    public NotificacionViewImpl() {
    }

    @Override
    public void mostrarNotificaciones(List<NotificacionDTO> notificaciones) {
        // Sin representación gráfica en esta implementación.
    }

    @Override
    public void mostrarNotificacion(NotificacionDTO notificacion) {
        // Sin representación gráfica en esta implementación.
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        // Sin representación gráfica en esta implementación.
    }

    @Override
    public void mostrarConfirmacion(String mensaje) {
        // Sin representación gráfica en esta implementación.
    }

    @Override
    public void mostrarError(String mensaje) {
        // Sin representación gráfica en esta implementación.
    }
}
