package es.sescam.servidor.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.NotificacionService;

/**
 * Implementación del controlador de notificaciones y recordatorios (CU-02).
 * <p>
 * Todas las operaciones se limitan a delegar en {@link NotificacionService}; las
 * reglas de negocio, el control de acceso y la auditoría viven en el servicio.
 * </p>
 */
public class NotificacionControllerImpl implements NotificacionController {

    private final NotificacionService notificacionService;

    /**
     * Crea el controlador con el servicio de notificaciones.
     *
     * @param notificacionService servicio de notificaciones
     */
    public NotificacionControllerImpl(NotificacionService notificacionService) {
        this.notificacionService = Objects.requireNonNull(notificacionService,
                "notificacionService");
    }

    @Override
    public List<Notificacion> procesarRecordatorios(Usuario usuario, LocalDate hoy) {
        return notificacionService.procesarRecordatorios(usuario, hoy);
    }

    @Override
    public Notificacion enviarPreparacion(Usuario usuario, Long solicitudId) {
        return notificacionService.enviarPreparacion(usuario, solicitudId);
    }

    @Override
    public Notificacion notificarInformeDisponible(Usuario usuario, Long informeId) {
        return notificacionService.notificarInformeDisponible(usuario, informeId);
    }

    @Override
    public List<Notificacion> listarPorPaciente(Usuario usuario, Long pacienteId) {
        return notificacionService.listarPorPaciente(usuario, pacienteId);
    }

    @Override
    public Notificacion reintentar(Usuario usuario, Long id) {
        return notificacionService.reintentar(usuario, id);
    }

    @Override
    public int reintentarPendientes(Usuario usuario) {
        return notificacionService.reintentarPendientes(usuario);
    }
}
