package es.sescam.servidor.integracion;

/**
 * Estado de un fallo de integración hospitalaria (CU-20).
 */
public enum EstadoIntegracion {

    /** El fallo está pendiente de reintento. */
    PENDIENTE,

    /** El fallo se está reintentando en este momento. */
    EN_REINTENTO,

    /** El reintento ha completado la operación correctamente. */
    RESUELTA,

    /** El fallo no admite más reintentos. */
    FALLIDA
}
