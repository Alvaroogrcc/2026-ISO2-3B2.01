package es.sescam.servidor.controller;

import java.util.List;

import es.sescam.servidor.model.EncuestaSatisfaccion;
import es.sescam.servidor.model.EstadoIncidencia;
import es.sescam.servidor.model.IncidenciaPaciente;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Puerta de entrada del servidor para incidencias y encuestas de satisfacción (CU-04).
 */
public interface IncidenciaEncuestaController {

    /**
     * Registra una incidencia de un paciente.
     *
     * @param usuario paciente autenticado
     * @param incidencia datos de la incidencia
     * @return incidencia registrada
     */
    IncidenciaPaciente registrarIncidencia(Usuario usuario, IncidenciaPaciente incidencia);

    /**
     * Obtiene una incidencia por su identificador.
     *
     * @param usuario usuario autenticado
     * @param incidenciaId identificador de la incidencia
     * @return incidencia encontrada
     */
    IncidenciaPaciente obtenerIncidencia(Usuario usuario, Long incidenciaId);

    /**
     * Lista incidencias para administración.
     *
     * @param usuario usuario administrativo
     * @return incidencias registradas
     */
    List<IncidenciaPaciente> listarIncidencias(Usuario usuario);

    /**
     * Cambia el estado de una incidencia.
     *
     * @param usuario usuario administrativo
     * @param incidenciaId identificador de la incidencia
     * @param nuevoEstado nuevo estado
     * @return incidencia actualizada
     */
    IncidenciaPaciente cambiarEstadoIncidencia(Usuario usuario, Long incidenciaId,
                                               EstadoIncidencia nuevoEstado);

    /**
     * Registra la respuesta de una encuesta de satisfacción.
     *
     * @param usuario paciente autenticado
     * @param encuesta datos de la encuesta
     * @return encuesta registrada
     */
    EncuestaSatisfaccion responderEncuesta(Usuario usuario, EncuestaSatisfaccion encuesta);
}
