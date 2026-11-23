package es.sescam.cliente.model;

/**
 * Periodicidades disponibles para los seguimientos (CU-07) en el cliente.
 */
public enum PeriodicidadDTO {

    DIARIA(1),
    SEMANAL(7),
    MENSUAL(30),
    TRIMESTRAL(90);

    private final int dias;

    PeriodicidadDTO(int dias) {
        this.dias = dias;
    }

    public int getDias() {
        return dias;
    }
}
