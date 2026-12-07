package es.sescam.cliente.controller;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import es.sescam.cliente.model.IncidenciaDTO;
import es.sescam.cliente.model.RegistroRealizacionDTO;
import es.sescam.cliente.service.api.RegistroRealizacionApiClient;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.RegistroRealizacionView;

/**
 * Implementación del controlador de presentación del CU-10.
 */
public class RegistroRealizacionControllerImpl implements RegistroRealizacionController {

    private final RegistroRealizacionApiClient apiClient;
    private final RegistroRealizacionView view;

    /**
     * Crea el controlador con la API y la vista inyectadas.
     *
     * @param apiClient contrato API de registro de realización
     * @param view vista donde se muestran los resultados
     */
    public RegistroRealizacionControllerImpl(RegistroRealizacionApiClient apiClient,
                                             RegistroRealizacionView view) {
        this.apiClient = Objects.requireNonNull(apiClient, "apiClient");
        this.view = Objects.requireNonNull(view, "view");
    }

    @Override
    public void registrar(Solicitante solicitante, RegistroRealizacionDTO realizacion) {
        gestionar(() -> apiClient.registrar(solicitante, realizacion), "Realización registrada");
    }

    @Override
    public void consultarPorCita(Solicitante solicitante, Long citaId) {
        gestionar(() -> apiClient.obtenerPorCita(solicitante, citaId), null);
    }

    @Override
    public void consultarIncidenciasPorSolicitud(Solicitante solicitante, Long solicitudId) {
        gestionarLista(() -> apiClient.listarIncidenciasPorSolicitud(solicitante, solicitudId));
    }

    @Override
    public void consultarIncidenciasPorPaciente(Solicitante solicitante, Long pacienteId) {
        gestionarLista(() -> apiClient.listarIncidenciasPorPaciente(solicitante, pacienteId));
    }

    @Override
    public void mostrarRegistro(RegistroRealizacionDTO registro) {
        view.mostrarRegistro(registro);
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        view.mostrarMensaje(mensaje);
    }

    private void gestionar(Supplier<RegistroRealizacionDTO> operacion, String confirmacion) {
        try {
            RegistroRealizacionDTO registro = operacion.get();
            view.mostrarRegistro(registro);
            if (confirmacion != null) {
                view.mostrarMensaje(confirmacion);
            }
        } catch (ApiException e) {
            view.mostrarMensaje(e.getError().getMessage());
        }
    }

    private void gestionarLista(Supplier<List<IncidenciaDTO>> operacion) {
        try {
            view.mostrarIncidencias(operacion.get());
        } catch (ApiException e) {
            view.mostrarMensaje(e.getError().getMessage());
        }
    }
}
