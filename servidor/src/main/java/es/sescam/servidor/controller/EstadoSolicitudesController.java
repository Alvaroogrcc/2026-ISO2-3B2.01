package es.sescam.servidor.controller;

import java.time.LocalDate;
import java.util.List;

import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.HuecoAgenda;
import es.sescam.servidor.model.SolicitudEstado;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Contrato de entrada del estado de solicitudes y agendas (CU-08).
 * <p>
 * La puerta de entrada delega en el servicio; las reglas de negocio y la
 * auditoría viven en la capa de servicio.
 * </p>
 */
public interface EstadoSolicitudesController {

    /**
     * Lista las solicitudes del médico autenticado.
     *
     * @param medico médico autenticado
     * @return solicitudes con su estado
     */
    List<SolicitudEstado> listarMisSolicitudes(Usuario medico);

    /**
     * Obtiene el detalle del estado de una solicitud.
     *
     * @param medico médico autenticado
     * @param solicitudId identificador de la solicitud
     * @return estado de la solicitud
     */
    SolicitudEstado obtenerDetalle(Usuario medico, Long solicitudId);

    /**
     * Consulta la disponibilidad de la agenda del médico.
     *
     * @param medico médico autenticado
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @return disponibilidad por día
     */
    List<HuecoAgenda> listarDisponibilidadAgenda(Usuario medico, LocalDate desde,
                                                 LocalDate hasta);

    /**
     * Actualiza el estado de una solicitud.
     *
     * @param usuario usuario administrativo o administrador
     * @param solicitudId identificador de la solicitud
     * @param nuevoEstado nuevo estado
     * @return estado actualizado
     */
    SolicitudEstado actualizarEstado(Usuario usuario, Long solicitudId,
                                     EstadoSolicitud nuevoEstado);
}
