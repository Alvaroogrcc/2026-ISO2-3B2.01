package es.sescam.cliente.soporte;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.EstadisticasGlobalesDTO;
import es.sescam.cliente.model.FilaEstadisticaDTO;
import es.sescam.cliente.model.RolEstadistica;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.service.api.EstadisticaGlobalApiClient;

/**
 * Implementación de contrato de estadísticas globales (CU-21) sin llamadas HTTP
 * reales. Solo el administrador puede consultarlas y exportarlas.
 */
public class EstadisticaGlobalApiClientDemo implements EstadisticaGlobalApiClient {

    private final String baseUrl;

    /**
     * Crea el cliente con la URL base.
     *
     * @param baseUrl URL base
     */
    public EstadisticaGlobalApiClientDemo(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
    }

    @Override
    public String getBaseUrl() {
        return baseUrl;
    }

    @Override
    public EstadisticasGlobalesDTO obtenerEstadisticas(Solicitante solicitante,
                                                       LocalDate desde, LocalDate hasta,
                                                       String modulo, RolEstadistica rol,
                                                       Long tipoPruebaId) {
        validar(solicitante, desde, hasta);
        String tipoFiltro = tipoFiltro(tipoPruebaId);
        List<FilaEstadisticaDTO> resultado = new ArrayList<>();
        for (FilaEstadisticaDTO fila : demo()) {
            if (modulo != null && !modulo.isBlank()
                    && !fila.getModulo().equalsIgnoreCase(modulo.trim())) {
                continue;
            }
            if (rol != null && !rol.name().equals(fila.getRol())) {
                continue;
            }
            if (tipoFiltro != null && !tipoFiltro.equals(fila.getTipoPrueba())) {
                continue;
            }
            resultado.add(fila);
        }
        EstadisticasGlobalesDTO estadisticas = new EstadisticasGlobalesDTO(desde, hasta,
                resultado, null);
        estadisticas.setCsv(construirCsv(estadisticas));
        return estadisticas;
    }

    @Override
    public String exportar(Solicitante solicitante, EstadisticasGlobalesDTO estadisticas) {
        validarSolicitante(solicitante);
        if (estadisticas == null) {
            throw new ApiException(new ApiError("ESTADISTICAS_INVALID_REQUEST",
                    "Las estadísticas a exportar son obligatorias", 400));
        }
        return estadisticas.getCsv() == null ? construirCsv(estadisticas) : estadisticas.getCsv();
    }

    private void validar(Solicitante solicitante, LocalDate desde, LocalDate hasta) {
        validarSolicitante(solicitante);
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new ApiException(new ApiError("ESTADISTICAS_INVALID_REQUEST",
                    "El periodo de las estadísticas no es válido", 400));
        }
    }

    private void validarSolicitante(Solicitante solicitante) {
        if (solicitante == null || solicitante.getDni() == null
                || solicitante.getDni().isBlank()) {
            throw new ApiException(new ApiError("UNAUTHORIZED",
                    "Debe identificarse mediante un DNI válido", 401));
        }
        if (solicitante.getRol() != RolSolicitante.ADMINISTRADOR) {
            throw new ApiException(new ApiError("FORBIDDEN",
                    "Solo el administrador puede consultar estadísticas globales", 403));
        }
    }

    private String tipoFiltro(Long tipoPruebaId) {
        if (tipoPruebaId == null) {
            return null;
        }
        if (tipoPruebaId == 1L) {
            return "Radiografía de tórax";
        }
        if (tipoPruebaId == 2L) {
            return "TAC abdominal";
        }
        if (tipoPruebaId == 3L) {
            return "Resonancia magnética lumbar";
        }
        throw new ApiException(new ApiError("TIPO_PRUEBA_NOT_FOUND",
                "El tipo de prueba indicado no existe", 404));
    }

    private List<FilaEstadisticaDTO> demo() {
        List<FilaEstadisticaDTO> filas = new ArrayList<>();
        filas.add(new FilaEstadisticaDTO("PACIENTES", "TODOS", "TODOS", "TODOS", 10));
        filas.add(new FilaEstadisticaDTO("MEDICOS", "TODOS", "TODOS", "TODOS", 4));
        filas.add(new FilaEstadisticaDTO("USUARIOS", "PACIENTE", "TODOS", "TODOS", 6));
        filas.add(new FilaEstadisticaDTO("USUARIOS", "MEDICO", "TODOS", "TODOS", 3));
        filas.add(new FilaEstadisticaDTO("USUARIOS", "ADMINISTRATIVO", "TODOS", "TODOS", 2));
        filas.add(new FilaEstadisticaDTO("USUARIOS", "ADMINISTRADOR_SISTEMA", "TODOS", "TODOS", 1));
        filas.add(new FilaEstadisticaDTO("SOLICITUDES", "TODOS", "TAC abdominal", "PENDIENTE", 3));
        filas.add(new FilaEstadisticaDTO("SOLICITUDES", "TODOS", "Radiografía de tórax",
                "INFORMADA", 2));
        filas.add(new FilaEstadisticaDTO("CITAS", "TODOS", "TODOS", "CONFIRMADA", 5));
        filas.add(new FilaEstadisticaDTO("CITAS", "TODOS", "TODOS", "CANCELADA", 1));
        filas.add(new FilaEstadisticaDTO("INFORMES", "TODOS", "TODOS", "FIRMADO", 4));
        filas.add(new FilaEstadisticaDTO("NOTIFICACIONES", "TODOS", "TODOS", "ENVIADA", 5));
        filas.add(new FilaEstadisticaDTO("NOTIFICACIONES", "TODOS", "TODOS", "FALLIDA", 1));
        filas.add(new FilaEstadisticaDTO("LISTAS_ESPERA", "TODOS", "TAC abdominal",
                "EN_ESPERA", 2));
        filas.add(new FilaEstadisticaDTO("SEGUIMIENTOS", "TODOS", "TODOS", "PENDIENTE", 3));
        return filas;
    }

    private String construirCsv(EstadisticasGlobalesDTO estadisticas) {
        StringBuilder csv = new StringBuilder();
        csv.append("Modulo;Rol;TipoPrueba;Estado;Cantidad\n");
        for (FilaEstadisticaDTO fila : estadisticas.getFilas()) {
            csv.append(fila.getModulo()).append(';')
                    .append(fila.getRol()).append(';')
                    .append(fila.getTipoPrueba()).append(';')
                    .append(fila.getEstado()).append(';')
                    .append(fila.getCantidad()).append('\n');
        }
        return csv.toString();
    }
}
