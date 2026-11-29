package es.sescam.cliente.model;

/**
 * Estado en el que puede encontrarse una notificación (CU-02).
 */
public enum EstadoNotificacion {

    /** La notificación está pendiente de envío. */
    PENDIENTE,

    /** La notificación se ha entregado correctamente. */
    ENVIADA,

    /** El último intento de entrega ha fallado. */
    FALLIDA
}
