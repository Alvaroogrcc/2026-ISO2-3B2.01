package es.sescam.servidor.controller;

import java.util.List;
import java.util.Objects;

import es.sescam.servidor.model.InformacionSeguimiento;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.InformacionSeguimientoService;

/**
 * Implementación de la puerta de entrada de información de seguimiento (CU-05).
 * Se limita a delegar en el servicio sin aplicar reglas de negocio.
 */
public class InformacionSeguimientoControllerImpl implements InformacionSeguimientoController {

    private final InformacionSeguimientoService informacionSeguimientoService;

    /**
     * Crea el controlador con el servicio de información de seguimiento.
     *
     * @param informacionSeguimientoService servicio de información de seguimiento
     */
    public InformacionSeguimientoControllerImpl(
            InformacionSeguimientoService informacionSeguimientoService) {
        this.informacionSeguimientoService = Objects.requireNonNull(
                informacionSeguimientoService, "informacionSeguimientoService");
    }

    @Override
    public List<InformacionSeguimiento> listarMisSeguimientos(Usuario usuario) {
        return informacionSeguimientoService.listarMisSeguimientos(usuario);
    }

    @Override
    public List<InformacionSeguimiento> listarRevisionesProgramadas(Usuario usuario) {
        return informacionSeguimientoService.listarRevisionesProgramadas(usuario);
    }

    @Override
    public InformacionSeguimiento obtenerDetalle(Usuario usuario, Long seguimientoId) {
        return informacionSeguimientoService.obtenerDetalle(usuario, seguimientoId);
    }

    @Override
    public List<InformacionSeguimiento> listarPorPaciente(Usuario usuario, Long pacienteId) {
        return informacionSeguimientoService.listarPorPaciente(usuario, pacienteId);
    }
}
