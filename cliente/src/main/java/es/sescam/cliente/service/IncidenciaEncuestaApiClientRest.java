package es.sescam.cliente.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.EncuestaSatisfaccionDTO;
import es.sescam.cliente.model.IncidenciaPacienteDTO;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;

/**
 * Implementación simulada del contrato API de incidencias y encuestas (CU-04).
 * <p>
 * No realiza llamadas HTTP reales. Aplica validaciones básicas del contrato y
 * mantiene datos de demostración en memoria para la interfaz Swing.
 * </p>
 */
public class IncidenciaEncuestaApiClientRest implements IncidenciaEncuestaApiClient {

    private static final long PACIENTE_DEMO = 101L;

    private final String baseUrl;
    private final List<IncidenciaPacienteDTO> incidencias = new ArrayList<>();
    private final List<EncuestaSatisfaccionDTO> encuestas = new ArrayList<>();
    private long secuenciaIncidencia = 100;
    private long secuenciaEncuesta = 0;

    public IncidenciaEncuestaApiClientRest(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
    }

    @Override
    public String getBaseUrl() {
        return baseUrl;
    }

    @Override
    public IncidenciaPacienteDTO registrarIncidencia(Solicitante solicitante, IncidenciaPacienteDTO incidencia) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo los pacientes pueden registrar incidencias", RolSolicitante.PACIENTE);
        if (incidencia == null) {
            throw peticionInvalida("Los datos de la incidencia son obligatorios");
        }
        if (esBlanco(incidencia.getCategoria())) {
            throw peticionInvalida("La categoría de la incidencia es obligatoria");
        }
        if (esBlanco(incidencia.getDescripcion())) {
            throw peticionInvalida("La descripción de la incidencia es obligatoria");
        }
        secuenciaIncidencia++;
        IncidenciaPacienteDTO guardada = new IncidenciaPacienteDTO(
                secuenciaIncidencia,
                PACIENTE_DEMO,
                incidencia.getSolicitudId(),
                incidencia.getCategoria().trim(),
                incidencia.getDescripcion().trim(),
                "ABIERTA",
                Instant.now());
        incidencias.add(guardada);
        return guardada;
    }

    @Override
    public IncidenciaPacienteDTO obtenerIncidencia(Solicitante solicitante, Long incidenciaId) {
        validarSolicitante(solicitante);
        exigirIdentificador(incidenciaId, "El identificador de la incidencia es obligatorio");
        for (IncidenciaPacienteDTO incidencia : incidencias) {
            if (incidenciaId.equals(incidencia.getId())) {
                if (solicitante.getRol() == RolSolicitante.PACIENTE
                        && !Objects.equals(PACIENTE_DEMO, incidencia.getPacienteId())) {
                    throw new ApiException(new ApiError("FORBIDDEN",
                            "No puede consultar una incidencia de otro paciente", 403));
                }
                return incidencia;
            }
        }
        throw new ApiException(new ApiError("INCIDENCIA_NO_ENCONTRADA",
                "No se ha encontrado la incidencia indicada", 404));
    }

    @Override
    public List<IncidenciaPacienteDTO> listarIncidencias(Solicitante solicitante) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo administración puede consultar incidencias",
                RolSolicitante.ADMINISTRADOR);
        return new ArrayList<>(incidencias);
    }

    @Override
    public IncidenciaPacienteDTO cambiarEstadoIncidencia(Solicitante solicitante, Long incidenciaId,
                                                         String nuevoEstado) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo administración puede cambiar el estado de incidencias",
                RolSolicitante.ADMINISTRADOR);
        exigirIdentificador(incidenciaId, "El identificador de la incidencia es obligatorio");
        if (esBlanco(nuevoEstado)) {
            throw peticionInvalida("El estado de la incidencia es obligatorio");
        }
        IncidenciaPacienteDTO incidencia = obtenerIncidenciaAdministrativa(incidenciaId);
        incidencia.setEstado(nuevoEstado.trim().toUpperCase());
        return incidencia;
    }

    @Override
    public EncuestaSatisfaccionDTO responderEncuesta(Solicitante solicitante, EncuestaSatisfaccionDTO encuesta) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo los pacientes pueden responder encuestas", RolSolicitante.PACIENTE);
        if (encuesta == null) {
            throw peticionInvalida("Los datos de la encuesta son obligatorios");
        }
        exigirIdentificador(encuesta.getSolicitudId(), "El identificador de la prueba es obligatorio");
        if (encuesta.getPuntuacion() < 1 || encuesta.getPuntuacion() > 5) {
            throw peticionInvalida("La puntuación debe estar entre 1 y 5");
        }
        for (EncuestaSatisfaccionDTO existente : encuestas) {
            if (Objects.equals(existente.getSolicitudId(), encuesta.getSolicitudId())) {
                throw peticionInvalida("Ya existe una encuesta registrada para esta prueba");
            }
        }
        secuenciaEncuesta++;
        EncuestaSatisfaccionDTO guardada = new EncuestaSatisfaccionDTO(
                secuenciaEncuesta,
                PACIENTE_DEMO,
                encuesta.getSolicitudId(),
                encuesta.getPuntuacion(),
                encuesta.getComentario(),
                Instant.now());
        encuestas.add(guardada);
        return guardada;
    }

    private IncidenciaPacienteDTO obtenerIncidenciaAdministrativa(Long incidenciaId) {
        for (IncidenciaPacienteDTO incidencia : incidencias) {
            if (incidenciaId.equals(incidencia.getId())) {
                return incidencia;
            }
        }
        throw new ApiException(new ApiError("INCIDENCIA_NO_ENCONTRADA",
                "No se ha encontrado la incidencia indicada", 404));
    }

    private void validarSolicitante(Solicitante solicitante) {
        if (solicitante == null || solicitante.getDni() == null || solicitante.getDni().isBlank()) {
            throw new ApiException(new ApiError("UNAUTHORIZED",
                    "Debe identificarse mediante un DNI válido", 401));
        }
    }

    private void exigirRol(Solicitante solicitante, String mensaje, RolSolicitante... roles) {
        for (RolSolicitante rol : roles) {
            if (solicitante.getRol() == rol) {
                return;
            }
        }
        throw new ApiException(new ApiError("FORBIDDEN", mensaje, 403));
    }

    private void exigirIdentificador(Long id, String mensaje) {
        if (id == null) {
            throw peticionInvalida(mensaje);
        }
    }

    private ApiException peticionInvalida(String mensaje) {
        return new ApiException(new ApiError("INCIDENCIA_INVALID_REQUEST", mensaje, 400));
    }

    private boolean esBlanco(String valor) {
        return valor == null || valor.isBlank();
    }
}
