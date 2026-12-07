package es.sescam.cliente.view.contratos;

import java.util.List;

import es.sescam.cliente.model.NotificacionDTO;

/**
 * Contrato de vista para las notificaciones y recordatorios (CU-02).
 * <p>
 * La vista solo muestra datos y recoge entradas; no aplica reglas de negocio ni
 * accede a repositorios o servicios del servidor.
 * </p>
 */
public interface NotificacionView {

    /**
     * Muestra un listado de notificaciones.
     *
     * @param notificaciones notificaciones a mostrar
     */
    void mostrarNotificaciones(List<NotificacionDTO> notificaciones);

    /**
     * Muestra una notificación concreta.
     *
     * @param notificacion notificación a mostrar
     */
    void mostrarNotificacion(NotificacionDTO notificacion);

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
