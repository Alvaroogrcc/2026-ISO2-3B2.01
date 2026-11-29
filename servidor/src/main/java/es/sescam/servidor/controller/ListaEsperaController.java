package es.sescam.servidor.controller;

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
 * Controlador de entrada de las listas de espera (CU-15).
 * <p>
 * No contiene lógica de negocio: recibe la petición con el usuario que la
 * solicita, delega en el servicio y devuelve el resultado. El control de acceso,
 * las validaciones y la auditoría se aplican en el servicio.
 * </p>
 */
public interface ListaEsperaController {

    /**
     * Añade una solicitud a la lista de espera.
     *
     * @param usuario usuario administrativo que realiza la operación
     * @param solicitudId identificador de la solicitud de prueba
     * @param citaId identificador de la cita pendiente
     * @param prioridad prioridad de la espera, o {@code null} para usar la de la solicitud
     * @return entrada registrada en estado {@code EN_ESPERA}
     * @throws AccesoDenegado si el usuario no tiene rol {@code ADMINISTRATIVO}
     * @throws ValidacionIncorrecta si los datos no son válidos
     * @throws EntidadNoEncontrada si la solicitud o la cita no existen
     */
    ListaEspera agregar(Usuario usuario, Long solicitudId, Long citaId, Prioridad prioridad);

    /**
     * Lista las entradas pendientes ordenadas por prioridad y antigüedad.
     *
     * @param usuario usuario administrativo que consulta la lista
     * @param tipoPruebaId identificador del tipo de prueba, o {@code null} para todas
     * @return entradas en estado {@code EN_ESPERA}
     * @throws AccesoDenegado si el usuario no tiene rol {@code ADMINISTRATIVO}
     */
    List<ListaEspera> listarPendientes(Usuario usuario, Long tipoPruebaId);

    /**
     * Cambia la prioridad de una entrada en espera.
     *
     * @param usuario usuario administrativo que reordena la lista
     * @param id identificador de la entrada
     * @param nuevaPrioridad nueva prioridad clínica
     * @return entrada actualizada
     * @throws AccesoDenegado si el usuario no tiene rol {@code ADMINISTRATIVO}
     * @throws ValidacionIncorrecta si los datos no son válidos
     * @throws EntidadNoEncontrada si la entrada no existe
     */
    ListaEspera reordenar(Usuario usuario, Long id, Prioridad nuevaPrioridad);

    /**
     * Retira una entrada de la lista de espera.
     *
     * @param usuario usuario administrativo que retira la entrada
     * @param id identificador de la entrada
     * @throws AccesoDenegado si el usuario no tiene rol {@code ADMINISTRATIVO}
     * @throws ValidacionIncorrecta si los datos no son válidos
     * @throws EntidadNoEncontrada si la entrada no existe
     */
    void retirar(Usuario usuario, Long id);

    /**
     * Busca el primer hueco libre de la agenda de un doctor.
     *
     * @param usuario usuario administrativo que consulta la agenda
     * @param doctorId identificador del doctor
     * @param fecha fecha en la que buscar el hueco
     * @return primer hueco libre, o {@link Optional#empty()} si no queda ninguno
     * @throws AccesoDenegado si el usuario no tiene rol {@code ADMINISTRATIVO}
     * @throws ValidacionIncorrecta si los datos no son válidos
     * @throws EntidadNoEncontrada si no hay horario de atención activo
     */
    Optional<LocalTime> buscarHueco(Usuario usuario, Long doctorId, LocalDate fecha);

    /**
     * Asigna la siguiente entrada en espera de una prueba a un hueco de agenda.
     *
     * @param usuario usuario administrativo que asigna la cita
     * @param tipoPruebaId identificador del tipo de prueba
     * @param doctorId identificador del doctor
     * @param fecha fecha en la que se busca el hueco
     * @return entrada asignada
     * @throws AccesoDenegado si el usuario no tiene rol {@code ADMINISTRATIVO}
     * @throws ValidacionIncorrecta si no hay hueco o la cita no puede confirmarse
     * @throws EntidadNoEncontrada si no hay entradas en espera o no hay horario
     */
    ListaEspera asignarSiguiente(Usuario usuario, Long tipoPruebaId, Long doctorId, LocalDate fecha);
}
