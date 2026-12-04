package es.sescam.servidor.model;

/**
 * Estado de una incidencia registrada por un paciente (CU-04).
 */
public enum EstadoIncidencia {

    /** Incidencia registrada y pendiente de revisión. */
    ABIERTA,

    /** Incidencia en curso de revisión por administración. */
    EN_REVISION,

    /** Incidencia resuelta. */
    RESUELTA,

    /** Incidencia cerrada. */
    CERRADA
}
