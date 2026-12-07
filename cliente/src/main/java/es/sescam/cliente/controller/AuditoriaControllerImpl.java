package es.sescam.cliente.controller;

import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.AuditoriaDTO;
import es.sescam.cliente.model.FiltroAuditoriaDTO;
import es.sescam.cliente.service.api.AuditoriaApiClient;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.AuditoriaView;

/**
 * Implementación del controlador de presentación de la auditoría (CU-19).
 */
public class AuditoriaControllerImpl implements AuditoriaController {

    private final AuditoriaApiClient auditoriaApiClient;
    private final AuditoriaView view;

    /**
     * Crea el controlador con el cliente de la API y la vista.
     *
     * @param auditoriaApiClient cliente de la API de auditoría
     * @param view vista de auditoría
     */
    public AuditoriaControllerImpl(AuditoriaApiClient auditoriaApiClient, AuditoriaView view) {
        this.auditoriaApiClient = Objects.requireNonNull(auditoriaApiClient,
                "auditoriaApiClient");
        this.view = Objects.requireNonNull(view, "view");
    }

    @Override
    public void consultarPistas(Solicitante solicitante, FiltroAuditoriaDTO filtro) {
        try {
            List<AuditoriaDTO> pistas = auditoriaApiClient.consultarPistas(solicitante, filtro);
            view.mostrarPistas(pistas);
            view.mostrarMensaje("Pistas de auditoría consultadas");
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }
}
