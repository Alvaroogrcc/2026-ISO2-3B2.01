package es.sescam.servidor.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import es.sescam.servidor.model.AgendaMedica;
import es.sescam.servidor.model.ExcepcionAgenda;
import es.sescam.servidor.model.HuecoAgenda;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.AgendaMedicaService;

/**
 * Implementación del controlador del CU-14: exclusivamente delegación al
 * servicio.
 */
public class AgendaMedicaControllerImpl implements AgendaMedicaController {

    private final AgendaMedicaService agendaMedicaService;

    /**
     * Crea el controlador con el servicio de agendas médicas.
     *
     * @param agendaMedicaService servicio de agendas médicas
     */
    public AgendaMedicaControllerImpl(AgendaMedicaService agendaMedicaService) {
        this.agendaMedicaService = Objects.requireNonNull(agendaMedicaService,
                "agendaMedicaService");
    }

    @Override
    public AgendaMedica crearAgenda(Usuario solicitante, AgendaMedica agenda) {
        return agendaMedicaService.crearAgenda(solicitante, agenda);
    }

    @Override
    public AgendaMedica actualizarAgenda(Usuario solicitante, Long id, AgendaMedica datos) {
        return agendaMedicaService.actualizarAgenda(solicitante, id, datos);
    }

    @Override
    public Optional<AgendaMedica> obtenerAgenda(Usuario solicitante, Long id) {
        return agendaMedicaService.obtenerAgenda(solicitante, id);
    }

    @Override
    public List<AgendaMedica> listarAgendas(Usuario solicitante, Long doctorId) {
        return agendaMedicaService.listarAgendas(solicitante, doctorId);
    }

    @Override
    public void eliminarAgenda(Usuario solicitante, Long id) {
        agendaMedicaService.eliminarAgenda(solicitante, id);
    }

    @Override
    public ExcepcionAgenda bloquearExcepcion(Usuario solicitante, ExcepcionAgenda excepcion) {
        return agendaMedicaService.bloquearExcepcion(solicitante, excepcion);
    }

    @Override
    public List<ExcepcionAgenda> listarExcepciones(Usuario solicitante, Long doctorId) {
        return agendaMedicaService.listarExcepciones(solicitante, doctorId);
    }

    @Override
    public void eliminarExcepcion(Usuario solicitante, Long id) {
        agendaMedicaService.eliminarExcepcion(solicitante, id);
    }

    @Override
    public List<HuecoAgenda> consultarDisponibilidad(Usuario solicitante, Long doctorId,
                                                     LocalDate desde, LocalDate hasta) {
        return agendaMedicaService.consultarDisponibilidad(solicitante, doctorId, desde, hasta);
    }
}
