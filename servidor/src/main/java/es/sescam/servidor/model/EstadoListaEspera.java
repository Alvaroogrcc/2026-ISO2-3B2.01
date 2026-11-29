package es.sescam.servidor.model;

/**
 * Estado por el que transcurre una entrada de la lista de espera (CU-15).
 */
public enum EstadoListaEspera {

    /** La entrada está activa y el paciente espera a que se le asigne una cita. */
    EN_ESPERA,

    /** La entrada ya tiene una cita asignada y el paciente deja de estar en espera. */
    ASIGNADA,

    /** La entrada se ha retirado de la lista sin asignarle cita. */
    RETIRADA
}
