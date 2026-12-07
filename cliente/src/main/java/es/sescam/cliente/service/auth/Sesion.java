package es.sescam.cliente.service.auth;

/**
 * Sesión autenticada devuelta por el servidor.
 *
 * @param token token SSO
 * @param dni documento de identidad
 * @param nombre nombre completo
 * @param rol rol del usuario
 * @param pacienteId identificador del paciente asociado, o {@code null}
 */
public record Sesion(String token, String dni, String nombre, RolSolicitante rol,
                     Long pacienteId) {
}
