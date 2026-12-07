package es.sescam.cliente.service.api;

import java.util.List;

import es.sescam.cliente.model.IncidenciaDTO;
import es.sescam.cliente.model.RegistroRealizacionDTO;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

/**
 * Contrato API específico para el registro de realización de pruebas (CU-10).
 * <p>
 * Todas las operaciones exigen un {@link Solicitante} identificado con rol
 * {@code DOCTOR} y devuelven errores {@code 401} si falta identidad, {@code 403}
 * si el rol no es médico, {@code 400} si faltan datos y {@code 404} si no se
 * encuentra el recurso consultado. Tiempo máximo esperado: el de una llamada
 * remota ordinaria; la implementación actual es un contrato simulado sin red.
 * </p>
 */
public interface RegistroRealizacionApiClient {

    /**
     * Devuelve la URL base de la API.
     *
     * @return URL base configurada
     */
    String getBaseUrl();

    /**
     * Registra la realización efectiva de la prueba de una cita.
     *
     * @param solicitante médico que registra la realización
     * @param realizacion cita, solicitud de prueba e incidencias a documentar
     * @return registro devuelto por el servidor, con estado {@code REALIZADA}
     * @throws ApiException si la identidad, el rol o los datos no son válidos
     */
    RegistroRealizacionDTO registrar(Solicitante solicitante, RegistroRealizacionDTO realizacion);

    /**
     * Consulta el registro de realización de una cita.
     *
     * @param solicitante médico que consulta
     * @param citaId identificador de la cita
     * @return registro encontrado
     * @throws ApiException si la identidad, el rol o el identificador no son válidos
     */
    RegistroRealizacionDTO obtenerPorCita(Solicitante solicitante, Long citaId);

    /**
     * Lista las incidencias vinculadas a una solicitud de prueba.
     *
     * @param solicitante médico que consulta
     * @param solicitudId identificador de la solicitud de prueba
     * @return incidencias de la prueba; nunca nulo
     * @throws ApiException si la identidad, el rol o el identificador no son válidos
     */
    List<IncidenciaDTO> listarIncidenciasPorSolicitud(Solicitante solicitante, Long solicitudId);

    /**
     * Lista las incidencias vinculadas a un paciente.
     *
     * @param solicitante médico que consulta
     * @param pacienteId identificador del paciente
     * @return incidencias del paciente; nunca nulo
     * @throws ApiException si la identidad, el rol o el identificador no son válidos
     */
    List<IncidenciaDTO> listarIncidenciasPorPaciente(Solicitante solicitante, Long pacienteId);
}
