package es.sescam.cliente.model;

/**
 * Estado de una solicitud de prueba en el cliente (CU-03).
 */
public enum EstadoSolicitud {

    /** La solicitud está pendiente de citación. */
    PENDIENTE,

    /** La solicitud ha sido citada por admisión. */
    CITADA,

    /** La prueba ya se ha realizado. */
    REALIZADA,

    /** La prueba se ha realizado y su informe está disponible. */
    INFORMADA,

    /** La solicitud ha sido cancelada. */
    CANCELADA
}
