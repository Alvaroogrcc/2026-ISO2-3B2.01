package es.sescam.cliente.soporte;


import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.EstadoSolicitud;
import es.sescam.cliente.model.HuecoAgendaDTO;
import es.sescam.cliente.model.PrioridadSolicitud;
import es.sescam.cliente.model.SolicitudEstadoDTO;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.service.api.EstadoSolicitudesApiClient;

/**
 * Implementación de contrato del estado de solicitudes y agendas (CU-08) sin
 * llamadas HTTP reales. Valida el solicitante y devuelve datos de demostración
 * coherentes.
 */
public class EstadoSolicitudesApiClientDemo implements EstadoSolicitudesApiClient {

    private final String baseUrl;
    private final List<SolicitudEstadoDTO> solicitudes;

    /**
     * Crea el cliente con la URL base y sus solicitudes de demostración.
     *
     * @param baseUrl URL base de la API
     */
    public EstadoSolicitudesApiClientDemo(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
        this.solicitudes = crearSolicitudesDemo();
    }

    @Override
    public String getBaseUrl() {
        return baseUrl;
    }

    @Override
    public List<SolicitudEstadoDTO> listarMisSolicitudes(Solicitante solicitante) {
        exigirDoctor(solicitante);
        List<SolicitudEstadoDTO> resultado = new ArrayList<>();
        for (SolicitudEstadoDTO solicitud : solicitudes) {
            resultado.add(copiar(solicitud));
        }
        return resultado;
    }

    @Override
    public SolicitudEstadoDTO obtenerDetalle(Solicitante solicitante, Long solicitudId) {
        exigirDoctor(solicitante);
        return copiar(buscar(solicitudId));
    }

    @Override
    public List<HuecoAgendaDTO> listarDisponibilidadAgenda(Solicitante solicitante,
                                                           LocalDate desde, LocalDate hasta) {
        exigirDoctor(solicitante);
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new ApiException(new ApiError("AGENDA_INVALID_REQUEST",
                    "El periodo de la agenda no es válido", 400));
        }
        List<LocalTime> libres = new ArrayList<>();
        for (int hora = 8; hora < 14; hora++) {
            libres.add(LocalTime.of(hora, 0));
        }
        List<HuecoAgendaDTO> disponibilidad = new ArrayList<>();
        disponibilidad.add(new HuecoAgendaDTO(desde, LocalTime.of(8, 0), LocalTime.of(14, 0),
                24, 2, libres.size(), libres));
        if (!desde.equals(hasta)) {
            disponibilidad.add(new HuecoAgendaDTO(hasta, LocalTime.of(8, 0),
                    LocalTime.of(14, 0), 24, 0, libres.size(), libres));
        }
        return disponibilidad;
    }

    @Override
    public SolicitudEstadoDTO actualizarEstado(Solicitante solicitante, Long solicitudId,
                                               EstadoSolicitud nuevoEstado) {
        exigirAdministrativo(solicitante);
        if (nuevoEstado == null) {
            throw new ApiException(new ApiError("ESTADO_INVALID_REQUEST",
                    "El nuevo estado es obligatorio", 400));
        }
        SolicitudEstadoDTO solicitud = buscar(solicitudId);
        solicitud.setEstado(nuevoEstado);
        return copiar(solicitud);
    }

    private void exigirDoctor(Solicitante solicitante) {
        validarSolicitante(solicitante);
        if (solicitante.getRol() != RolSolicitante.DOCTOR) {
            throw new ApiException(new ApiError("FORBIDDEN",
                    "Solo los médicos pueden consultar sus solicitudes y agendas", 403));
        }
    }

    private void exigirAdministrativo(Solicitante solicitante) {
        validarSolicitante(solicitante);
        if (solicitante.getRol() != RolSolicitante.ADMINISTRADOR) {
            throw new ApiException(new ApiError("FORBIDDEN",
                    "Solo admisión puede actualizar el estado de una solicitud", 403));
        }
    }

    private void validarSolicitante(Solicitante solicitante) {
        if (solicitante == null || solicitante.getDni() == null
                || solicitante.getDni().isBlank()) {
            throw new ApiException(new ApiError("UNAUTHORIZED",
                    "Debe identificarse mediante un DNI válido", 401));
        }
    }

    private SolicitudEstadoDTO buscar(Long solicitudId) {
        if (solicitudId == null) {
            throw new ApiException(new ApiError("SOLICITUD_INVALID_REQUEST",
                    "El identificador de la solicitud no puede ser nulo", 400));
        }
        for (SolicitudEstadoDTO solicitud : solicitudes) {
            if (solicitudId.equals(solicitud.getSolicitudId())) {
                return solicitud;
            }
        }
        throw new ApiException(new ApiError("SOLICITUD_NOT_FOUND",
                "No se ha encontrado la solicitud indicada", 404));
    }

    private List<SolicitudEstadoDTO> crearSolicitudesDemo() {
        List<SolicitudEstadoDTO> demo = new ArrayList<>();
        demo.add(new SolicitudEstadoDTO(101L, 1L, "Paciente Demo", 1L, "Radiografía de tórax",
                PrioridadSolicitud.ORDINARIA, EstadoSolicitud.CITADA,
                Instant.parse("2026-11-20T09:00:00Z"), 201L,
                LocalDate.of(2026, 11, 30), LocalTime.of(8, 30), "CONFIRMADA"));
        demo.add(new SolicitudEstadoDTO(102L, 2L, "Paciente Dos", 2L, "TAC abdominal",
                PrioridadSolicitud.PREFERENTE, EstadoSolicitud.PENDIENTE,
                Instant.parse("2026-11-22T10:00:00Z"), null, null, null, null));
        demo.add(new SolicitudEstadoDTO(103L, 3L, "Paciente Tres", 3L, "Resonancia lumbar",
                PrioridadSolicitud.URGENTE, EstadoSolicitud.REALIZADA,
                Instant.parse("2026-11-10T08:00:00Z"), 203L,
                LocalDate.of(2026, 11, 25), LocalTime.of(9, 0), "REALIZADA"));
        return demo;
    }

    private SolicitudEstadoDTO copiar(SolicitudEstadoDTO origen) {
        return new SolicitudEstadoDTO(origen.getSolicitudId(), origen.getPacienteId(),
                origen.getPacienteNombre(), origen.getTipoPruebaId(),
                origen.getTipoPruebaNombre(), origen.getPrioridad(), origen.getEstado(),
                origen.getFechaSolicitud(), origen.getCitaId(), origen.getFechaCita(),
                origen.getHoraCita(), origen.getEstadoCita());
    }
}
