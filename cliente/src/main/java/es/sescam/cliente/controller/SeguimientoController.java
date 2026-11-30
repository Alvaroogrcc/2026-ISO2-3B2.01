package es.sescam.cliente.controller;

import java.time.LocalDate;

import es.sescam.cliente.model.PeriodicidadDTO;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Controlador del cliente para los seguimientos periódicos (CU-07).
 * Conecta la vista con la API sin contener reglas de negocio.
 */
public interface SeguimientoController {

    void programar(Solicitante solicitante, Long solicitudId, PeriodicidadDTO periodicidad,
            int numeroSeguimientos, LocalDate fechaInicio);

    void consultarMisSeguimientos(Solicitante solicitante, Long pacienteId);

    void consultarReglas(Solicitante solicitante, Long pacienteId);

    void cancelar(Solicitante solicitante, Long seguimientoId);

    void reprogramar(Solicitante solicitante, Long seguimientoId, LocalDate nuevaFecha);
}
