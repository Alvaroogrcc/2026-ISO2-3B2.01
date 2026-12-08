package es.sescam.cliente.service.api;

import java.time.LocalDate;
import java.util.List;

import es.sescam.cliente.model.AgendaMedicaDTO;
import es.sescam.cliente.model.ExcepcionAgendaDTO;
import es.sescam.cliente.model.HuecoAgendaDTO;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Contrato API específico para la configuración de agendas médicas (CU-14).
 *
 * <p>Precondiciones: el {@link Solicitante} debe estar identificado por DNI y
 * tener rol {@code ADMINISTRADOR} (admisión); en caso contrario la API lanza
 * {@code ApiException} con estado 401 o 403. Los identificadores y periodos
 * inválidos devuelven error 400 y las entidades inexistentes error 404. Tiempo
 * máximo esperado: inmediato (sin llamada de red en la implementación actual).</p>
 */
public interface AgendaMedicaApiClient {

    String getBaseUrl();

    List<AgendaMedicaDTO> listarAgendas(Solicitante solicitante, Long doctorId);

    AgendaMedicaDTO crearAgenda(Solicitante solicitante, AgendaMedicaDTO agenda);

    AgendaMedicaDTO actualizarAgenda(Solicitante solicitante, Long id, AgendaMedicaDTO datos);

    void eliminarAgenda(Solicitante solicitante, Long id);

    List<ExcepcionAgendaDTO> listarExcepciones(Solicitante solicitante, Long doctorId);

    ExcepcionAgendaDTO bloquearExcepcion(Solicitante solicitante, ExcepcionAgendaDTO excepcion);

    void eliminarExcepcion(Solicitante solicitante, Long id);

    List<HuecoAgendaDTO> consultarDisponibilidad(Solicitante solicitante, Long doctorId,
                                                 LocalDate desde, LocalDate hasta);
}
