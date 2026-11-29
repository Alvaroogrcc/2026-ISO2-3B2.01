package es.sescam.servidor.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import es.sescam.servidor.model.Periodicidad;
import es.sescam.servidor.model.ReglaSeguimiento;
import es.sescam.servidor.model.Seguimiento;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.SeguimientoService;

/**
 * Implementación de la puerta de entrada de seguimientos (CU-07).
 * Se limita a delegar en el servicio sin aplicar reglas de negocio.
 */
public class SeguimientoControllerImpl implements SeguimientoController {

    private final SeguimientoService seguimientoService;

    public SeguimientoControllerImpl(SeguimientoService seguimientoService) {
        this.seguimientoService = Objects.requireNonNull(seguimientoService, "seguimientoService");
    }

    @Override
    public ReglaSeguimiento programar(Usuario medico, Long solicitudId, Periodicidad periodicidad,
            int numeroSeguimientos, LocalDate fechaInicio) {
        return seguimientoService.programar(medico, solicitudId, periodicidad,
                numeroSeguimientos, fechaInicio);
    }

    @Override
    public List<Seguimiento> listarPorPaciente(Usuario solicitante, Long pacienteId) {
        return seguimientoService.listarPorPaciente(solicitante, pacienteId);
    }

    @Override
    public List<ReglaSeguimiento> listarReglasPorPaciente(Usuario solicitante, Long pacienteId) {
        return seguimientoService.listarReglasPorPaciente(solicitante, pacienteId);
    }

    @Override
    public Seguimiento cancelar(Usuario usuario, Long seguimientoId) {
        return seguimientoService.cancelar(usuario, seguimientoId);
    }

    @Override
    public Seguimiento reprogramar(Usuario usuario, Long seguimientoId, LocalDate nuevaFecha) {
        return seguimientoService.reprogramar(usuario, seguimientoId, nuevaFecha);
    }
}
