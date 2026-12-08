package es.sescam.cliente.service.api;

import java.util.List;

import es.sescam.cliente.model.EncuestaSatisfaccionDTO;
import es.sescam.cliente.model.IncidenciaPacienteDTO;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

/**
 * Contrato API de incidencias y encuestas de satisfacción (CU-04).
 */
public interface IncidenciaEncuestaApiClient {

    /**
     * Devuelve la URL base de la API.
     *
     * @return URL base configurada
     */
    String getBaseUrl();

    /**
     * Registra una incidencia de un paciente.
     *
     * @param solicitante paciente autenticado
     * @param incidencia datos de la incidencia
     * @return incidencia registrada con número de seguimiento
     * @throws ApiException si el solicitante no es válido o faltan datos
     */
    IncidenciaPacienteDTO registrarIncidencia(Solicitante solicitante, IncidenciaPacienteDTO incidencia);

    /**
     * Obtiene una incidencia por su número de seguimiento.
     *
     * @param solicitante usuario autenticado
     * @param incidenciaId identificador de la incidencia
     * @return incidencia encontrada
     * @throws ApiException si no existe o no está autorizada
     */
    IncidenciaPacienteDTO obtenerIncidencia(Solicitante solicitante, Long incidenciaId);

    /**
     * Lista incidencias para administración.
     *
     * @param solicitante usuario administrativo
     * @return incidencias registradas
     * @throws ApiException si el solicitante no está autorizado
     */
    List<IncidenciaPacienteDTO> listarIncidencias(Solicitante solicitante);

    /**
     * Cambia el estado de una incidencia.
     *
     * @param solicitante usuario administrativo
     * @param incidenciaId identificador de la incidencia
     * @param nuevoEstado nuevo estado
     * @return incidencia actualizada
     * @throws ApiException si la operación no es válida
     */
    IncidenciaPacienteDTO cambiarEstadoIncidencia(Solicitante solicitante, Long incidenciaId,
                                                  String nuevoEstado);

    /**
     * Registra la respuesta de una encuesta de satisfacción.
     *
     * @param solicitante paciente autenticado
     * @param encuesta datos de la encuesta
     * @return encuesta registrada
     * @throws ApiException si la operación no es válida
     */
    EncuestaSatisfaccionDTO responderEncuesta(Solicitante solicitante, EncuestaSatisfaccionDTO encuesta);
}
