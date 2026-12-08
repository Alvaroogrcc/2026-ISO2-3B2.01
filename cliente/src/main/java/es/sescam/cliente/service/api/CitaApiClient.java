package es.sescam.cliente.service.api;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import es.sescam.cliente.model.CitaDTO;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

/**
 * Contrato API específico para la entidad Cita.
 * El solicitante se identifica por DNI único para controlar acceso.
 */
public interface CitaApiClient {

    String getBaseUrl();

    List<CitaDTO> obtenerCitasPaciente(Solicitante solicitante, Long pacienteId);

    CitaDTO obtenerCita(Solicitante solicitante, Long citaId);

    /**
     * Asigna una cita pendiente a través del canal remoto.
     *
     * @param solicitante identidad del administrativo que opera
     * @param citaId identificador de la cita pendiente
     * @param fecha nueva fecha
     * @param hora nueva hora
     * @return la cita confirmada devuelta por el servidor
     * @throws ApiException si la identidad no es válida, el rol no es administrativo o la cita no existe
     */
    CitaDTO asignarCita(Solicitante solicitante, Long citaId, LocalDate fecha, LocalTime hora);

    /**
     * Reprograma una cita confirmada a través del canal remoto.
     *
     * @param solicitante identidad del administrativo que opera
     * @param citaId identificador de la cita
     * @param fecha nueva fecha
     * @param hora nueva hora
     * @return la cita reprogramada devuelta por el servidor
     * @throws ApiException si la identidad, el rol o los datos de la cita no son válidos
     */
    CitaDTO reprogramarCita(Solicitante solicitante, Long citaId, LocalDate fecha, LocalTime hora);

    /**
     * Cancela una cita a través del canal remoto.
     *
     * @param solicitante identidad del administrativo que opera
     * @param citaId identificador de la cita
     * @return la cita cancelada devuelta por el servidor
     * @throws ApiException si la identidad, el rol o la cita no son válidos
     */
    CitaDTO cancelarCita(Solicitante solicitante, Long citaId);

    /**
     * Confirma la asistencia a una cita.
     *
     * @param solicitante paciente propietario o administrador
     * @param citaId identificador de la cita
     * @return la cita confirmada
     * @throws ApiException si la identidad, el rol o la cita no son válidos
     */
    default CitaDTO confirmarCita(Solicitante solicitante, Long citaId) {
        throw new UnsupportedOperationException("confirmarCita no implementado");
    }

    /**
     * Solicita un cambio de fecha y hora de una cita.
     *
     * @param solicitante paciente propietario o administrador
     * @param citaId identificador de la cita
     * @param fecha fecha solicitada
     * @param hora hora solicitada
     * @param motivo motivo del cambio
     * @return la cita con la solicitud registrada
     * @throws ApiException si la identidad, el rol o los datos no son válidos
     */
    default CitaDTO solicitarCambioCita(Solicitante solicitante, Long citaId, LocalDate fecha,
                                        LocalTime hora, String motivo) {
        throw new UnsupportedOperationException("solicitarCambioCita no implementado");
    }

    /**
     * Acepta una solicitud de cambio.
     *
     * @param solicitante administrador que resuelve la solicitud
     * @param citaId identificador de la cita
     * @return la cita reprogramada
     * @throws ApiException si la identidad, el rol o la cita no son válidos
     */
    default CitaDTO aceptarCambioCita(Solicitante solicitante, Long citaId) {
        throw new UnsupportedOperationException("aceptarCambioCita no implementado");
    }

    /**
     * Rechaza una solicitud de cambio.
     *
     * @param solicitante administrador que resuelve la solicitud
     * @param citaId identificador de la cita
     * @return la cita original confirmada
     * @throws ApiException si la identidad, el rol o la cita no son válidos
     */
    default CitaDTO rechazarCambioCita(Solicitante solicitante, Long citaId) {
        throw new UnsupportedOperationException("rechazarCambioCita no implementado");
    }
}
