package es.sescam.servidor.model;

/**
 * Estado en el que puede encontrarse una notificación (CU-02).
 */
public enum EstadoNotificacion {

    /** La notificación se ha creado pero todavía no se ha intentado enviar. */
    PENDIENTE,

    /** La notificación se ha entregado correctamente. */
    ENVIADA,

    /** El último intento de entrega ha fallado. */
    FALLIDA
}
