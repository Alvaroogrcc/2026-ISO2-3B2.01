package es.sescam.servidor.integracion;

/**
 * Operación de sincronización con el sistema de Admisión (CU-20).
 */
public enum OperacionAdmision {

    /** Alta de un paciente. */
    ALTA,

    /** Modificación de los datos demográficos de un paciente. */
    MODIFICACION,

    /** Baja de un paciente. */
    BAJA
}
