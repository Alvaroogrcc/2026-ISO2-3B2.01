package es.sescam.servidor.model;

/**
 * Canal por el que se entrega una notificación al paciente (CU-02).
 */
public enum CanalNotificacion {

    /** Entrega por correo electrónico. */
    EMAIL,

    /** Entrega por mensaje de texto. */
    SMS,

    /** Entrega mediante notificación push. */
    PUSH
}
