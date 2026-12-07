package es.sescam.servidor.integracion;

/**
 * Excepción que indica que una operación de integración no se ha podido
 * completar tras agotar la política de reintentos (CU-20).
 * <p>
 * No sustituye a las excepciones comunes de validación, acceso o entidad no
 * encontrada: solo representa fallos de comunicación con un sistema externo.
 * El detalle no incluye datos clínicos.
 * </p>
 */
public class IntegracionFallida extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Long falloId;

    /**
     * Crea la excepción con el mensaje y el fallo registrado.
     *
     * @param mensaje descripción del fallo, sin datos clínicos
     * @param falloId identificador del fallo registrado, o {@code null}
     */
    public IntegracionFallida(String mensaje, Long falloId) {
        super(mensaje);
        this.falloId = falloId;
    }

    /**
     * Devuelve el identificador del fallo registrado.
     *
     * @return identificador del fallo, o {@code null} si no se registró
     */
    public Long getFalloId() {
        return falloId;
    }
}
