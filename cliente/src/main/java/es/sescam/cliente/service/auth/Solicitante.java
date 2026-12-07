package es.sescam.cliente.service.auth;

import java.util.Objects;

/**
 * Identidad del solicitante para aplicar reglas de autorización en contratos API.
 * <p>
 * El {@code token} es la credencial SSO que viaja en la cabecera
 * {@code Authorization}. Los clientes de demostración pueden construirse sin
 * token, pero los clientes HTTP reales lo necesitan.
 * </p>
 */
public class Solicitante {

    private final String dni;
    private final RolSolicitante rol;
    private final String token;

    /**
     * Crea un solicitante sin credencial (modo demostración).
     *
     * @param dni documento de identidad
     * @param rol rol del solicitante
     */
    public Solicitante(String dni, RolSolicitante rol) {
        this(dni, rol, null);
    }

    /**
     * Crea un solicitante con credencial SSO.
     *
     * @param dni documento de identidad
     * @param rol rol del solicitante
     * @param token token SSO
     */
    public Solicitante(String dni, RolSolicitante rol, String token) {
        this.dni = Objects.requireNonNull(dni, "dni");
        this.rol = Objects.requireNonNull(rol, "rol");
        if (this.dni.isBlank()) {
            throw new IllegalArgumentException("dni no puede estar vacío");
        }
        this.token = token;
    }

    public String getDni() {
        return dni;
    }

    public RolSolicitante getRol() {
        return rol;
    }

    public String getToken() {
        return token;
    }
}
