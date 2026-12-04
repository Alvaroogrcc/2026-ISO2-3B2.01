package es.sescam.cliente.controller;

import es.sescam.cliente.model.EncuestaSatisfaccionDTO;
import es.sescam.cliente.model.IncidenciaPacienteDTO;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Contrato del controlador de presentación de incidencias y encuestas (CU-04).
 */
public interface IncidenciaEncuestaController {

    /**
     * Registra una incidencia y muestra la confirmación.
     *
     * @param solicitante paciente autenticado
     * @param incidencia datos de la incidencia
     */
    void registrarIncidencia(Solicitante solicitante, IncidenciaPacienteDTO incidencia);

    /**
     * Consulta una incidencia por su número de seguimiento.
     *
     * @param solicitante usuario autenticado
     * @param incidenciaId identificador de la incidencia
     */
    void consultarIncidencia(Solicitante solicitante, Long incidenciaId);

    /**
     * Lista incidencias para administración.
     *
     * @param solicitante usuario administrativo
     */
    void listarIncidencias(Solicitante solicitante);

    /**
     * Cambia el estado de una incidencia.
     *
     * @param solicitante usuario administrativo
     * @param incidenciaId identificador de la incidencia
     * @param nuevoEstado nuevo estado
     */
    void cambiarEstadoIncidencia(Solicitante solicitante, Long incidenciaId, String nuevoEstado);

    /**
     * Registra la respuesta de una encuesta de satisfacción.
     *
     * @param solicitante paciente autenticado
     * @param encuesta datos de la encuesta
     */
    void responderEncuesta(Solicitante solicitante, EncuestaSatisfaccionDTO encuesta);
}
