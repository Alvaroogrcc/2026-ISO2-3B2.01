package es.sescam.cliente.controller;

import java.time.LocalDate;
import java.util.Objects;

import es.sescam.cliente.model.InformeOperativoDTO;
import es.sescam.cliente.service.api.InformeOperativoApiClient;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.InformeOperativoView;

/**
 * Implementación del controlador de presentación de informes operativos (CU-16).
 */
public class InformeOperativoControllerImpl implements InformeOperativoController {

    private final InformeOperativoApiClient apiClient;
    private final InformeOperativoView view;

    /**
     * Crea el controlador con el cliente de API y la vista.
     *
     * @param apiClient cliente de la API
     * @param view vista de informes operativos
     */
    public InformeOperativoControllerImpl(InformeOperativoApiClient apiClient,
                                          InformeOperativoView view) {
        this.apiClient = Objects.requireNonNull(apiClient, "apiClient");
        this.view = Objects.requireNonNull(view, "view");
    }

    @Override
    public void generarOcupacion(Solicitante solicitante, LocalDate desde, LocalDate hasta) {
        try {
            view.mostrarInforme(apiClient.generarOcupacion(solicitante, desde, hasta));
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getError().getMessage());
        }
    }

    @Override
    public void generarTiemposEspera(Solicitante solicitante, LocalDate desde, LocalDate hasta) {
        try {
            view.mostrarInforme(apiClient.generarTiemposEspera(solicitante, desde, hasta));
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getError().getMessage());
        }
    }

    @Override
    public void generarCancelaciones(Solicitante solicitante, LocalDate desde, LocalDate hasta) {
        try {
            view.mostrarInforme(apiClient.generarCancelaciones(solicitante, desde, hasta));
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getError().getMessage());
        }
    }

    @Override
    public void exportar(Solicitante solicitante, InformeOperativoDTO informe) {
        try {
            view.mostrarCsv(apiClient.exportar(solicitante, informe));
            view.mostrarConfirmacion("Informe exportado correctamente");
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getError().getMessage());
        }
    }

    @Override
    public void mostrarInforme(InformeOperativoDTO informe) {
        view.mostrarInforme(informe);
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
