package es.sescam.cliente.controller;

import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.InformacionSeguimientoDTO;
import es.sescam.cliente.service.api.InformacionSeguimientoApiClient;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.InformacionSeguimientoView;

/**
 * Implementación del controlador de presentación de información de seguimiento
 * (CU-05).
 * <p>
 * Delega en el cliente de la API y muestra en la vista los resultados, las
 * confirmaciones y los errores. No aplica reglas de negocio.
 * </p>
 */
public class InformacionSeguimientoControllerImpl implements InformacionSeguimientoController {

    private final InformacionSeguimientoApiClient apiClient;
    private final InformacionSeguimientoView view;

    /**
     * Crea el controlador con el cliente de la API y la vista.
     *
     * @param apiClient cliente de la API de información de seguimiento
     * @param view vista de información de seguimiento
     */
    public InformacionSeguimientoControllerImpl(InformacionSeguimientoApiClient apiClient,
            InformacionSeguimientoView view) {
        this.apiClient = Objects.requireNonNull(apiClient, "apiClient");
        this.view = Objects.requireNonNull(view, "view");
    }

    @Override
    public void consultarMisSeguimientos(Solicitante solicitante) {
        try {
            List<InformacionSeguimientoDTO> seguimientos =
                    apiClient.listarMisSeguimientos(solicitante);
            view.mostrarInformacionSeguimientos(seguimientos);
            view.mostrarConfirmacion("Seguimientos consultados: " + seguimientos.size());
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getError().getMessage());
        }
    }

    @Override
    public void consultarRevisionesProgramadas(Solicitante solicitante) {
        try {
            List<InformacionSeguimientoDTO> revisiones =
                    apiClient.listarRevisionesProgramadas(solicitante);
            view.mostrarInformacionSeguimientos(revisiones);
            view.mostrarConfirmacion("Revisiones programadas: " + revisiones.size());
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getError().getMessage());
        }
    }

    @Override
    public void consultarDetalle(Solicitante solicitante, Long seguimientoId) {
        try {
            InformacionSeguimientoDTO seguimiento =
                    apiClient.obtenerDetalle(solicitante, seguimientoId);
            view.mostrarInformacionSeguimiento(seguimiento);
            view.mostrarConfirmacion("Detalle del seguimiento consultado");
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getError().getMessage());
        }
    }

    @Override
    public void consultarPorPaciente(Solicitante solicitante, Long pacienteId) {
        try {
            List<InformacionSeguimientoDTO> seguimientos =
                    apiClient.listarPorPaciente(solicitante, pacienteId);
            view.mostrarInformacionSeguimientos(seguimientos);
            view.mostrarConfirmacion("Seguimientos del paciente consultados: "
                    + seguimientos.size());
        } catch (ApiException excepcion) {
            view.mostrarError(excepcion.getError().getMessage());
        }
    }
}
