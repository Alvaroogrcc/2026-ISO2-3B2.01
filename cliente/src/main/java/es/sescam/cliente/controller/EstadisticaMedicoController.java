package es.sescam.cliente.controller;

import java.time.LocalDate;

import es.sescam.cliente.service.auth.Solicitante;

/**
 * Contrato del controlador de presentación de estadísticas del médico (CU-11).
 */
public interface EstadisticaMedicoController {

    /**
     * Consulta las estadísticas del médico autenticado.
     *
     * @param solicitante médico autenticado
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     */
    void consultarEstadisticas(Solicitante solicitante, LocalDate desde, LocalDate hasta);
}
