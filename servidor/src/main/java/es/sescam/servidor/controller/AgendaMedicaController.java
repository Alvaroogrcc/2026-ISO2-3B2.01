package es.sescam.servidor.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import es.sescam.servidor.model.AgendaMedica;
import es.sescam.servidor.model.ExcepcionAgenda;
import es.sescam.servidor.model.HuecoAgenda;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Puerta de entrada del CU-14. Recibe las peticiones de configuración de
 * agendas médicas, delega en el servicio y devuelve el resultado sin contener
 * lógica de negocio.
 *
 * <p>Precondiciones: se requiere un usuario autenticado con rol
 * {@code ADMINISTRATIVO} o {@code ADMINISTRADOR_SISTEMA}; las excepciones de
 * validación, acceso y búsqueda se propagan desde el servicio. Roles
 * autorizados: admisión y administración. Tiempo máximo esperado: inmediato.</p>
 */
public interface AgendaMedicaController {

    AgendaMedica crearAgenda(Usuario solicitante, AgendaMedica agenda);

    AgendaMedica actualizarAgenda(Usuario solicitante, Long id, AgendaMedica datos);

    Optional<AgendaMedica> obtenerAgenda(Usuario solicitante, Long id);

    List<AgendaMedica> listarAgendas(Usuario solicitante, Long doctorId);

    void eliminarAgenda(Usuario solicitante, Long id);

    ExcepcionAgenda bloquearExcepcion(Usuario solicitante, ExcepcionAgenda excepcion);

    List<ExcepcionAgenda> listarExcepciones(Usuario solicitante, Long doctorId);

    void eliminarExcepcion(Usuario solicitante, Long id);

    List<HuecoAgenda> consultarDisponibilidad(Usuario solicitante, Long doctorId,
                                              LocalDate desde, LocalDate hasta);
}
