package es.sescam.servidor.seguridad;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Inicio de sesión de demostración.
 * <p>
 * Asocia usuarios, contraseñas y tokens SSO simulados. No sustituye al SSO
 * corporativo: es el adaptador mínimo para que el cliente pueda autenticarse
 * en la simulación.
 * </p>
 */
public class ServicioSesiones {

    private final Map<String, Usuario> usuarios;
    private final Map<String, String> credenciales;
    private final Map<String, String> tokens;

    /**
     * Crea el servicio con los usuarios y credenciales de demostración.
     *
     * @param usuarios usuarios indexados por alias de acceso
     * @param credenciales contraseña por alias
     * @param tokens token SSO por alias
     */
    public ServicioSesiones(Map<String, Usuario> usuarios,
                            Map<String, String> credenciales,
                            Map<String, String> tokens) {
        this.usuarios = Map.copyOf(usuarios);
        this.credenciales = Map.copyOf(credenciales);
        this.tokens = Map.copyOf(tokens);
    }

    /**
     * Valida las credenciales y devuelve la sesión.
     *
     * @param usuario alias de acceso
     * @param password contraseña
     * @return sesión con token y usuario, o vacío si las credenciales fallan
     */
    public Optional<Sesion> iniciarSesion(String usuario, String password) {
        if (usuario == null || password == null) {
            return Optional.empty();
        }
        String alias = usuario.trim();
        Usuario autenticado = usuarios.get(alias);
        if (autenticado == null || !autenticado.isActivo()) {
            return Optional.empty();
        }
        if (!Objects.equals(credenciales.get(alias), password)) {
            return Optional.empty();
        }
        return Optional.of(new Sesion(tokens.get(alias), autenticado));
    }

    /**
     * Sesión autenticada.
     *
     * @param token token SSO
     * @param usuario usuario autenticado
     */
    public record Sesion(String token, Usuario usuario) {
    }
}
