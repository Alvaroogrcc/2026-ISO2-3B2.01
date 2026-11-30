package es.sescam.servidor.service;

import java.time.LocalDate;
import java.util.List;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Contrato de negocio de las notificaciones y recordatorios a pacientes (CU-02).
 * <p>
 * Cubre el recordatorio automático de citas según la política configurada, las
 * instrucciones de preparación previa de una prueba, el aviso de disponibilidad
 * de un informe y la consulta del histórico de notificaciones del paciente.
 * También gestiona el registro de fallos de entrega y su reintento.
 * </p>
 * <p>
 * Todas las operaciones reciben el {@link Usuario} que las solicita para aplicar
 * el control de acceso por rol (RNF-SEG-01) y dejan constancia en la auditoría
 * (RNF-SEG-02). Los mensajes no contienen datos clínicos ni secretos
 * (RNF-SEG-04).
 * </p>
 * <p>
 * Roles autorizados:
 * </p>
 * <ul>
 *   <li>Recordatorios y reintentos: {@code ADMINISTRATIVO}.</li>
 *   <li>Recordatorios: también {@code ADMINISTRADOR_SISTEMA}.</li>
 *   <li>Preparación previa y aviso de informe: {@code MEDICO} o
 *       {@code ADMINISTRATIVO}.</li>
 *   <li>Histórico: el propio {@code PACIENTE} o {@code ADMINISTRADOR_SISTEMA}.</li>
 * </ul>
 */
public interface NotificacionService {

    /**
     * Procesa los recordatorios de las citas que se celebran en la fecha objetivo
     * de la política activa.
     * <p>
     * La fecha objetivo se calcula sumando a {@code hoy} los días de antelación de
     * la política. Se crea una notificación por cada cita no cancelada y se intenta
     * su entrega. No se duplican notificaciones para el mismo paciente, tipo y
     * referencia.
     * </p>
     *
     * @param usuario usuario administrativo que ejecuta el proceso
     * @param hoy fecha de referencia del proceso
     * @return notificaciones creadas y procesadas
     * @throws AccesoDenegado si el usuario no tiene un rol autorizado
     * @throws ValidacionIncorrecta si la fecha es nula
     * @throws EntidadNoEncontrada si no hay ninguna política activa
     */
    List<Notificacion> procesarRecordatorios(Usuario usuario, LocalDate hoy);

    /**
     * Envía al paciente las instrucciones de preparación previa de una prueba.
     *
     * @param usuario usuario médico o administrativo que envía la notificación
     * @param solicitudId identificador de la solicitud de prueba
     * @return notificación generada
     * @throws AccesoDenegado si el usuario no tiene un rol autorizado
     * @throws ValidacionIncorrecta si el identificador es nulo o la prueba no tiene
     *         preparación previa
     * @throws EntidadNoEncontrada si la solicitud o su paciente no existen
     */
    Notificacion enviarPreparacion(Usuario usuario, Long solicitudId);

    /**
     * Notifica al paciente que un nuevo informe clínico está disponible.
     *
     * @param usuario usuario médico o administrativo que envía la notificación
     * @param informeId identificador del informe
     * @return notificación generada
     * @throws AccesoDenegado si el usuario no tiene un rol autorizado
     * @throws ValidacionIncorrecta si el identificador es nulo
     * @throws EntidadNoEncontrada si el informe o su paciente no existen
     */
    Notificacion notificarInformeDisponible(Usuario usuario, Long informeId);

    /**
     * Lista el histórico de notificaciones de un paciente.
     * <p>
     * Un usuario {@code PACIENTE} solo puede consultar su propio histórico,
     * resolviendo su paciente por el DNI del usuario. Un
     * {@code ADMINISTRADOR_SISTEMA} puede consultar el de cualquier paciente.
     * </p>
     *
     * @param usuario usuario que consulta el histórico
     * @param pacienteId identificador del paciente
     * @return notificaciones del paciente
     * @throws AccesoDenegado si el usuario no puede consultar ese histórico
     * @throws ValidacionIncorrecta si el identificador del paciente es nulo
     */
    List<Notificacion> listarPorPaciente(Usuario usuario, Long pacienteId);

    /**
     * Reintenta la entrega de una notificación fallida.
     *
     * @param usuario usuario administrativo que ejecuta el reintento
     * @param id identificador de la notificación
     * @return notificación actualizada tras el reintento
     * @throws AccesoDenegado si el usuario no tiene rol administrativo
     * @throws ValidacionIncorrecta si el identificador es nulo, la notificación no
     *         está fallida o ha agotado los intentos
     * @throws EntidadNoEncontrada si la notificación no existe o no hay política
     *         activa
     */
    Notificacion reintentar(Usuario usuario, Long id);

    /**
     * Reintenta todas las notificaciones fallidas que no han agotado los intentos.
     *
     * @param usuario usuario administrativo que ejecuta los reintentos
     * @return número de notificaciones reenviadas correctamente
     * @throws AccesoDenegado si el usuario no tiene rol administrativo
     * @throws EntidadNoEncontrada si no hay política activa
     */
    int reintentarPendientes(Usuario usuario);
}
