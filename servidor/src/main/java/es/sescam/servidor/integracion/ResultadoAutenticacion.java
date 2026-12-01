package es.sescam.servidor.integracion;

import java.util.Objects;
import java.util.Optional;

/**
 * Resultado de validar un token SSO para una operación de integración (CU-20).
 * <p>
 * Cuando la sesión es válida contiene la identidad que se propaga a HCE,
 * Admisión y RIS/PACS. Cuando se rechaza, conserva el motivo y el identificador
 * de usuario conocido para poder registrar el rechazo con usuario y fecha.
 * </p>
 *
 * @param sesion sesión autenticada, o vacío si se rechaza
 * @param motivo motivo del rechazo, o {@code null} si la sesión es válida
 * @param usuarioId identificador del usuario conocido, o {@code null} si no se pudo resolver
 */
public record ResultadoAutenticacion(Optional<SesionIntegracion> sesion,
                                     MotivoRechazoIntegracion motivo,
                                     String usuarioId) {

    /**
     * Crea el resultado validando su coherencia.
     *
     * @param sesion sesión autenticada, o vacío si se rechaza
     * @param motivo motivo del rechazo, o {@code null} si la sesión es válida
     * @param usuarioId identificador del usuario conocido
     */
    public ResultadoAutenticacion {
        sesion = sesion == null ? Optional.empty() : sesion;
        if (sesion.isPresent() && motivo != null) {
            throw new IllegalArgumentException("Una sesión aceptada no puede tener motivo de rechazo");
        }
        if (sesion.isEmpty() && motivo == null) {
            throw new IllegalArgumentException("Una sesión rechazada debe informar el motivo");
        }
    }

    /**
     * Crea un resultado con una sesión aceptada.
     *
     * @param sesion sesión autenticada
     * @return resultado aceptado
     */
    public static ResultadoAutenticacion aceptada(SesionIntegracion sesion) {
        SesionIntegracion requerida = Objects.requireNonNull(sesion, "sesion");
        return new ResultadoAutenticacion(Optional.of(requerida), null, requerida.usuarioId());
    }

    /**
     * Crea un resultado con una sesión rechazada.
     *
     * @param motivo motivo del rechazo
     * @param usuarioId identificador del usuario conocido, o {@code null}
     * @return resultado rechazado
     */
    public static ResultadoAutenticacion rechazada(MotivoRechazoIntegracion motivo,
                                                   String usuarioId) {
        return new ResultadoAutenticacion(Optional.empty(),
                Objects.requireNonNull(motivo, "motivo"), usuarioId);
    }

    /**
     * Indica si la sesión ha sido aceptada.
     *
     * @return {@code true} si hay una sesión válida
     */
    public boolean aceptada() {
        return sesion.isPresent();
    }
}
