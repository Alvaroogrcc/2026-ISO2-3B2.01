package es.sescam.cliente.soporte;


import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.IncidenciaDTO;
import es.sescam.cliente.model.RegistroRealizacionDTO;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.service.api.RegistroRealizacionApiClient;

/**
 * Implementación del contrato API del registro de realización de pruebas (CU-10).
 * <p>
 * En esta iteración no se realizan llamadas HTTP reales: se aplican las
 * validaciones del contrato, se devuelven datos ficticios de demostración y se
 * generan errores coherentes ({@code 400}, {@code 401}, {@code 403} o
 * {@code 404}). La sustitución por un cliente HTTP real se hará cuando exista
 * el borde REST del servidor.
 * </p>
 */
public class RegistroRealizacionApiClientDemo implements RegistroRealizacionApiClient {

    private final String baseUrl;

    /**
     * Crea el cliente con la URL base de la API.
     *
     * @param baseUrl URL base de la API
     */
    public RegistroRealizacionApiClientDemo(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
    }

    @Override
    public String getBaseUrl() {
        return baseUrl;
    }

    @Override
    public RegistroRealizacionDTO registrar(Solicitante solicitante,
                                            RegistroRealizacionDTO realizacion) {
        validarSolicitante(solicitante);
        exigirMedico(solicitante);
        validarRealizacion(realizacion);
        return copiar(realizacion);
    }

    @Override
    public RegistroRealizacionDTO obtenerPorCita(Solicitante solicitante, Long citaId) {
        validarSolicitante(solicitante);
        exigirMedico(solicitante);
        exigirIdentificador(citaId, "El identificador de la cita es obligatorio");
        return new RegistroRealizacionDTO(1L, citaId, null, null, "REALIZADA",
                Instant.now(), incidenciasDemo(citaId));
    }

    @Override
    public List<IncidenciaDTO> listarIncidenciasPorSolicitud(Solicitante solicitante,
                                                             Long solicitudId) {
        validarSolicitante(solicitante);
        exigirMedico(solicitante);
        exigirIdentificador(solicitudId, "El identificador de la solicitud es obligatorio");
        return incidenciasDemo(solicitudId);
    }

    @Override
    public List<IncidenciaDTO> listarIncidenciasPorPaciente(Solicitante solicitante,
                                                            Long pacienteId) {
        validarSolicitante(solicitante);
        exigirMedico(solicitante);
        exigirIdentificador(pacienteId, "El identificador del paciente es obligatorio");
        return incidenciasDemo(pacienteId);
    }

    private RegistroRealizacionDTO copiar(RegistroRealizacionDTO origen) {
        List<IncidenciaDTO> incidencias = new ArrayList<>();
        for (IncidenciaDTO incidencia : origen.getIncidencias()) {
            incidencias.add(new IncidenciaDTO((long) (incidencias.size() + 1),
                    origen.getCitaId(), origen.getSolicitudId(), null,
                    incidencia.getDescripcion().trim(), Instant.now()));
        }
        return new RegistroRealizacionDTO(1L, origen.getCitaId(), origen.getSolicitudId(),
                null, "REALIZADA", Instant.now(), incidencias);
    }

    private List<IncidenciaDTO> incidenciasDemo(Long referencia) {
        List<IncidenciaDTO> incidencias = new ArrayList<>();
        incidencias.add(new IncidenciaDTO(1L, referencia, referencia, referencia,
                "Incidencia ficticia sin afectación clínica", Instant.now()));
        return incidencias;
    }

    private void validarRealizacion(RegistroRealizacionDTO realizacion) {
        if (realizacion == null) {
            throw solicitudInvalida("Los datos de la realización son obligatorios");
        }
        exigirIdentificador(realizacion.getCitaId(), "El identificador de la cita es obligatorio");
        exigirIdentificador(realizacion.getSolicitudId(),
                "El identificador de la solicitud de prueba es obligatorio");
        for (IncidenciaDTO incidencia : realizacion.getIncidencias()) {
            if (incidencia == null || estaVacio(incidencia.getDescripcion())) {
                throw solicitudInvalida("La descripción de la incidencia es obligatoria");
            }
        }
    }

    private void validarSolicitante(Solicitante solicitante) {
        if (solicitante == null || solicitante.getDni() == null || solicitante.getDni().isBlank()) {
            throw new ApiException(new ApiError("UNAUTHORIZED",
                    "Debe identificarse mediante un DNI válido", 401));
        }
    }

    private void exigirMedico(Solicitante solicitante) {
        if (solicitante.getRol() != RolSolicitante.DOCTOR) {
            throw new ApiException(new ApiError("FORBIDDEN",
                    "Solo los médicos pueden registrar la realización de pruebas", 403));
        }
    }

    private void exigirIdentificador(Long id, String mensaje) {
        if (id == null) {
            throw solicitudInvalida(mensaje);
        }
    }

    private ApiException solicitudInvalida(String mensaje) {
        return new ApiException(new ApiError("REALIZACION_INVALID_REQUEST", mensaje, 400));
    }

    private boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
