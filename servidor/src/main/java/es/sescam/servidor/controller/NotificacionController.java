package es.sescam.servidor.controller;

import java.time.LocalDate;
import java.util.List;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Controlador de entrada de notificaciones y recordatorios (CU-02).
 * <p>
 * No contiene lógica de negocio: recibe la petición, delega en el servicio y
 * devuelve el resultado. El usuario que solicita la operación viaja en cada
 * llamada para que el servicio aplique el control de acceso y la auditoría.
 * </p>
 */
public interface NotificacionController {

    /**
     * Procesa los recordatorios de citas.
     *
     * @param usuario usuario que ejecuta el proceso
     * @param hoy fecha de referencia
     * @return notificaciones procesadas
     * @throws AccesoDenegado si el usuario no tiene un rol autorizado
     * @throws ValidacionIncorrecta si la fecha es nula
     * @throws EntidadNoEncontrada si no hay política activa
     */
    List<Notificacion> procesarRecordatorios(Usuario usuario, LocalDate hoy);

    /**
     * Envía la preparación previa de una prueba.
     *
     * @param usuario usuario que envía la notificación
     * @param solicitudId identificador de la solicitud
     * @return notificación generada
     * @throws AccesoDenegado si el usuario no tiene un rol autorizado
     * @throws ValidacionIncorrecta si faltan datos o la prueba no tiene preparación
     * @throws EntidadNoEncontrada si la solicitud no existe
     */
    Notificacion enviarPreparacion(Usuario usuario, Long solicitudId);

    /**
     * Notifica que un informe clínico está disponible.
     *
     * @param usuario usuario que envía la notificación
     * @param informeId identificador del informe
     * @return notificación generada
     * @throws AccesoDenegado si el usuario no tiene un rol autorizado
     * @throws ValidacionIncorrecta si el identificador es nulo
     * @throws EntidadNoEncontrada si el informe no existe
     */
    Notificacion notificarInformeDisponible(Usuario usuario, Long informeId);

    /**
     * Lista el histórico de notificaciones de un paciente.
     *
     * @param usuario usuario que consulta
     * @param pacienteId identificador del paciente
     * @return notificaciones del paciente
     * @throws AccesoDenegado si el usuario no puede consultar ese histórico
     * @throws ValidacionIncorrecta si el identificador es nulo
     */
    List<Notificacion> listarPorPaciente(Usuario usuario, Long pacienteId);

    /**
     * Reintenta el envío de una notificación fallida.
     *
     * @param usuario usuario que ejecuta el reintento
     * @param id identificador de la notificación
     * @return notificación actualizada
     * @throws AccesoDenegado si el usuario no tiene rol administrativo
     * @throws ValidacionIncorrecta si la notificación no se puede reintentar
     * @throws EntidadNoEncontrada si la notificación no existe
     */
    Notificacion reintentar(Usuario usuario, Long id);

    /**
     * Reintenta todas las notificaciones fallidas pendientes.
     *
     * @param usuario usuario que ejecuta los reintentos
     * @return número de notificaciones reenviadas correctamente
     * @throws AccesoDenegado si el usuario no tiene rol administrativo
     * @throws EntidadNoEncontrada si no hay política activa
     */
    int reintentarPendientes(Usuario usuario);
}
