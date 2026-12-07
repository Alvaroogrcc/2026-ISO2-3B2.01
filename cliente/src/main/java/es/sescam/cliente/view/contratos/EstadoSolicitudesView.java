package es.sescam.cliente.view.contratos;

import java.util.List;

import es.sescam.cliente.model.HuecoAgendaDTO;
import es.sescam.cliente.model.SolicitudEstadoDTO;

/**
 * Contrato de vista del estado de solicitudes y agendas (CU-08).
 */
public interface EstadoSolicitudesView {

    /**
     * Muestra las solicitudes del médico.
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
