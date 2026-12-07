package es.sescam.cliente.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.EstadoSolicitud;
import es.sescam.cliente.model.HuecoAgendaDTO;
import es.sescam.cliente.model.SolicitudEstadoDTO;
import es.sescam.cliente.service.api.EstadoSolicitudesApiClient;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.EstadoSolicitudesView;

/**
 * Implementación del controlador de presentación del estado de solicitudes y
 * agendas (CU-08). Captura los errores de la API y los comunica a la vista.
 */
public class EstadoSolicitudesControllerImpl implements EstadoSolicitudesController {

    private final EstadoSolicitudesApiClient apiClient;
    private final EstadoSolicitudesView view;

    /**
     * Crea el controlador con el cliente de API y la vista.
     *
     * @param apiClient cliente de la API
     * @param view vista del estado de solicitudes
     */
    public EstadoSolicitudesControllerImpl(EstadoSolicitudesApiClient apiClient,
                                           EstadoSolicitudesView view) {
        this.apiClient = Objects.requireNonNull(apiClient, "apiClient");
        this.view = Objects.requireNonNull(view, "view");
    }

    @Override
    public void consultarMisSolicitudes(Solicitante solicitante) {
        try {
            view.mostrarSolicitudes(apiClient.listarMisSolicitudes(solicitante));
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getError().getMessage());
        }
    }

    @Override
    public void consultarDetalle(Solicitante solicitante, Long solicitudId) {
        try {
            view.mostrarDetalle(apiClient.obtenerDetalle(solicitante, solicitudId));
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getError().getMessage());
        }
    }

    @Override
    public void consultarDisponibilidad(Solicitante solicitante, LocalDate desde,
                                        LocalDate hasta) {
        try {
            view.mostrarDisponibilidad(apiClient.listarDisponibilidadAgenda(solicitante,
                    desde, hasta));
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getError().getMessage());
        }
    }

    @Override
    public void actualizarEstado(Solicitante solicitante, Long solicitudId,
                                 EstadoSolicitud nuevoEstado) {
        try {
            view.mostrarDetalle(apiClient.actualizarEstado(solicitante, solicitudId,
                    nuevoEstado));
            view.mostrarConfirmacion("Estado actualizado correctamente");
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getError().getMessage());
        }
    }

    @Override
    public void mostrarSolicitudes(List<SolicitudEstadoDTO> solicitudes) {
        view.mostrarSolicitudes(solicitudes);
    }

    @Override
    public void mostrarDetalle(SolicitudEstadoDTO solicitud) {
        view.mostrarDetalle(solicitud);
    }

    @Override
    public void mostrarDisponibilidad(List<HuecoAgendaDTO> disponibilidad) {
        view.mostrarDisponibilidad(disponibilidad);
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        view.mostrarMensaje(mensaje);
    }

    @Override
    public void mostrarConfirmacion(String mensaje) {
        view.mostrarConfirmacion(mensaje);
    }

    @Override
    public void mostrarError(String mensaje) {
        view.mostrarError(mensaje);
    }
}
