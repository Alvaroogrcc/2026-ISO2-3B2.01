package es.sescam.cliente.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.AdherenciaSeguimientoMedicoDTO;
import es.sescam.cliente.model.EstadisticasMedicoDTO;
import es.sescam.cliente.model.UsoRecursoMedicoDTO;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;

/**
 * Implementación simulada del contrato API de estadísticas del médico (CU-11).
 * <p>
 * No realiza llamadas HTTP reales. Valida solicitante y periodo y devuelve datos
 * de demostración coherentes con el ámbito del médico autenticado.
 * </p>
 */
public class EstadisticaMedicoApiClientRest implements EstadisticaMedicoApiClient {

    private final String baseUrl;

    public EstadisticaMedicoApiClientRest(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
    }

    @Override
    public String getBaseUrl() {
        return baseUrl;
    }

    @Override
    public EstadisticasMedicoDTO obtenerEstadisticas(Solicitante solicitante, LocalDate desde, LocalDate hasta) {
        validarSolicitante(solicitante);
        if (desde == null || hasta == null || hasta.isBefore(desde)) {
            throw new ApiException(new ApiError("ESTADISTICAS_INVALID_REQUEST",
                    "El periodo indicado no es válido", 400));
        }

        EstadisticasMedicoDTO dto = new EstadisticasMedicoDTO();
        dto.setDoctorId(1L);
        dto.setDoctorNombre("Médico " + solicitante.getDni());
        dto.setDesde(desde);
        dto.setHasta(hasta);
        dto.setTotalSolicitudes(6);
        dto.setSolicitudesConEspera(4);
        dto.setTiempoEsperaMedioDias(3.5d);

        List<UsoRecursoMedicoDTO> uso = new ArrayList<>();
        uso.add(new UsoRecursoMedicoDTO("Radiografía de tórax", "Sala RX 1", 3, 45));
        uso.add(new UsoRecursoMedicoDTO("TAC abdominal", "TAC sala 2", 2, 60));
        uso.add(new UsoRecursoMedicoDTO("Resonancia magnética lumbar", "RM sala 1", 1, 45));
        dto.setUsoRecursos(uso);

        dto.setTotalSeguimientos(5);
        dto.setSeguimientosAdheridos(4);
        dto.setPorcentajeAdherencia(80.0d);

        List<AdherenciaSeguimientoMedicoDTO> adherencia = new ArrayList<>();
        adherencia.add(new AdherenciaSeguimientoMedicoDTO("PENDIENTE", 3));
        adherencia.add(new AdherenciaSeguimientoMedicoDTO("CANCELADO", 1));
        adherencia.add(new AdherenciaSeguimientoMedicoDTO("REPROGRAMADO", 1));
        dto.setAdherenciaPorEstado(adherencia);
        return dto;
    }

    private void validarSolicitante(Solicitante solicitante) {
        if (solicitante == null || solicitante.getDni() == null || solicitante.getDni().isBlank()) {
            throw new ApiException(new ApiError("UNAUTHORIZED",
                    "Debe identificarse mediante un DNI válido", 401));
        }
        if (solicitante.getRol() != RolSolicitante.DOCTOR) {
            throw new ApiException(new ApiError("FORBIDDEN",
                    "Solo los médicos pueden consultar sus estadísticas", 403));
        }
    }
}
