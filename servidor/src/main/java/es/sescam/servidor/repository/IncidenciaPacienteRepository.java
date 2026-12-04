package es.sescam.servidor.repository;

import java.util.List;
import java.util.Optional;

import es.sescam.servidor.model.IncidenciaPaciente;

/**
 * Repositorio de incidencias registradas por pacientes (CU-04).
 */
public interface IncidenciaPacienteRepository {

    /**
     * Busca una incidencia por su identificador.
     *
     * @param id identificador de la incidencia
     * @return incidencia encontrada
     */
    Optional<IncidenciaPaciente> findById(Long id);

    /**
     * Devuelve todas las incidencias registradas.
     *
     * @return lista de incidencias
     */
    List<IncidenciaPaciente> findAll();

    /**
     * Devuelve las incidencias de un paciente.
     *
     * @param pacienteId identificador del paciente
     * @return incidencias del paciente
     */
    List<IncidenciaPaciente> findByPacienteId(Long pacienteId);

    /**
     * Guarda una incidencia.
     *
     * @param incidencia incidencia a guardar
     * @return incidencia guardada
     */
    IncidenciaPaciente save(IncidenciaPaciente incidencia);
}
