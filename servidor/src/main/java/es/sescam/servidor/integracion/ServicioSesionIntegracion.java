package es.sescam.servidor.integracion;

import java.time.Instant;

import es.sescam.servidor.seguridad.Usuario;

/**
 * Validación de la sesión SSO que se propaga a los sistemas hospitalarios
 * (RNF-SEG-03, CU-20).
 * <p>
 * Además de delegar en el proveedor corporativo, comprueba la caducidad y el
 * estado del usuario. El token nunca se registra en la auditoría ni en los
 * mensajes de error.
 * </p>
 */
public interface ServicioSesionIntegracion {

    /**
     * Valida un token SSO.
     *
     * @param tokenSSO token recibido; puede ser {@code null} o estar vacío
     * @return resultado con la sesión o con el motivo del rechazo
     */
    ResultadoAutenticacion validar(String tokenSSO);

    /**
     * Registra la identidad asociada a un token para poder informar del usuario
     * en los rechazos y comprobar su estado.
     *
     * @param tokenSSO token SSO
     * @param usuario usuario asociado
     */
    void registrarIdentidad(String tokenSSO, Usuario usuario);

    /**
     * Registra la fecha de caducidad de un token.
     *
     * @param tokenSSO token SSO
     * @param caducidad instante a partir del cual el token deja de ser válido
     */
    void registrarCaducidad(String tokenSSO, Instant caducidad);
}
