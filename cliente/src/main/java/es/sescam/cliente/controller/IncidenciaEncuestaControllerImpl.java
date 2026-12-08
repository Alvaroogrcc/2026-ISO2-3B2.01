package es.sescam.cliente.controller;

import java.util.Objects;

import es.sescam.cliente.model.EncuestaSatisfaccionDTO;
import es.sescam.cliente.model.IncidenciaPacienteDTO;
import es.sescam.cliente.service.api.IncidenciaEncuestaApiClient;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.IncidenciaEncuestaView;

/**
 * Implementación del controlador de presentación de incidencias y encuestas (CU-04).
 */
public class IncidenciaEncuestaControllerImpl implements IncidenciaEncuestaController {

    private final IncidenciaEncuestaApiClient apiClient;
    private final IncidenciaEncuestaView view;

    public IncidenciaEncuestaControllerImpl(IncidenciaEncuestaApiClient apiClient,
                                            IncidenciaEncuestaView view) {
        this.apiClient = Objects.requireNonNull(apiClient, "apiClient");
        this.view = Objects.requireNonNull(view, "view");
    }

    @Override
    public void registrarIncidencia(Solicitante solicitante, IncidenciaPacienteDTO incidencia) {
        try {
            IncidenciaPacienteDTO guardada = apiClient.registrarIncidencia(solicitante, incidencia);
            view.mostrarIncidencia(guardada);
            view.mostrarMensaje("Incidencia registrada. Número de seguimiento: " + guardada.getId());
        } catch (ApiException excepcion) {
            view.mostrarMensaje(excepcion.getError().getMessage());
        }
    }

    @Override
    public void consultarIncidencia(Solicitante solicitante, Long incidenciaId) {
        try {
            view.mostrarIncidencia(apiClient.obtenerIncidencia(solicitante, incidenciaId));
        } catch (ApiException excepcion) {
            view.mostrarMensaje(excepcion.getError().getMessage());
        }
    }

    @Override
    public void listarIncidencias(Solicitante solicitante) {
        try {
            view.mostrarIncidenciasPaciente(apiClient.listarIncidencias(solicitante));
        } catch (ApiException excepcion) {
            view.mostrarMensaje(excepcion.getError().getMessage());
        }
    }

    @Override
    public void cambiarEstadoIncidencia(Solicitante solicitante, Long incidenciaId, String nuevoEstado) {
        try {
            IncidenciaPacienteDTO actualizada = apiClient.cambiarEstadoIncidencia(solicitante,
                    incidenciaId, nuevoEstado);
            view.mostrarIncidencia(actualizada);
            view.mostrarMensaje("Estado de la incidencia actualizado");
        } catch (ApiException excepcion) {
            view.mostrarMensaje(excepcion.getError().getMessage());
        }
    }

    @Override
    public void responderEncuesta(Solicitante solicitante, EncuestaSatisfaccionDTO encuesta) {
        try {
            view.mostrarEncuesta(apiClient.responderEncuesta(solicitante, encuesta));
            view.mostrarMensaje("Encuesta registrada correctamente");
        } catch (ApiException excepcion) {
            view.mostrarMensaje(excepcion.getError().getMessage());
        }
    }
}
