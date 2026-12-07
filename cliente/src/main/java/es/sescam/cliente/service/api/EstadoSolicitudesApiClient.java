package es.sescam.cliente.service.api;

import java.time.LocalDate;
import java.util.List;

import es.sescam.cliente.model.EstadoSolicitud;
import es.sescam.cliente.model.HuecoAgendaDTO;
import es.sescam.cliente.model.SolicitudEstadoDTO;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Contrato API del estado de solicitudes y agendas (CU-08).
 */
public interface EstadoSolicitudesApiClient {

    /**
     * Devuelve la URL base de la API.
     *
     * @return URL base
     */
    String getBaseUrl();

    /**
     * Lista las solicitudes del médico autenticado.
     *
     * @param solicitante médico autenticado
     * @return solicitudes con su estado
     */
    List<SolicitudEstadoDTO> listarMisSolicitudes(Solicitante solicitante);

    /**
     * Obtiene el detalle del estado de una solicitud.
     *
     * @param solicitante médico autenticado
     * @param solicitudId identificador de la solicitud
     * @return estado de la solicitud
     */
    SolicitudEstadoDTO obtenerDetalle(Solicitante solicitante, Long solicitudId);

    /**
     * Consulta la disponibilidad de la agenda del médico.
     *
     * @param solicitante médico autenticado
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @return disponibilidad por día
     */
    List<HuecoAgendaDTO> listarDisponibilidadAgenda(Solicitante solicitante,
                                                    LocalDate desde, LocalDate hasta);

    /**
     * Actualiza el estado de una solicitud.
     *
     * @param solicitante usuario administrativo
     * @param solicitudId identificador de la solicitud
     * @param nuevoEstado nuevo estado
     * @return estado actualizado
     */
    SolicitudEstadoDTO actualizarEstado(Solicitante solicitante, Long solicitudId,
                                        EstadoSolicitud nuevoEstado);
}
