package es.sescam.servidor.integracion;

import java.util.List;

/**
 * Resultado de validar un mensaje contra su esquema oficial (CU-20).
 *
 * @param valido indica si el mensaje cumple el esquema
 * @param errores descripción de las discrepancias encontradas
 */
public record ResultadoValidacion(boolean valido, List<String> errores) {

    /**
     * Normaliza la lista de errores y comprueba su coherencia con el resultado.
     *
     * @param valido indica si el mensaje es válido
     * @param errores discrepancias encontradas
     */
    public ResultadoValidacion {
        errores = errores == null ? List.of() : List.copyOf(errores);
        if (valido && !errores.isEmpty()) {
            throw new IllegalArgumentException("Un resultado válido no puede contener errores");
        }
    }

    /**
     * Devuelve un resultado conforme.
     *
     * @return resultado válido sin errores
     */
    public static ResultadoValidacion correcto() {
        return new ResultadoValidacion(true, List.of());
    }

    /**
     * Devuelve un resultado no conforme.
     *
     * @param errores discrepancias encontradas
     * @return resultado inválido
     */
    public static ResultadoValidacion incorrecto(String... errores) {
        return new ResultadoValidacion(false, List.of(errores));
    }

    /**
     * Devuelve un resultado no conforme a partir de una lista de errores.
     *
     * @param errores discrepancias encontradas
     * @return resultado inválido
     */
    public static ResultadoValidacion incorrecto(List<String> errores) {
        return new ResultadoValidacion(false, errores);
    }
}
