package es.sescam.servidor.controller;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import es.sescam.servidor.model.Incidencia;
import es.sescam.servidor.model.RegistroRealizacion;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.RegistroRealizacionService;

/**
 * Implementación del controlador de realización de pruebas (CU-10).
 */
public class RegistroRealizacionControllerImpl implements RegistroRealizacionController {

    private final RegistroRealizacionService servicio;

    /**
     * Crea el controlador con el servicio al que delega.
     *
     * @param servicio servicio de registro de realización
     */
    public RegistroRealizacionControllerImpl(RegistroRealizacionService servicio) {
        this.servicio = Objects.requireNonNull(servicio, "servicio");
    }

    @Override
    public RegistroRealizacion registrar(Usuario usuario, RegistroRealizacion realizacion) {
        return servicio.registrar(usuario, realizacion);
    }

    @Override
    public Optional<RegistroRealizacion> obtenerPorCita(Usuario usuario, Long citaId) {
        return servicio.obtenerPorCita(usuario, citaId);
    }

    @Override
    public List<Incidencia> listarIncidenciasPorSolicitud(Usuario usuario, Long solicitudId) {
        return servicio.listarIncidenciasPorSolicitud(usuario, solicitudId);
    }

    @Override
    public List<Incidencia> listarIncidenciasPorPaciente(Usuario usuario, Long pacienteId) {
        return servicio.listarIncidenciasPorPaciente(usuario, pacienteId);
    }
}
