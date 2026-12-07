package es.sescam.cliente.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.AgendaMedicaDTO;
import es.sescam.cliente.model.ExcepcionAgendaDTO;
import es.sescam.cliente.model.HuecoAgendaDTO;
import es.sescam.cliente.service.api.AgendaMedicaApiClient;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.AgendaMedicaView;

/**
 * Implementación del controlador de presentación del CU-14: delega en la API y
 * traduce los errores de ésta a mensajes de la vista.
 */
public class AgendaMedicaControllerImpl implements AgendaMedicaController {

    private final AgendaMedicaApiClient apiClient;
    private final AgendaMedicaView view;

    /**
     * Crea el controlador con la API y la vista de agendas médicas.
     *
     * @param apiClient cliente de la API de agendas médicas
     * @param view vista de agendas médicas
     */
    public AgendaMedicaControllerImpl(AgendaMedicaApiClient apiClient, AgendaMedicaView view) {
        this.apiClient = Objects.requireNonNull(apiClient, "apiClient");
        this.view = Objects.requireNonNull(view, "view");
    }

    @Override
    public void crearAgenda(Solicitante solicitante, AgendaMedicaDTO agenda) {
        ejecutar(() -> {
            apiClient.crearAgenda(solicitante, agenda);
            view.mostrarMensaje("Agenda médica guardada correctamente");
        });
    }

    @Override
    public void editarAgenda(Solicitante solicitante, Long id, AgendaMedicaDTO datos) {
        ejecutar(() -> {
            apiClient.actualizarAgenda(solicitante, id, datos);
            view.mostrarMensaje("Agenda médica actualizada correctamente");
        });
    }

    @Override
    public void eliminarAgenda(Solicitante solicitante, Long id) {
        ejecutar(() -> {
            apiClient.eliminarAgenda(solicitante, id);
            view.mostrarMensaje("Agenda médica eliminada correctamente");
        });
    }

    @Override
    public void listarAgendas(Solicitante solicitante, Long doctorId) {
        ejecutar(() -> view.mostrarAgendas(apiClient.listarAgendas(solicitante, doctorId)));
    }

    @Override
    public void bloquearExcepcion(Solicitante solicitante, ExcepcionAgendaDTO excepcion) {
        ejecutar(() -> {
            apiClient.bloquearExcepcion(solicitante, excepcion);
            view.mostrarMensaje("Excepción de agenda bloqueada correctamente");
        });
    }

    @Override
    public void eliminarExcepcion(Solicitante solicitante, Long id) {
        ejecutar(() -> {
            apiClient.eliminarExcepcion(solicitante, id);
            view.mostrarMensaje("Excepción de agenda eliminada correctamente");
        });
    }

    @Override
    public void listarExcepciones(Solicitante solicitante, Long doctorId) {
        ejecutar(() -> view.mostrarExcepciones(apiClient.listarExcepciones(solicitante, doctorId)));
    }

    @Override
    public void consultarDisponibilidad(Solicitante solicitante, Long doctorId, LocalDate desde,
                                        LocalDate hasta) {
        ejecutar(() -> view.mostrarDisponibilidad(
                apiClient.consultarDisponibilidad(solicitante, doctorId, desde, hasta)));
    }

    @Override
    public void mostrarAgendas(List<AgendaMedicaDTO> agendas) {
        view.mostrarAgendas(agendas);
    }

    @Override
    public void mostrarExcepciones(List<ExcepcionAgendaDTO> excepciones) {
        view.mostrarExcepciones(excepciones);
    }

    @Override
    public void mostrarDisponibilidad(List<HuecoAgendaDTO> disponibilidad) {
        view.mostrarDisponibilidad(disponibilidad);
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        view.mostrarMensaje(mensaje);
    }

    private void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (ApiException e) {
            view.mostrarMensaje(e.getError().getMessage());
        }
    }
}
