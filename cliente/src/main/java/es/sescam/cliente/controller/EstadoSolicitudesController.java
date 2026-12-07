package es.sescam.cliente.controller;

import java.time.LocalDate;
import java.util.List;

import es.sescam.cliente.model.EstadoSolicitud;
import es.sescam.cliente.model.HuecoAgendaDTO;
import es.sescam.cliente.model.SolicitudEstadoDTO;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Contrato del controlador de presentación del estado de solicitudes y agendas
 * (CU-08).
 */
public interface EstadoSolicitudesController {

    /**
     * Consulta las solicitudes del médico autenticado.
     *
     * @param solicitante médico autenticado
     */
    void consultarMisSolicitudes(Solicitante solicitante);

    /**
     * Consulta el detalle de una solicitud.
     *
     * @param solicitante médico autenticado
     * @param solicitudId identificador de la solicitud
     */
    void consultarDetalle(Solicitante solicitante, Long solicitudId);

    /**
     * Consulta la disponibilidad de la agenda.
     *
     * @param solicitante médico autenticado
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     */
    void consultarDisponibilidad(Solicitante solicitante, LocalDate desde, LocalDate hasta);

    /**
     * Actualiza el estado de una solicitud.
     *
     * @param solicitante usuario administrativo
     * @param solicitudId identificador de la solicitud
     * @param nuevoEstado nuevo estado
     */
    void actualizarEstado(Solicitante solicitante, Long solicitudId,
                          EstadoSolicitud nuevoEstado);

    /**
     * Muestra la lista de solicitudes.
     *
     * @param solicitudes solicitudes con su estado
     */
    void mostrarSolicitudes(List<SolicitudEstadoDTO> solicitudes);

    /**
     * Muestra el detalle de una solicitud.
     *
     * @param solicitud estado de la solicitud
     */
    void mostrarDetalle(SolicitudEstadoDTO solicitud);

    /**
     * Muestra la disponibilidad de la agenda.
     *
     * @param disponibilidad disponibilidad por día
     */
    void mostrarDisponibilidad(List<HuecoAgendaDTO> disponibilidad);

    /**
     * Muestra un mensaje informativo.
     *
     * @param mensaje texto del mensaje
     */
    void mostrarMensaje(String mensaje);

    /**
     * Muestra una confirmación.
     *
     * @param mensaje texto de confirmación
     */
    void mostrarConfirmacion(String mensaje);

    /**
     * Muestra un error.
     *
     * @param mensaje texto del error
     */
    void mostrarError(String mensaje);
}
