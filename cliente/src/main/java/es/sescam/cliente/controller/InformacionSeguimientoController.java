package es.sescam.cliente.controller;

import es.sescam.cliente.service.auth.Solicitante;

/**
 * Controlador del cliente para la información de seguimiento y revisiones
 * (CU-05).
 * <p>
 * Conecta la vista con la API sin contener reglas de negocio. Traslada los
 * resultados a la vista y comunica los errores devueltos por la API.
 * </p>
 */
public interface InformacionSeguimientoController {

    /**
     * Consulta los seguimientos del paciente autenticado.
     *
     * @param solicitante paciente que consulta
     */
    void consultarMisSeguimientos(Solicitante solicitante);

    /**
     * Consulta las revisiones programadas del paciente autenticado.
     *
     * @param solicitante paciente que consulta
     */
    void consultarRevisionesProgramadas(Solicitante solicitante);

    /**
     * Consulta el detalle de un seguimiento.
     *
     * @param solicitante usuario que consulta
     * @param seguimientoId identificador del seguimiento
     */
    void consultarDetalle(Solicitante solicitante, Long seguimientoId);

    /**
     * Consulta los seguimientos de un paciente.
     *
     * @param solicitante usuario que consulta
     * @param pacienteId identificador del paciente
     */
    void consultarPorPaciente(Solicitante solicitante, Long pacienteId);
}
