package es.sescam.cliente.controller;

import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.EntradaHistorialPruebaDTO;
import es.sescam.cliente.service.api.HistorialPruebasApiClient;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.HistorialPruebasView;

/**
 * Implementación del controlador de presentación del historial de pruebas
 * (CU-03). Captura los errores de la API y los comunica a la vista.
 */
public class HistorialPruebasControllerImpl implements HistorialPruebasController {

    private final HistorialPruebasApiClient apiClient;
    private final HistorialPruebasView view;

    /**
     * Crea el controlador con el cliente de API y la vista.
     *
     * @param apiClient cliente de la API del historial
     * @param view vista del historial
     */
    public HistorialPruebasControllerImpl(HistorialPruebasApiClient apiClient,
                                          HistorialPruebasView view) {
        this.apiClient = Objects.requireNonNull(apiClient, "apiClient");
        this.view = Objects.requireNonNull(view, "view");
    }

    @Override
    public void consultarMisPruebas(Solicitante solicitante) {
        try {
            view.mostrarHistorial(apiClient.listarMisPruebas(solicitante));
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getError().getMessage());
        }
    }

    @Override
    public void consultarDetalle(Solicitante solicitante, Long solicitudId) {
        try {
            EntradaHistorialPruebaDTO entrada = apiClient.obtenerDetalle(solicitante, solicitudId);
            if (entrada == null) {
                throw new ApiException(new ApiError("HISTORIAL_NOT_FOUND",
                        "No se ha encontrado la prueba en el historial", 404));
            }
            view.mostrarDetalle(entrada);
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getError().getMessage());
        }
    }

    @Override
    public void mostrarHistorial(List<EntradaHistorialPruebaDTO> historial) {
        view.mostrarHistorial(historial);
    }

    @Override
    public void mostrarDetalle(EntradaHistorialPruebaDTO entrada) {
        view.mostrarDetalle(entrada);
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
