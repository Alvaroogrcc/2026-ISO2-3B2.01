package es.sescam.cliente.service.api;

import java.time.LocalDate;
import java.util.List;

import es.sescam.cliente.model.PeriodicidadDTO;
import es.sescam.cliente.model.ReglaSeguimientoDTO;
import es.sescam.cliente.model.SeguimientoDTO;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

/**
 * Contrato API del cliente para los seguimientos periódicos (CU-07).
 * El solicitante se identifica por DNI para aplicar el control de acceso.
 */
public interface SeguimientoApiClient {

    String getBaseUrl();

    /**
     * Programa una regla de seguimiento; solo lo permite un médico.
     *
     * @param solicitante médico que programa
     * @param solicitudId identificador de la solicitud de origen
     * @param periodicidad periodicidad elegida
     * @param numeroSeguimientos número de seguimientos a generar
     * @param fechaInicio fecha del primer seguimiento
     * @return la regla aplicada
     * @throws ApiException si la identidad, el rol o los parámetros no son válidos
     */
    ReglaSeguimientoDTO programar(Solicitante solicitante, Long solicitudId,
            PeriodicidadDTO periodicidad, int numeroSeguimientos, LocalDate fechaInicio);

    /**
     * Devuelve los seguimientos visibles para un paciente.
     *
     * @param solicitante usuario que consulta
     * @param pacienteId identificador del paciente
     * @return seguimientos del paciente; nunca nulo
     * @throws ApiException si la identidad o el rol no son válidos
     */
    List<SeguimientoDTO> listarPorPaciente(Solicitante solicitante, Long pacienteId);

    /**
     * Devuelve las reglas aplicadas a un paciente.
     *
     * @param solicitante usuario que consulta
     * @param pacienteId identificador del paciente
     * @return reglas del paciente; nunca nulo
     * @throws ApiException si la identidad o el rol no son válidos
     */
    List<ReglaSeguimientoDTO> listarReglasPorPaciente(Solicitante solicitante, Long pacienteId);

    /**
     * Cancela un seguimiento; solo lo permiten médicos y administradores.
     *
     * @param solicitante usuario que cancela
     * @param seguimientoId identificador del seguimiento
     * @return el seguimiento cancelado
     * @throws ApiException si la identidad, el rol o el identificador no son válidos
     */
    SeguimientoDTO cancelar(Solicitante solicitante, Long seguimientoId);

    /**
     * Reprograma la fecha prevista de un seguimiento.
     *
     * @param solicitante usuario que reprograma
     * @param seguimientoId identificador del seguimiento
     * @param nuevaFecha nueva fecha prevista
     * @return el seguimiento reprogramado
     * @throws ApiException si la identidad, el rol o los parámetros no son válidos
     */
    SeguimientoDTO reprogramar(Solicitante solicitante, Long seguimientoId, LocalDate nuevaFecha);
}
