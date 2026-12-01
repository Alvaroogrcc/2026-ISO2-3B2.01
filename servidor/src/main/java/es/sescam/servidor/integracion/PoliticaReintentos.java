package es.sescam.servidor.integracion;

/**
 * Política de reintentos de las operaciones de integración (CU-20).
 *
 * @param maxIntentos número máximo de intentos, incluido el inicial
 */
public record PoliticaReintentos(int maxIntentos) {

    /**
     * Crea la política validando el número de intentos.
     *
     * @param maxIntentos número máximo de intentos
     */
    public PoliticaReintentos {
        if (maxIntentos < 1) {
            throw new IllegalArgumentException("maxIntentos debe ser al menos 1");
        }
    }

    /**
     * Devuelve la política aplicada por defecto.
     *
     * @return política con tres intentos
     */
    public static PoliticaReintentos porDefecto() {
        return new PoliticaReintentos(3);
    }
}
