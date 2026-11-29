package es.sescam.servidor.repository;

import java.util.List;
import java.util.Optional;

import es.sescam.servidor.model.EstadoNotificacion;
import es.sescam.servidor.model.Notificacion;

/**
 * Repositorio de notificaciones enviadas a los pacientes (CU-02).
 * <p>
 * Solo almacena y recupera notificaciones; el envío, los reintentos y la
 * auditoría se aplican en el servicio.
 * </p>
 */
public interface NotificacionRepository {

    /**
     * Recupera todas las notificaciones registradas.
     *
     * @return lista de notificaciones
     */
    List<Notificacion> findAll();

    /**
     * Busca una notificación por su identificador.
     *
     * @param id identificador de la notificación
     * @return notificación encontrada o {@link Optional#empty()} si no existe
     */
    Optional<Notificacion> findById(Long id);

    /**
     * Guarda una notificación. Si no tiene identificador, se le asigna uno nuevo.
     *
     * @param notificacion notificación a guardar
     * @return notificación guardada
     */
    Notificacion save(Notificacion notificacion);

    /**
     * Recupera las notificaciones de un paciente.
     *
     * @param pacienteId identificador del paciente
     * @return notificaciones del paciente
     */
    List<Notificacion> findByPacienteId(Long pacienteId);

    /**
     * Recupera las notificaciones que se encuentran en un estado concreto.
     *
     * @param estado estado por el que filtrar
     * @return notificaciones en el estado indicado
     */
    List<Notificacion> findByEstado(EstadoNotificacion estado);
}
