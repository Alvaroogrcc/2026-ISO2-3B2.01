package es.sescam.cliente.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.NotificacionDTO;
import es.sescam.cliente.service.api.NotificacionApiClient;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.NotificacionView;

/**
 * Implementación del controlador de presentación de notificaciones (CU-02).
 * <p>
 * Captura los errores de la API y los comunica a la vista mediante
 * {@link NotificacionView#mostrarError(String)}. Las operaciones correctas se
 * confirman con {@link NotificacionView#mostrarConfirmacion(String)}.
 * </p>
 */
public class NotificacionControllerImpl implements NotificacionController {

    private final NotificacionApiClient notificacionApiClient;
    private final NotificacionView view;

    /**
     * Crea el controlador con el cliente de la API y la vista.
     *
     * @param notificacionApiClient cliente de la API de notificaciones
     * @param view vista de notificaciones
     */
    public NotificacionControllerImpl(NotificacionApiClient notificacionApiClient,
                                      NotificacionView view) {
        this.notificacionApiClient = Objects.requireNonNull(notificacionApiClient,
                "notificacionApiClient");
        this.view = Objects.requireNonNull(view, "view");
    }

    @Override
    public void procesarRecordatorios(Solicitante solicitante, LocalDate hoy) {
        try {
            List<NotificacionDTO> procesadas =
                    notificacionApiClient.procesarRecordatorios(solicitante, hoy);
            view.mostrarNotificaciones(procesadas);
            view.mostrarConfirmacion("Recordatorios procesados: " + procesadas.size());
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void enviarPreparacion(Solicitante solicitante, Long solicitudId) {
        try {
            NotificacionDTO notificacion =
                    notificacionApiClient.enviarPreparacion(solicitante, solicitudId);
            view.mostrarNotificacion(notificacion);
            view.mostrarConfirmacion("Preparación previa enviada correctamente");
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void notificarInforme(Solicitante solicitante, Long informeId) {
        try {
            NotificacionDTO notificacion =
                    notificacionApiClient.notificarInforme(solicitante, informeId);
            view.mostrarNotificacion(notificacion);
            view.mostrarConfirmacion("Aviso de informe disponible enviado correctamente");
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void listarPorPaciente(Solicitante solicitante, Long pacienteId) {
        try {
            List<NotificacionDTO> notificaciones =
                    notificacionApiClient.listarPorPaciente(solicitante, pacienteId);
            view.mostrarNotificaciones(notificaciones);
            view.mostrarMensaje("Notificaciones del paciente: " + notificaciones.size());
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void reintentar(Solicitante solicitante, Long id) {
        try {
            NotificacionDTO notificacion = notificacionApiClient.reintentar(solicitante, id);
            view.mostrarNotificacion(notificacion);
            view.mostrarConfirmacion("Notificación reenviada correctamente");
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void reintentarPendientes(Solicitante solicitante) {
        try {
            int reenviadas = notificacionApiClient.reintentarPendientes(solicitante);
            view.mostrarMensaje("Notificaciones reenviadas: " + reenviadas);
            view.mostrarConfirmacion("Reintento de notificaciones completado");
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }
}
