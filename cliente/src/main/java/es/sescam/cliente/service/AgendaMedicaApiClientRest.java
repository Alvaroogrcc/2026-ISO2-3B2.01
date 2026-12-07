package es.sescam.cliente.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.AgendaMedicaDTO;
import es.sescam.cliente.model.ExcepcionAgendaDTO;
import es.sescam.cliente.model.HuecoAgendaDTO;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;

/**
 * Implementación REST del contrato de agendas médicas (CU-14).
 * <p>
 * Mantiene el patrón del resto de API clients del proyecto: valida identidad,
 * rol y datos de entrada. La llamada HTTP real queda pendiente según
 * DECISIONS.md, por lo que las agendas y excepciones se conservan en memoria
 * durante la sesión del cliente.
 * </p>
 */
public class AgendaMedicaApiClientRest implements AgendaMedicaApiClient {

    private final String baseUrl;
    private final List<AgendaMedicaDTO> agendas = new ArrayList<>();
    private final List<ExcepcionAgendaDTO> excepciones = new ArrayList<>();
    private long secuenciaAgendas;
    private long secuenciaExcepciones;

    /**
     * Crea el cliente con la URL base de la API.
     *
     * @param baseUrl URL base de la API
     */
    public AgendaMedicaApiClientRest(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
    }

    @Override
    public String getBaseUrl() {
        return baseUrl;
    }

    @Override
    public List<AgendaMedicaDTO> listarAgendas(Solicitante solicitante, Long doctorId) {
        validarAdministrador(solicitante);
        List<AgendaMedicaDTO> resultado = new ArrayList<>();
        for (AgendaMedicaDTO agenda : agendas) {
            if (doctorId == null || doctorId.equals(agenda.getDoctorId())) {
                resultado.add(agenda);
            }
        }
        resultado.sort(Comparator.comparing(AgendaMedicaDTO::getFecha)
                .thenComparing(AgendaMedicaDTO::getHoraInicio));
        return resultado;
    }

    @Override
    public AgendaMedicaDTO crearAgenda(Solicitante solicitante, AgendaMedicaDTO agenda) {
        validarAdministrador(solicitante);
        validarAgenda(agenda);
        agenda.setId(++secuenciaAgendas);
        agendas.add(agenda);
        return agenda;
    }

    @Override
    public AgendaMedicaDTO actualizarAgenda(Solicitante solicitante, Long id,
                                            AgendaMedicaDTO datos) {
        validarAdministrador(solicitante);
        validarId(id, "agenda");
        validarAgenda(datos);
        AgendaMedicaDTO actual = buscarAgenda(id);
        datos.setId(actual.getId());
        agendas.set(agendas.indexOf(actual), datos);
        return datos;
    }

    @Override
    public void eliminarAgenda(Solicitante solicitante, Long id) {
        validarAdministrador(solicitante);
        validarId(id, "agenda");
        agendas.remove(buscarAgenda(id));
    }

    @Override
    public List<ExcepcionAgendaDTO> listarExcepciones(Solicitante solicitante, Long doctorId) {
        validarAdministrador(solicitante);
        List<ExcepcionAgendaDTO> resultado = new ArrayList<>();
        for (ExcepcionAgendaDTO excepcion : excepciones) {
            if (doctorId == null || doctorId.equals(excepcion.getDoctorId())) {
                resultado.add(excepcion);
            }
        }
        return resultado;
    }

    @Override
    public ExcepcionAgendaDTO bloquearExcepcion(Solicitante solicitante,
                                                ExcepcionAgendaDTO excepcion) {
        validarAdministrador(solicitante);
        validarExcepcion(excepcion);
        excepcion.setId(++secuenciaExcepciones);
        excepciones.add(excepcion);
        return excepcion;
    }

    @Override
    public void eliminarExcepcion(Solicitante solicitante, Long id) {
        validarAdministrador(solicitante);
        validarId(id, "excepción");
        excepciones.remove(buscarExcepcion(id));
    }

    @Override
    public List<HuecoAgendaDTO> consultarDisponibilidad(Solicitante solicitante, Long doctorId,
                                                        LocalDate desde, LocalDate hasta) {
        validarAdministrador(solicitante);
        if (doctorId == null) {
            throw new ApiException(new ApiError("AGENDA_INVALID_REQUEST",
                    "El médico es obligatorio para consultar la disponibilidad", 400));
        }
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new ApiException(new ApiError("AGENDA_INVALID_REQUEST",
                    "El periodo de la disponibilidad no es válido", 400));
        }

