package es.sescam.cliente.soporte;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.InformeOperativoDTO;
import es.sescam.cliente.model.TipoInformeOperativo;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.service.api.InformeOperativoApiClient;

/**
 * Implementación de contrato de informes operativos (CU-16) sin llamadas HTTP
 * reales. Solo el administrador puede generar y exportar informes.
 */
public class InformeOperativoApiClientDemo implements InformeOperativoApiClient {

    private final String baseUrl;

    /**
     * Crea el cliente con la URL base de la API.
     *
     * @param baseUrl URL base
     */
    public InformeOperativoApiClientDemo(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
    }

    @Override
    public String getBaseUrl() {
        return baseUrl;
    }

    @Override
    public InformeOperativoDTO generarOcupacion(Solicitante solicitante, LocalDate desde,
                                                LocalDate hasta) {
        validar(solicitante, desde, hasta);
        List<String> columnas = List.of("Fecha", "Doctor", "Slots", "Ocupados", "Libres",
                "Ocupacion %");
        List<List<String>> filas = new ArrayList<>();
        filas.add(List.of(desde.toString(), "Médico Demo", "24", "16", "8", "66 %"));
        filas.add(List.of(desde.toString(), "Médico Dos", "24", "4", "20", "16 %"));
        return informe(TipoInformeOperativo.OCUPACION, desde, hasta, columnas, filas);
    }

    @Override
    public InformeOperativoDTO generarTiemposEspera(Solicitante solicitante, LocalDate desde,
                                                     LocalDate hasta) {
        validar(solicitante, desde, hasta);
        List<String> columnas = List.of("Prueba", "Prioridad", "Asignaciones",
                "Espera media (dias)", "Espera maxima (dias)");
        List<List<String>> filas = new ArrayList<>();
        filas.add(List.of("TAC abdominal", "URGENTE", "2", "1,5", "3"));
        filas.add(List.of("Radiografía de tórax", "ORDINARIA", "3", "4,0", "7"));
        return informe(TipoInformeOperativo.TIEMPOS_ESPERA, desde, hasta, columnas, filas);
    }

    @Override
    public InformeOperativoDTO generarCancelaciones(Solicitante solicitante, LocalDate desde,
                                                    LocalDate hasta) {
        validar(solicitante, desde, hasta);
        List<String> columnas = List.of("Fecha", "Hora", "Doctor", "Paciente");
        List<List<String>> filas = new ArrayList<>();
        filas.add(List.of(desde.toString(), "08:30", "Médico Demo", "Paciente Demo"));
        return informe(TipoInformeOperativo.CANCELACIONES, desde, hasta, columnas, filas);
    }

    @Override
    public String exportar(Solicitante solicitante, InformeOperativoDTO informe) {
        if (solicitante == null || solicitante.getDni() == null
                || solicitante.getDni().isBlank()) {
            throw new ApiException(new ApiError("UNAUTHORIZED",
                    "Debe identificarse mediante un DNI válido", 401));
        }
        if (solicitante.getRol() != RolSolicitante.ADMINISTRADOR) {
            throw new ApiException(new ApiError("FORBIDDEN",
                    "Solo el administrador puede exportar informes operativos", 403));
        }
        if (informe == null) {
            throw new ApiException(new ApiError("INFORME_INVALID_REQUEST",
                    "El informe a exportar es obligatorio", 400));
        }
        return informe.getCsv() == null ? construirCsv(informe) : informe.getCsv();
    }

    private void validar(Solicitante solicitante, LocalDate desde, LocalDate hasta) {
        if (solicitante == null || solicitante.getDni() == null
                || solicitante.getDni().isBlank()) {
            throw new ApiException(new ApiError("UNAUTHORIZED",
                    "Debe identificarse mediante un DNI válido", 401));
        }
        if (solicitante.getRol() != RolSolicitante.ADMINISTRADOR) {
            throw new ApiException(new ApiError("FORBIDDEN",
                    "Solo el administrador puede generar informes operativos", 403));
        }
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new ApiException(new ApiError("INFORME_INVALID_REQUEST",
                    "El periodo del informe no es válido", 400));
        }
    }

    private InformeOperativoDTO informe(TipoInformeOperativo tipo, LocalDate desde,
                                        LocalDate hasta, List<String> columnas,
                                        List<List<String>> filas) {
        InformeOperativoDTO informe = new InformeOperativoDTO(tipo, desde, hasta, columnas,
                filas, null);
        informe.setCsv(construirCsv(informe));
        return informe;
    }

    private String construirCsv(InformeOperativoDTO informe) {
        StringBuilder csv = new StringBuilder();
        csv.append(String.join(";", informe.getColumnas())).append('\n');
        for (List<String> fila : informe.getFilas()) {
            csv.append(String.join(";", fila)).append('\n');
        }
        return csv.toString();
    }
}
