package es.sescam.cliente.soporte;


import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import es.sescam.cliente.model.AuditoriaDTO;
import es.sescam.cliente.model.FiltroAuditoriaDTO;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.service.api.AuditoriaApiClient;

/**
 * Implementación del contrato API de auditoría (CU-19).
 * <p>
 * En esta iteración no se realizan llamadas HTTP reales: se valida la petición
 * y se devuelve una lista de demostración con pistas ficticias. Los errores usan
 * los códigos del contrato ({@code 400}, {@code 401} y {@code 403}).
 * </p>
 */
public class AuditoriaApiClientDemo implements AuditoriaApiClient {

    private final String baseUrl;
    private final List<AuditoriaDTO> pistas = new ArrayList<>();

    /**
     * Crea el cliente con la URL base de la API y sus pistas de demostración.
     *
     * @param baseUrl URL base de la API
     */
    public AuditoriaApiClientDemo(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
        pistas.add(new AuditoriaDTO(1L, "ACCESO", "u-medico",
                Instant.parse("2026-11-20T08:15:00Z"), "paciente/1", "CONSULTAR", null));
        pistas.add(new AuditoriaDTO(2L, "EVENTO", "anonimo",
                Instant.parse("2026-11-20T09:00:00Z"), "USUARIO_CREADO", "ALTA",
                "Datos ficticios de demostración"));
        pistas.add(new AuditoriaDTO(3L, "ACCESO", "anonimo",
                Instant.parse("2026-11-21T10:30:00Z"), "cita/7", "ACCESO_DENEGADO:GESTIONAR_CITAS",
                null));
        pistas.add(new AuditoriaDTO(4L, "EVENTO", "anonimo",
                Instant.parse("2026-11-21T11:00:00Z"), "CAMBIO_PERMISOS_ROL", "CAMBIO",
                "Datos ficticios de demostración"));
    }

    @Override
    public String getBaseUrl() {
        return baseUrl;
    }

    @Override
    public List<AuditoriaDTO> consultarPistas(Solicitante solicitante,
                                              FiltroAuditoriaDTO filtro) {
        validarAcceso(solicitante);
        FiltroAuditoriaDTO filtroEfectivo = filtro == null ? FiltroAuditoriaDTO.todo() : filtro;
        validarRango(filtroEfectivo);
        List<AuditoriaDTO> resultado = new ArrayList<>();
        for (AuditoriaDTO pista : pistas) {
            if (cumple(pista, filtroEfectivo)) {
                resultado.add(pista);
            }
        }
        return List.copyOf(resultado);
    }

    private void validarAcceso(Solicitante solicitante) {
        if (solicitante == null || solicitante.getDni() == null
                || solicitante.getDni().isBlank()) {
            throw new ApiException(new ApiError("UNAUTHORIZED",
                    "Debe identificarse mediante un DNI válido", 401));
        }
        if (solicitante.getRol() != RolSolicitante.ADMINISTRADOR) {
            throw new ApiException(new ApiError("FORBIDDEN",
                    "Solo el administrador del sistema puede consultar la auditoría", 403));
        }
    }

    private void validarRango(FiltroAuditoriaDTO filtro) {
        if (filtro.desde() != null && filtro.hasta() != null
                && filtro.desde().isAfter(filtro.hasta())) {
            throw peticionInvalida("La fecha desde no puede ser posterior a la fecha hasta");
        }
    }

    private boolean cumple(AuditoriaDTO pista, FiltroAuditoriaDTO filtro) {
        return coincide(pista.getUsuarioId(), filtro.usuarioId())
                && coincide(pista.getRecurso(), filtro.recurso())
                && coincide(pista.getAccion(), filtro.accion())
                && (filtro.desde() == null || !pista.getFechaHora().isBefore(filtro.desde()))
                && (filtro.hasta() == null || !pista.getFechaHora().isAfter(filtro.hasta()));
    }

    private boolean coincide(String valor, String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return true;
        }
        return valor.toLowerCase(Locale.ROOT).contains(filtro.toLowerCase(Locale.ROOT));
    }

    private ApiException peticionInvalida(String mensaje) {
        return new ApiException(new ApiError("AUDITORIA_INVALID_REQUEST", mensaje, 400));
    }
}
