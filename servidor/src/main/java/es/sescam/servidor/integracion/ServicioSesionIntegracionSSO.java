package es.sescam.servidor.integracion;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import es.sescam.servidor.seguridad.ServicioAutenticacionSSO;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Implementación de la validación de sesiones de integración sobre el SSO
 * corporativo (RNF-SEG-03, CU-20).
 * <p>
 * La autenticación real la decide {@link ServicioAutenticacionSSO}. Esta clase
 * añade la comprobación de caducidad y conserva la identidad conocida para
 * poder auditar los rechazos con usuario, fecha y destino. En la integración
 * real, la caducidad y el estado del usuario llegarán en las aserciones del
 * proveedor de identidad; por eso el registro local es solo un apoyo de la
 * iteración 0.
 * </p>
 */
public class ServicioSesionIntegracionSSO implements ServicioSesionIntegracion {

    private final ServicioAutenticacionSSO sso;
    private final Clock clock;
    private final Map<String, Usuario> identidades = new ConcurrentHashMap<>();
    private final Map<String, Instant> caducidades = new ConcurrentHashMap<>();

    /**
     * Crea el servicio con el SSO corporativo y el reloj del sistema.
     *
     * @param sso proveedor de identidad
     */
    public ServicioSesionIntegracionSSO(ServicioAutenticacionSSO sso) {
        this(sso, Clock.systemUTC());
    }

    /**
     * Crea el servicio con el SSO corporativo y un reloj inyectado.
     *
     * @param sso proveedor de identidad
     * @param clock reloj usado para comprobar la caducidad
     */
    public ServicioSesionIntegracionSSO(ServicioAutenticacionSSO sso, Clock clock) {
        this.sso = Objects.requireNonNull(sso, "sso");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public ResultadoAutenticacion validar(String tokenSSO) {
        if (tokenSSO == null || tokenSSO.isBlank()) {
            return ResultadoAutenticacion.rechazada(MotivoRechazoIntegracion.TOKEN_AUSENTE, null);
        }
        String token = tokenSSO.trim();
        Usuario conocido = identidades.get(token);
        Instant caducidad = caducidades.get(token);
        if (caducidad != null && !clock.instant().isBefore(caducidad)) {
            return ResultadoAutenticacion.rechazada(MotivoRechazoIntegracion.TOKEN_CADUCADO,
                    conocido == null ? null : conocido.getId());
        }
        Optional<Usuario> autenticado = sso.autenticar(token);
        if (autenticado.isEmpty()) {
            return rechazoPorIdentidadConocida(conocido);
        }
        Usuario usuario = autenticado.get();
        if (!usuario.isActivo()) {
            return ResultadoAutenticacion.rechazada(MotivoRechazoIntegracion.USUARIO_INACTIVO,
                    usuario.getId());
        }
        return ResultadoAutenticacion.aceptada(new SesionIntegracion(usuario.getId(),
                usuario.getNombreUsuario(), usuario.getRoles()));
    }

    private ResultadoAutenticacion rechazoPorIdentidadConocida(Usuario conocido) {
        if (conocido == null) {
            return ResultadoAutenticacion.rechazada(MotivoRechazoIntegracion.NO_AUTENTICADO, null);
        }
        MotivoRechazoIntegracion motivo = conocido.isActivo()
                ? MotivoRechazoIntegracion.TOKEN_REVOCADO
                : MotivoRechazoIntegracion.USUARIO_INACTIVO;
        return ResultadoAutenticacion.rechazada(motivo, conocido.getId());
    }

    @Override
    public void registrarIdentidad(String tokenSSO, Usuario usuario) {
        if (tokenSSO != null && !tokenSSO.isBlank() && usuario != null) {
            identidades.put(tokenSSO.trim(), usuario);
        }
    }

    @Override
    public void registrarCaducidad(String tokenSSO, Instant caducidad) {
        if (tokenSSO != null && !tokenSSO.isBlank() && caducidad != null) {
            caducidades.put(tokenSSO.trim(), caducidad);
        }
    }
}
