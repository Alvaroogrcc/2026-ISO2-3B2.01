package es.sescam.cliente.controller;

import java.time.LocalDate;
import java.util.Objects;

import es.sescam.cliente.service.api.EstadisticaMedicoApiClient;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.EstadisticaMedicoView;

/**
 * Implementación del controlador de presentación de estadísticas del médico (CU-11).
 */
public class EstadisticaMedicoControllerImpl implements EstadisticaMedicoController {

    private final EstadisticaMedicoApiClient apiClient;
    private final EstadisticaMedicoView view;

    public EstadisticaMedicoControllerImpl(EstadisticaMedicoApiClient apiClient,
                                           EstadisticaMedicoView view) {
        this.apiClient = Objects.requireNonNull(apiClient, "apiClient");
        this.view = Objects.requireNonNull(view, "view");
    }

    @Override
    public void consultarEstadisticas(Solicitante solicitante, LocalDate desde, LocalDate hasta) {
        try {
            view.mostrarEstadisticas(apiClient.obtenerEstadisticas(solicitante, desde, hasta));
        } catch (ApiException excepcion) {
            view.mostrarMensaje(excepcion.getError().getMessage());
        }
    }
}
