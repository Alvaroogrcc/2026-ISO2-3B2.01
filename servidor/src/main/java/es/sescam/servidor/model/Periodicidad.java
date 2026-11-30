package es.sescam.servidor.model;

/**
 * Periodicidad con la que se programan los seguimientos de una prueba (CU-07).
 * <p>
 * Es una clase de datos sin lógica de negocio: solo expone el intervalo en días
 * que el servicio utilizará para calcular cada fecha prevista.
 * </p>
 */
public enum Periodicidad {

    DIARIA(1),
    SEMANAL(7),
    MENSUAL(30),
    TRIMESTRAL(90);

    private final int dias;

    Periodicidad(int dias) {
        this.dias = dias;
    }

    /**
     * Devuelve el intervalo entre dos seguimientos consecutivos.
     *
     * @return número de días entre seguimientos
     */
    public int getDias() {
        return dias;
    }
}
