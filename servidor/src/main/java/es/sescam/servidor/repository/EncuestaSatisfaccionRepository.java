package es.sescam.servidor.repository;

import java.util.List;
import java.util.Optional;

import es.sescam.servidor.model.EncuestaSatisfaccion;

/**
 * Repositorio de encuestas de satisfacción (CU-04).
 */
public interface EncuestaSatisfaccionRepository {

    /**
     * Busca una encuesta por su identificador.
     *
     * @param id identificador de la encuesta
     * @return encuesta encontrada
     */
    Optional<EncuestaSatisfaccion> findById(Long id);

    /**
     * Busca la encuesta asociada a una solicitud de prueba.
     *
     * @param solicitudId identificador de la solicitud de prueba
     * @return encuesta encontrada
     */
    Optional<EncuestaSatisfaccion> findBySolicitudId(Long solicitudId);

    /**
     * Devuelve todas las encuestas registradas.
     *
     * @return lista de encuestas
     */
    List<EncuestaSatisfaccion> findAll();

    /**
     * Devuelve las encuestas de un paciente.
     *
     * @param pacienteId identificador del paciente
     * @return encuestas del paciente
     */
    List<EncuestaSatisfaccion> findByPacienteId(Long pacienteId);

    /**
     * Guarda una encuesta.
     *
     * @param encuesta encuesta a guardar
     * @return encuesta guardada
     */
    EncuestaSatisfaccion save(EncuestaSatisfaccion encuesta);
}
