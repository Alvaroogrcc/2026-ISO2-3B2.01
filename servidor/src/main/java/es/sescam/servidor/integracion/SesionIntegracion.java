package es.sescam.servidor.integracion;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

import es.sescam.servidor.seguridad.Rol;

/**
 * Sesión de integración autenticada contra el SSO corporativo (CU-20).
 * <p>
 * Solo expone la identidad necesaria para propagarla a los sistemas
 * hospitalarios. No contiene el token SSO ni credenciales.
 * </p>
 *
 * @param usuarioId identificador interno del usuario
 * @param nombreUsuario nombre de usuario
 * @param roles roles del usuario
 */
public record SesionIntegracion(String usuarioId, String nombreUsuario, Set<Rol> roles) {

    /**
     * Crea la sesión validando la identidad y copiando los roles.
     *
     * @param usuarioId identificador interno del usuario
     * @param nombreUsuario nombre de usuario
     * @param roles roles del usuario
     */
    public SesionIntegracion {
        Objects.requireNonNull(usuarioId, "usuarioId");
        Objects.requireNonNull(nombreUsuario, "nombreUsuario");
        roles = roles == null || roles.isEmpty()
                ? Collections.emptySet()
                : Collections.unmodifiableSet(EnumSet.copyOf(roles));
    }

    /**
     * Indica si la sesión tiene un rol concreto.
     *
     * @param rol rol consultado
     * @return {@code true} si posee el rol
     */
    public boolean tieneRol(Rol rol) {
        return roles.contains(rol);
    }
}
