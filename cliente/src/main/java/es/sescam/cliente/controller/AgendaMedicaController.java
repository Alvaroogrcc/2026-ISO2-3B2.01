package es.sescam.cliente.controller;

import java.time.LocalDate;
import java.util.List;

import es.sescam.cliente.model.AgendaMedicaDTO;
import es.sescam.cliente.model.ExcepcionAgendaDTO;
import es.sescam.cliente.model.HuecoAgendaDTO;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Contrato del controlador de presentación del CU-14. Conecta la vista con la
 * API de agendas médicas; las reglas de negocio y la autorización final residen
 * en el servidor. Solo admisión (rol administrativo) puede utilizarlo.
 */
public interface AgendaMedicaController {

    void crearAgenda(Solicitante solicitante, AgendaMedicaDTO agenda);

    void editarAgenda(Solicitante solicitante, Long id, AgendaMedicaDTO datos);

    void eliminarAgenda(Solicitante solicitante, Long id);

    void listarAgendas(Solicitante solicitante, Long doctorId);

    void bloquearExcepcion(Solicitante solicitante, ExcepcionAgendaDTO excepcion);

    void eliminarExcepcion(Solicitante solicitante, Long id);

    void listarExcepciones(Solicitante solicitante, Long doctorId);

    void consultarDisponibilidad(Solicitante solicitante, Long doctorId, LocalDate desde,
                                 LocalDate hasta);

    void mostrarAgendas(List<AgendaMedicaDTO> agendas);

    void mostrarExcepciones(List<ExcepcionAgendaDTO> excepciones);

    void mostrarDisponibilidad(List<HuecoAgendaDTO> disponibilidad);

    void mostrarMensaje(String mensaje);
}
