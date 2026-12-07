package es.sescam.cliente.soporte;


import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.EntradaHistorialPruebaDTO;
import es.sescam.cliente.model.EstadoSolicitud;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.service.api.HistorialPruebasApiClient;

/**
 * Implementación de contrato del historial de pruebas (CU-03).
 * <p>
 * En esta iteración no se realizan llamadas HTTP reales: se validan el
 * solicitante y el rol, y se devuelven datos de demostración coherentes. La
 * sustitución por un cliente HTTP real se hará cuando exista el borde REST del
 * servidor.
 * </p>
 */
public class HistorialPruebasApiClientDemo implements HistorialPruebasApiClient {

    private final String baseUrl;
    private final List<EntradaHistorialPruebaDTO> historial;

    /**
     * Crea el cliente con la URL base de la API y su historial de demostración.
     *
     * @param baseUrl URL base de la API
     */
    public HistorialPruebasApiClientDemo(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
        this.historial = crearHistorialDemo();
    }

    @Override
    public String getBaseUrl() {
        return baseUrl;
    }

    @Override
    public List<EntradaHistorialPruebaDTO> listarMisPruebas(Solicitante solicitante) {
        validarPaciente(solicitante);
        List<EntradaHistorialPruebaDTO> resultado = new ArrayList<>();
        for (EntradaHistorialPruebaDTO entrada : historial) {
            resultado.add(copiar(entrada, false));
        }
        return resultado;
    }

    @Override
    public EntradaHistorialPruebaDTO obtenerDetalle(Solicitante solicitante, Long solicitudId) {
        validarPaciente(solicitante);
        if (solicitudId == null) {
            throw new ApiException(new ApiError("HISTORIAL_INVALID_REQUEST",
                    "El identificador de la solicitud no puede ser nulo", 400));
        }
        for (EntradaHistorialPruebaDTO entrada : historial) {
            if (solicitudId.equals(entrada.getSolicitudId())) {
                return copiar(entrada, true);
            }
        }
        throw new ApiException(new ApiError("HISTORIAL_NOT_FOUND",
                "No se ha encontrado la prueba en el historial", 404));
    }

    private void validarPaciente(Solicitante solicitante) {
        if (solicitante == null || solicitante.getDni() == null
                || solicitante.getDni().isBlank()) {
            throw new ApiException(new ApiError("UNAUTHORIZED",
                    "Debe identificarse mediante un DNI válido", 401));
        }
        if (solicitante.getRol() != RolSolicitante.PACIENTE) {
            throw new ApiException(new ApiError("FORBIDDEN",
                    "Solo los pacientes pueden consultar su historial de pruebas", 403));
        }
    }

    private List<EntradaHistorialPruebaDTO> crearHistorialDemo() {
        List<EntradaHistorialPruebaDTO> entradas = new ArrayList<>();
        entradas.add(new EntradaHistorialPruebaDTO(101L, 201L, 2L,
                "TAC abdominal con contraste", "TAC",
                Instant.parse("2026-11-10T09:00:00Z"), Instant.parse("2026-11-15T10:30:00Z"),
                EstadoSolicitud.INFORMADA, 301L,
                "Sin hallazgos significativos.", "Informe ficticio: sin hallazgos significativos."));
        entradas.add(new EntradaHistorialPruebaDTO(102L, 202L, 1L,
                "Radiografía de tórax", "RX",
                Instant.parse("2026-10-01T08:15:00Z"), Instant.parse("2026-10-03T11:00:00Z"),
                EstadoSolicitud.REALIZADA, null, null, null));
        entradas.add(new EntradaHistorialPruebaDTO(103L, 203L, 3L,
                "Resonancia magnética lumbar", "RM",
                Instant.parse("2026-09-05T12:00:00Z"), Instant.parse("2026-09-12T09:45:00Z"),
                EstadoSolicitud.INFORMADA, 303L,
                "Discreta protrusión discal L4-L5.", "Informe ficticio: discreta protrusión discal L4-L5."));
        return entradas;
    }

    private EntradaHistorialPruebaDTO copiar(EntradaHistorialPruebaDTO origen, boolean conContenido) {
        return new EntradaHistorialPruebaDTO(origen.getSolicitudId(), origen.getCitaId(),
                origen.getTipoPruebaId(), origen.getTipoPruebaNombre(), origen.getModalidad(),
                origen.getFechaSolicitud(), origen.getFechaRealizacion(), origen.getEstado(),
                origen.getInformeId(), origen.getInformeResumen(),
                conContenido ? origen.getInformeContenido() : null);
    }
}
