package es.sescam.servidor.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.HuecoAgenda;
import es.sescam.servidor.model.SolicitudEstado;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.EstadoSolicitudesService;

/**
 * Implementación del controlador del estado de solicitudes y agendas (CU-08).
 * Solo delega en el servicio.
 */
public class EstadoSolicitudesControllerImpl implements EstadoSolicitudesController {

    private final EstadoSolicitudesService estadoSolicitudesService;

    /**
     * Crea el controlador con el servicio de estado de solicitudes.
     *
     * @param estadoSolicitudesService servicio de estado de solicitudes
     */
    public EstadoSolicitudesControllerImpl(EstadoSolicitudesService estadoSolicitudesService) {
        this.estadoSolicitudesService = Objects.requireNonNull(estadoSolicitudesService,
                "estadoSolicitudesService");
    }

    @Override
    public List<SolicitudEstado> listarMisSolicitudes(Usuario medico) {
        return estadoSolicitudesService.listarMisSolicitudes(medico);
    }

    @Override
    public SolicitudEstado obtenerDetalle(Usuario medico, Long solicitudId) {
        return estadoSolicitudesService.obtenerDetalle(medico, solicitudId);
    }

    @Override
    public List<HuecoAgenda> listarDisponibilidadAgenda(Usuario medico, LocalDate desde,
                                                        LocalDate hasta) {
        return estadoSolicitudesService.listarDisponibilidadAgenda(medico, desde, hasta);
    }

    @Override
    public SolicitudEstado actualizarEstado(Usuario usuario, Long solicitudId,
                                            EstadoSolicitud nuevoEstado) {
        return estadoSolicitudesService.actualizarEstado(usuario, solicitudId, nuevoEstado);
    }
}
