package es.sescam.servidor.controller;

import java.util.List;
import java.util.Objects;

import es.sescam.servidor.model.EncuestaSatisfaccion;
import es.sescam.servidor.model.EstadoIncidencia;
import es.sescam.servidor.model.IncidenciaPaciente;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.IncidenciaEncuestaService;

/**
 * Implementación del controlador de incidencias y encuestas (CU-04).
 */
public class IncidenciaEncuestaControllerImpl implements IncidenciaEncuestaController {

    private final IncidenciaEncuestaService incidenciaEncuestaService;

    public IncidenciaEncuestaControllerImpl(IncidenciaEncuestaService incidenciaEncuestaService) {
        this.incidenciaEncuestaService = Objects.requireNonNull(incidenciaEncuestaService,
                "incidenciaEncuestaService");
    }

    @Override
    public IncidenciaPaciente registrarIncidencia(Usuario usuario, IncidenciaPaciente incidencia) {
        return incidenciaEncuestaService.registrarIncidencia(usuario, incidencia);
    }

    @Override
    public IncidenciaPaciente obtenerIncidencia(Usuario usuario, Long incidenciaId) {
        return incidenciaEncuestaService.obtenerIncidencia(usuario, incidenciaId);
    }

    @Override
    public List<IncidenciaPaciente> listarIncidencias(Usuario usuario) {
        return incidenciaEncuestaService.listarIncidencias(usuario);
    }

    @Override
    public IncidenciaPaciente cambiarEstadoIncidencia(Usuario usuario, Long incidenciaId,
                                                      EstadoIncidencia nuevoEstado) {
        return incidenciaEncuestaService.cambiarEstadoIncidencia(usuario, incidenciaId, nuevoEstado);
    }

    @Override
    public EncuestaSatisfaccion responderEncuesta(Usuario usuario, EncuestaSatisfaccion encuesta) {
        return incidenciaEncuestaService.responderEncuesta(usuario, encuesta);
    }
}