        List<HuecoAgendaDTO> disponibilidad = new ArrayList<>();
        LocalDate fecha = desde;
        while (!fecha.isAfter(hasta)) {
            if (!estaBloqueada(doctorId, fecha)) {
                for (AgendaMedicaDTO agenda : agendas) {
                    if (doctorId.equals(agenda.getDoctorId()) && fecha.equals(agenda.getFecha())
                            && Boolean.TRUE.equals(agenda.getActiva())) {
                        disponibilidad.add(crearHueco(agenda));
                    }
                }
            }
            fecha = fecha.plusDays(1);
        }
        disponibilidad.sort(Comparator.comparing(HuecoAgendaDTO::getFecha)
                .thenComparing(HuecoAgendaDTO::getHoraInicio));
        return disponibilidad;
    }

    private HuecoAgendaDTO crearHueco(AgendaMedicaDTO agenda) {
        int capacidad = agenda.getCapacidad();
        long minutos = Duration.between(agenda.getHoraInicio(), agenda.getHoraFin()).toMinutes();
        long duracionSlot = Math.max(1, minutos / capacidad);
        List<LocalTime> horasLibres = new ArrayList<>();
        for (int indice = 0; indice < capacidad; indice++) {
            LocalTime inicioSlot = agenda.getHoraInicio().plusMinutes(duracionSlot * indice);
            if (!inicioSlot.isBefore(agenda.getHoraFin())) {
                break;
            }
            horasLibres.add(inicioSlot);
        }
        return new HuecoAgendaDTO(agenda.getFecha(), agenda.getHoraInicio(), agenda.getHoraFin(),
                capacidad, 0, capacidad, horasLibres);
    }

    private boolean estaBloqueada(Long doctorId, LocalDate fecha) {
        for (ExcepcionAgendaDTO excepcion : excepciones) {
            if (doctorId.equals(excepcion.getDoctorId())
                    && excepcion.getFechaInicio() != null && excepcion.getFechaFin() != null
                    && !fecha.isBefore(excepcion.getFechaInicio())
                    && !fecha.isAfter(excepcion.getFechaFin())) {
                return true;
            }
        }
        return false;
    }

    private AgendaMedicaDTO buscarAgenda(Long id) {
        for (AgendaMedicaDTO agenda : agendas) {
            if (id.equals(agenda.getId())) {
                return agenda;
            }
        }
        throw new ApiException(new ApiError("AGENDA_NOT_FOUND",
                "No se ha encontrado la agenda indicada", 404));
    }

    private ExcepcionAgendaDTO buscarExcepcion(Long id) {
        for (ExcepcionAgendaDTO excepcion : excepciones) {
            if (id.equals(excepcion.getId())) {
                return excepcion;
            }
        }
        throw new ApiException(new ApiError("EXCEPCION_NOT_FOUND",
                "No se ha encontrado la excepción de agenda indicada", 404));
    }

    private void validarAdministrador(Solicitante solicitante) {
        if (solicitante == null || solicitante.getDni() == null
                || solicitante.getDni().isBlank()) {
            throw new ApiException(new ApiError("UNAUTHORIZED",
                    "Debe identificarse mediante un DNI válido", 401));
        }
        if (solicitante.getRol() != RolSolicitante.ADMINISTRADOR) {
            throw new ApiException(new ApiError("FORBIDDEN",
                    "Solo admisión puede configurar agendas médicas", 403));
        }
    }

    private void validarAgenda(AgendaMedicaDTO agenda) {
        if (agenda == null) {
            throw new ApiException(new ApiError("AGENDA_INVALID_REQUEST",
                    "La agenda no puede ser nula", 400));
        }
        if (agenda.getDoctorId() == null || agenda.getFecha() == null
                || agenda.getHoraInicio() == null || agenda.getHoraFin() == null) {
            throw new ApiException(new ApiError("AGENDA_INVALID_REQUEST",
                    "Médico, fecha y franja horaria son obligatorios", 400));
        }
        if (!agenda.getHoraInicio().isBefore(agenda.getHoraFin())) {
            throw new ApiException(new ApiError("AGENDA_INVALID_REQUEST",
                    "La hora de inicio debe ser anterior a la hora de fin", 400));
        }
        if (agenda.getCapacidad() == null || agenda.getCapacidad() <= 0) {
            throw new ApiException(new ApiError("AGENDA_INVALID_REQUEST",
                    "La capacidad debe ser mayor que cero", 400));
        }
    }

    private void validarExcepcion(ExcepcionAgendaDTO excepcion) {
        if (excepcion == null) {
            throw new ApiException(new ApiError("EXCEPCION_INVALID_REQUEST",
                    "La excepción de agenda no puede ser nula", 400));
        }
        if (excepcion.getDoctorId() == null || excepcion.getFechaInicio() == null
                || excepcion.getFechaFin() == null) {
            throw new ApiException(new ApiError("EXCEPCION_INVALID_REQUEST",
                    "Médico y periodo de la excepción son obligatorios", 400));
        }
        if (excepcion.getFechaInicio().isAfter(excepcion.getFechaFin())) {
            throw new ApiException(new ApiError("EXCEPCION_INVALID_REQUEST",
                    "La fecha de inicio no puede ser posterior a la fecha de fin", 400));
        }
        if (excepcion.getMotivo() == null || excepcion.getMotivo().isBlank()) {
            throw new ApiException(new ApiError("EXCEPCION_INVALID_REQUEST",
                    "El motivo de la excepción es obligatorio", 400));
        }
    }

    private void validarId(Long id, String nombre) {
        if (id == null) {
            throw new ApiException(new ApiError("AGENDA_INVALID_REQUEST",
                    "El id de " + nombre + " no puede ser nulo", 400));
        }
    }
}
