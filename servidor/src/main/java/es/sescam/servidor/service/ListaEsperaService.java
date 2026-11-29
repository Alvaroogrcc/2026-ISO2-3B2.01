package es.sescam.servidor.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Contrato de negocio de las listas de espera por prueba y prioridad (CU-15).
 * <p>
 * Todas las operaciones requieren un usuario con rol {@code ADMINISTRATIVO}
 * (RNF-SEG-01) y registran su acceso en la auditoría con usuario, fecha y acción
 * (RNF-SEG-02). Las consultas y la reordenación se resuelven en memoria para
 * mantener un tiempo de respuesta bajo (RNF-EF-01).
 * </p>
 * <p>
 * Las prioridades admitidas son {@link Prioridad#URGENTE},
 * {@link Prioridad#PREFERENTE} y {@link Prioridad#ORDINARIA}. Una entrada sale
 * de la lista cuando se le asigna una cita o cuando se retira expresamente.
 * </p>
 */
public interface ListaEsperaService {

    /**
     * Añade una solicitud a la lista de espera asociándole una cita pendiente.
     * <p>
     * Precondiciones: el usuario debe tener rol {@code ADMINISTRATIVO}; la
     * solicitud y la cita deben existir; la cita debe estar en estado
     * {@code PENDIENTE} y pertenecer al mismo paciente que la solicitud; la
     * prioridad, si se informa, debe ser {@code URGENTE}, {@code PREFERENTE} u
     * {@code ORDINARIA}. Si la prioridad es nula se utiliza la de la solicitud.
     * No se admite una segunda entrada activa para la misma solicitud.
     * </p>
     *
     * @param usuario usuario administrativo que realiza la operación
     * @param solicitudId identificador de la solicitud de prueba
     * @param citaId identificador de la cita pendiente que se asignará
     * @param prioridad prioridad clínica de la espera, o {@code null} para usar la
     *        prioridad de la solicitud
     * @return entrada registrada en estado {@code EN_ESPERA}
     * @throws AccesoDenegado si el usuario no tiene rol {@code ADMINISTRATIVO}
     * @throws ValidacionIncorrecta si faltan identificadores, la cita no está
     *         pendiente, no corresponde al paciente o la prioridad no es válida
     * @throws EntidadNoEncontrada si la solicitud, la cita o su tipo de prueba no
     *         existen
     */
    ListaEspera agregar(Usuario usuario, Long solicitudId, Long citaId, Prioridad prioridad);

    /**
     * Lista las entradas en espera ordenadas por prioridad clínica y antigüedad.
     * <p>
     * Precondiciones: el usuario debe tener rol {@code ADMINISTRATIVO}. El orden
     * es {@code URGENTE}, {@code PREFERENTE} y {@code ORDINARIA}; dentro de la
     * misma prioridad se atiende primero la entrada más antigua. La consulta se
     * resuelve en memoria.
     * </p>
     *
     * @param usuario usuario administrativo que consulta la lista
     * @param tipoPruebaId identificador del tipo de prueba por el que filtrar, o
     *        {@code null} para obtener todas las pruebas
     * @return entradas en estado {@code EN_ESPERA} ordenadas para su atención
     * @throws AccesoDenegado si el usuario no tiene rol {@code ADMINISTRATIVO}
     */
    List<ListaEspera> listarPendientes(Usuario usuario, Long tipoPruebaId);

    /**
     * Cambia la prioridad clínica de una entrada en espera.
     * <p>
     * Precondiciones: el usuario debe tener rol {@code ADMINISTRATIVO}; la
     * entrada debe existir y estar en estado {@code EN_ESPERA}; la nueva
     * prioridad debe ser {@code URGENTE}, {@code PREFERENTE} u {@code ORDINARIA}.
     * </p>
     *
     * @param usuario usuario administrativo que reordena la lista
     * @param id identificador de la entrada
     * @param nuevaPrioridad nueva prioridad clínica
     * @return entrada actualizada
     * @throws AccesoDenegado si el usuario no tiene rol {@code ADMINISTRATIVO}
     * @throws ValidacionIncorrecta si el identificador es nulo, la prioridad no es
     *         válida o la entrada no está en espera
     * @throws EntidadNoEncontrada si la entrada no existe
     */
    ListaEspera reordenar(Usuario usuario, Long id, Prioridad nuevaPrioridad);

    /**
     * Retira una entrada de la lista de espera sin asignarle cita.
     * <p>
     * Precondiciones: el usuario debe tener rol {@code ADMINISTRATIVO}; la
     * entrada debe existir y estar en estado {@code EN_ESPERA}.
     * </p>
     *
     * @param usuario usuario administrativo que retira la entrada
     * @param id identificador de la entrada
     * @throws AccesoDenegado si el usuario no tiene rol {@code ADMINISTRATIVO}
     * @throws ValidacionIncorrecta si el identificador es nulo o la entrada no está
     *         en espera
     * @throws EntidadNoEncontrada si la entrada no existe
     */
    void retirar(Usuario usuario, Long id);

    /**
     * Busca el primer hueco libre de la agenda de un doctor en una fecha.
     * <p>
     * Precondiciones: el usuario debe tener rol {@code ADMINISTRATIVO}. Se usa el
     * horario de atención activo del día de la semana y la duración de slot
     * configurada; se consideran ocupadas las citas no canceladas del doctor. La
     * consulta se resuelve en memoria.
     * </p>
     *
     * @param usuario usuario administrativo que consulta la agenda
     * @param doctorId identificador del doctor
     * @param fecha fecha en la que buscar el hueco
     * @return primer hueco libre, o {@link Optional#empty()} si no queda ninguno
     * @throws AccesoDenegado si el usuario no tiene rol {@code ADMINISTRATIVO}
     * @throws ValidacionIncorrecta si faltan el doctor o la fecha, o el horario no
     *         tiene una configuración válida
     * @throws EntidadNoEncontrada si no hay horario de atención activo para ese día
     */
    Optional<LocalTime> buscarHueco(Usuario usuario, Long doctorId, LocalDate fecha);

    /**
     * Asigna la primera entrada en espera de una prueba a un hueco de la agenda.
     * <p>
     * Precondiciones: el usuario debe tener rol {@code ADMINISTRATIVO}; debe
     * existir al menos una entrada {@code EN_ESPERA} del tipo indicado y un hueco
     * libre en la agenda del doctor. La entrada se elige por prioridad clínica y
     * antigüedad. La cita asociada se confirma mediante
     * {@link CitaService#asignarCita(Long, LocalDate, LocalTime, Usuario)} y la
     * entrada pasa a {@code ASIGNADA}, por lo que deja de aparecer en la lista.
     * </p>
     *
     * @param usuario usuario administrativo que asigna la cita
     * @param tipoPruebaId identificador del tipo de prueba
     * @param doctorId identificador del doctor que realizará la prueba
     * @param fecha fecha en la que se busca el hueco
     * @return entrada asignada con la fecha de asignación informada
     * @throws AccesoDenegado si el usuario no tiene rol {@code ADMINISTRATIVO}
     * @throws ValidacionIncorrecta si faltan parámetros, no hay hueco disponible o
     *         la cita asociada no puede confirmarse
     * @throws EntidadNoEncontrada si no hay entradas en espera para la prueba o no
     *         existe el horario de atención del día
     */
    ListaEspera asignarSiguiente(Usuario usuario, Long tipoPruebaId, Long doctorId, LocalDate fecha);
}
