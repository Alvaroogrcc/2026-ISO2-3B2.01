package es.sescam.cliente.service.api;

import java.time.LocalDate;
import java.util.List;

import es.sescam.cliente.model.NotificacionDTO;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

/**
 * Contrato API de notificaciones y recordatorios (CU-02).
 * <p>
 * El solicitante se identifica por DNI. Los recordatorios y los reintentos están
 * reservados al rol {@code ADMINISTRADOR}; la preparación y el aviso de informe
 * al rol {@code DOCTOR}; el histórico está disponible para {@code PACIENTE} y
 * {@code ADMINISTRADOR}. La autorización definitiva se aplica de nuevo en el
 * servidor.
 * </p>
 */
public interface NotificacionApiClient {

    /**
     * Devuelve la URL base de la API.
     *
     * @return URL base configurada
     */
    String getBaseUrl();

    /**
     * Procesa los recordatorios de citas para una fecha de referencia.
     *
     * @param solicitante usuario administrativo que realiza la petición
     * @param hoy fecha de referencia del proceso
     * @return notificaciones procesadas
     * @throws ApiException si el solicitante no está autorizado o falta la fecha
     */
    List<NotificacionDTO> procesarRecordatorios(Solicitante solicitante, LocalDate hoy);

    /**
     * Envía las instrucciones de preparación previa de una prueba.
     *
     * @param solicitante usuario médico que realiza la petición
     * @param solicitudId identificador de la solicitud de prueba
     * @return notificación generada
     * @throws ApiException si el solicitante no está autorizado o falta el identificador
     */
    NotificacionDTO enviarPreparacion(Solicitante solicitante, Long solicitudId);

    /**
     * Notifica que un nuevo informe clínico está disponible.
     *
     * @param solicitante usuario médico que realiza la petición
     * @param informeId identificador del informe
     * @return notificación generada
     * @throws ApiException si el solicitante no está autorizado o falta el identificador
     */
    NotificacionDTO notificarInforme(Solicitante solicitante, Long informeId);

    /**
     * Lista el histórico de notificaciones de un paciente.
     *
     * @param solicitante paciente o administrador que realiza la petición
     * @param pacienteId identificador del paciente
     * @return notificaciones del paciente
     * @throws ApiException si el solicitante no está autorizado o falta el identificador
     */
    List<NotificacionDTO> listarPorPaciente(Solicitante solicitante, Long pacienteId);

    /**
     * Reintenta la entrega de una notificación fallida.
     *
     * @param solicitante usuario administrativo que realiza la petición
     * @param id identificador de la notificación
     * @return notificación actualizada
     * @throws ApiException si el solicitante no está autorizado, falta el
     *         identificador, la notificación no está fallida o no existe
     */
    NotificacionDTO reintentar(Solicitante solicitante, Long id);

    /**
     * Reintenta todas las notificaciones fallidas pendientes.
     *
     * @param solicitante usuario administrativo que realiza la petición
     * @return número de notificaciones reenviadas correctamente
     * @throws ApiException si el solicitante no está autorizado
     */
    int reintentarPendientes(Solicitante solicitante);
}
