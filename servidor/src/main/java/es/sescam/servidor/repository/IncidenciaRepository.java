package es.sescam.servidor.repository;

import java.util.List;

import es.sescam.servidor.model.Incidencia;

/**
 * Repositorio de incidencias documentadas durante la realización de pruebas (CU-10).
 * <p>
 * Permite recuperarlas por prueba (solicitud) y por paciente para verificar su
 * vinculación. No aplica reglas de negocio.
 * </p>
 */
public interface IncidenciaRepository {

    /**
     * Recupera todas las incidencias registradas.
     *
     * @return lista de incidencias
     */
    List<Incidencia> findAll();

    /**
     * Recupera las incidencias de una solicitud de prueba.
     *
     * @param solicitudId identificador de la solicitud de prueba
     * @return incidencias de la prueba; nunca nulo
     */
    List<Incidencia> findBySolicitudId(Long solicitudId);

    /**
     * Recupera las incidencias de un paciente.
     *
     * @param pacienteId identificador del paciente
     * @return incidencias del paciente; nunca nulo
     */
    List<Incidencia> findByPacienteId(Long pacienteId);

    /**
     * Guarda una incidencia. Si no tiene identificador, se le asigna uno nuevo.
     *
     * @param incidencia incidencia a guardar
     * @return incidencia guardada
     */
    Incidencia save(Incidencia incidencia);
}
