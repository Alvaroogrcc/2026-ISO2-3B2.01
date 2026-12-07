package es.sescam.cliente.controller;

import java.time.LocalDate;
import java.util.Objects;

import es.sescam.cliente.model.EstadisticasGlobalesDTO;
import es.sescam.cliente.model.RolEstadistica;
import es.sescam.cliente.service.api.EstadisticaGlobalApiClient;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.EstadisticaGlobalView;

/**
 * Implementación del controlador de presentación de estadísticas globales
 * (CU-21).
 */
public class EstadisticaGlobalControllerImpl implements EstadisticaGlobalController {

    private final EstadisticaGlobalApiClient apiClient;
    private final EstadisticaGlobalView view;

    /**
     * Crea el controlador con el cliente de API y la vista.
     *
     * @param apiClient cliente de la API
     * @param view vista de estadísticas
     */
    public EstadisticaGlobalControllerImpl(EstadisticaGlobalApiClient apiClient,
                                           EstadisticaGlobalView view) {
        this.apiClient = Objects.requireNonNull(apiClient, "apiClient");
        this.view = Objects.requireNonNull(view, "view");
    }

    @Override
    public void consultarEstadisticas(Solicitante solicitante, LocalDate desde, LocalDate hasta,
                                      String modulo, RolEstadistica rol, Long tipoPruebaId) {
        try {
            view.mostrarEstadisticas(apiClient.obtenerEstadisticas(solicitante, desde, hasta,
                    modulo, rol, tipoPruebaId));
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getError().getMessage());
        }
    }

    @Override
    public void exportar(Solicitante solicitante, EstadisticasGlobalesDTO estadisticas) {
        try {
            view.mostrarCsv(apiClient.exportar(solicitante, estadisticas));
            view.mostrarConfirmacion("Estadísticas exportadas correctamente");
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getError().getMessage());
        }
    }

    @Override
    public void mostrarEstadisticas(EstadisticasGlobalesDTO estadisticas) {
        view.mostrarEstadisticas(estadisticas);
    }

    @Override
    public void mostrarCsv(String csv) {
        view.mostrarCsv(csv);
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
