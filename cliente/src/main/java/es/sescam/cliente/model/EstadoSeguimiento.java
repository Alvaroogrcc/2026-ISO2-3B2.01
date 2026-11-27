package es.sescam.cliente.model;

/**
 * Estado de un seguimiento tal y como lo muestra el cliente (CU-05).
 */
public enum EstadoSeguimiento {

    /** El seguimiento sigue previsto en su fecha original. */
    PENDIENTE,

    /** El seguimiento ha sido cancelado. */
    CANCELADO,

    /** El seguimiento ha sido reprogramado a una nueva fecha. */
    REPROGRAMADO
}
