package es.sescam.servidor.integracion;

import java.util.Objects;

import es.sescam.servidor.seguridad.Usuario;

/**
 * Contexto autenticado que se propaga a los sistemas hospitalarios (CU-20).
 * <p>
 * Incluye el token SSO y el usuario resuelto. El token nunca debe registrarse en
 * la auditoría ni en los mensajes de error. La identidad del usuario es la que
 * se propaga a HCE, Admisión y RIS/PACS.
 * </p>
 *
 * @param tokenSSO token de la sesión SSO; puede ser {@code null} para que la
 *        validación lo rechace
 * @param usuario usuario autenticado; no puede ser {@code null}
 */
public record ContextoIntegracion(String tokenSSO, Usuario usuario) {

    /**
     * Crea el contexto validando el usuario.
     *
     * @param tokenSSO token de la sesión SSO
     * @param usuario usuario autenticado
     */
    public ContextoIntegracion {
        Objects.requireNonNull(usuario, "usuario");
    }

    @Override
    public String toString() {
        return "ContextoIntegracion[usuario=" + usuario.getId() + "]";
    }
}
