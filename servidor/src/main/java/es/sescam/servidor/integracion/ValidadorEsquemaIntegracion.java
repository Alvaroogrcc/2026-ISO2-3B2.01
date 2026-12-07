package es.sescam.servidor.integracion;

/**
 * Contrato de validación de mensajes contra el esquema oficial de su versión
 * (RNF-FUN-02, CU-20).
 * <p>
 * La validación se ejecuta siempre antes de procesar el mensaje. Un mensaje no
 * conforme debe rechazarse y registrarse como fallo de integración, sin dejar
 * datos parciales en ninguno de los sistemas.
 * </p>
 */
public interface ValidadorEsquemaIntegracion {

    /**
     * Valida un mensaje contra el esquema que corresponde a su tipo y versión.
     *
     * @param mensaje mensaje a validar; no puede ser {@code null}
     * @return resultado de la validación, con la lista de errores si no es conforme
     */
    ResultadoValidacion validar(MensajeIntegracion mensaje);
}
