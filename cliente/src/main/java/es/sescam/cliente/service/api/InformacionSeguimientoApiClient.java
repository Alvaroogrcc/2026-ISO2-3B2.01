package es.sescam.cliente.service.api;

import java.util.List;

import es.sescam.cliente.model.InformacionSeguimientoDTO;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

/**
 * Contrato API del cliente para la información de seguimiento y revisiones
 * (CU-05).
 * <p>
 * El solicitante se identifica por DNI y rol para aplicar el control de acceso
 * en el borde de la API. Las operaciones no contienen reglas de presentación.
 * </p>
 */
public interface InformacionSeguimientoApiClient {

    /**
     * Devuelve la URL base de la API.
     *
     * @return URL base configurada
     */
    String getBaseUrl();

    /**
     * Devuelve los seguimientos del paciente autenticado.
     *
     * @param solicitante paciente que consulta
     * @return seguimientos propios; nunca nulo
     * @throws ApiException si la identidad o el rol no son válidos
     */
    List<InformacionSeguimientoDTO> listarMisSeguimientos(Solicitante solicitante);

    /**
     * Devuelve las revisiones programadas del paciente autenticado.
     *
     * @param solicitante paciente que consulta
     * @return revisiones pendientes o reprogramadas; nunca nulo
     * @throws ApiException si la identidad o el rol no son válidos
     */
    List<InformacionSeguimientoDTO> listarRevisionesProgramadas(Solicitante solicitante);

    /**
     * Devuelve el detalle de un seguimiento.
     *
     * @param solicitante usuario que consulta
     * @param seguimientoId identificador del seguimiento
     * @return información del seguimiento
     * @throws ApiException si la identidad, el rol o el identificador no son
     *         válidos, o si el seguimiento no existe
     */
    InformacionSeguimientoDTO obtenerDetalle(Solicitante solicitante, Long seguimientoId);

    /**
     * Devuelve los seguimientos de un paciente.
     *
     * @param solicitante usuario que consulta
     * @param pacienteId identificador del paciente
     * @return seguimientos del paciente; nunca nulo
     * @throws ApiException si la identidad, el rol o el identificador no son
     *         válidos, o si un paciente intenta consultar los datos de otro
     */
    List<InformacionSeguimientoDTO> listarPorPaciente(Solicitante solicitante, Long pacienteId);
}
