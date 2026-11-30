package es.sescam.cliente.controller;

import java.time.LocalDate;

import es.sescam.cliente.service.auth.Solicitante;

/**
 * Controlador de presentación de notificaciones y recordatorios (CU-02).
 * <p>
 * Traduce las acciones de la vista en llamadas al cliente de la API y comunica
 * los resultados a la vista. No contiene reglas de negocio ni accede al modelo
 * del servidor.
 * </p>
 */
public interface NotificacionController {

    /**
     * Procesa los recordatorios de citas y muestra el resultado.
     *
     * @param solicitante usuario que realiza la petición
     * @param hoy fecha de referencia
     */
    void procesarRecordatorios(Solicitante solicitante, LocalDate hoy);

    /**
     * Envía la preparación previa de una prueba y muestra el resultado.
     *
     * @param solicitante usuario que realiza la petición
     * @param solicitudId identificador de la solicitud
     */
    void enviarPreparacion(Solicitante solicitante, Long solicitudId);

    /**
     * Notifica que un informe está disponible y muestra el resultado.
     *
     * @param solicitante usuario que realiza la petición
     * @param informeId identificador del informe
     */
    void notificarInforme(Solicitante solicitante, Long informeId);

    /**
     * Lista el histórico de notificaciones de un paciente y lo muestra.
     *
     * @param solicitante usuario que realiza la petición
     * @param pacienteId identificador del paciente
     */
    void listarPorPaciente(Solicitante solicitante, Long pacienteId);

    /**
     * Reintenta el envío de una notificación fallida y muestra el resultado.
     *
     * @param solicitante usuario que realiza la petición
     * @param id identificador de la notificación
     */
    void reintentar(Solicitante solicitante, Long id);

    /**
     * Reintenta las notificaciones fallidas pendientes y muestra el resultado.
     *
     * @param solicitante usuario que realiza la petición
     */
    void reintentarPendientes(Solicitante solicitante);
}
