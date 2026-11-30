package es.sescam.servidor.model;

/**
 * Motivo por el que se genera una notificación (CU-02).
 */
public enum TipoNotificacion {

    /** Recordatorio automático de una cita próxima. */
    RECORDATORIO_CITA,

    /** Instrucciones de preparación previa de una prueba. */
    PREPARACION_PRUEBA,

    /** Aviso de disponibilidad de un nuevo informe clínico. */
    INFORME_DISPONIBLE
}
