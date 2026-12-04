package es.sescam.servidor.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.AgendaMedica;
import es.sescam.servidor.model.ExcepcionAgenda;
import es.sescam.servidor.model.HuecoAgenda;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Contrato de negocio de la configuración de agendas médicas (CU-14).
 * <p>
 * Admisión define franjas horarias con capacidad por médico y día, bloquea
 * excepciones (vacaciones o ausencias) y consulta la disponibilidad resultante
 * para la citación. Las agendas activas de un mismo médico no pueden solaparse.
 * </p>
 * <p>
 * Precondiciones: todas las operaciones requieren un {@link Usuario} con rol
 * {@code ADMINISTRATIVO} o {@code ADMINISTRADOR_SISTEMA}; en caso contrario se
 * lanza {@link AccesoDenegado} (RNF-SEG-01). Las validaciones de entrada lanzan
 * {@link ValidacionIncorrecta} y la ausencia de entidades lanza
 * {@link EntidadNoEncontrada}. Toda operación queda registrada en el contrato de
 * auditoría (RNF-SEG-02). Tiempo máximo esperado: inmediato (sin red) y por
 * debajo del objetivo p95 de 2 s (RNF-EF-01).
 * </p>
 */
public interface AgendaMedicaService {

    /**
     * Crea una agenda para un médico y un día.
     *
     * @param solicitante usuario que realiza la operación
     * @param agenda agenda a crear
     * @return agenda guardada con su identificador
     * @throws AccesoDenegado si el usuario no es administrativo
     * @throws ValidacionIncorrecta si los datos son inválidos o la agenda se solapa
     * @throws EntidadNoEncontrada si el médico no existe
     */
    AgendaMedica crearAgenda(Usuario solicitante, AgendaMedica agenda);

    /**
     * Actualiza una agenda existente.
     *
     * @param solicitante usuario que realiza la operación
     * @param id identificador de la agenda
     * @param datos nuevos datos de la agenda
     * @return agenda actualizada
     * @throws AccesoDenegado si el usuario no es administrativo
     * @throws ValidacionIncorrecta si los datos son inválidos o la agenda se solapa
     * @throws EntidadNoEncontrada si la agenda o el médico no existen
     */
    AgendaMedica actualizarAgenda(Usuario solicitante, Long id, AgendaMedica datos);

    /**
     * Obtiene una agenda por su identificador.
     *
     * @param solicitante usuario que realiza la operación
     * @param id identificador de la agenda
     * @return agenda encontrada o {@link Optional#empty()} si no existe
     * @throws AccesoDenegado si el usuario no es administrativo
     */
    Optional<AgendaMedica> obtenerAgenda(Usuario solicitante, Long id);

    /**
     * Lista las agendas de un médico, o todas si no se indica médico.
     *
     * @param solicitante usuario que realiza la operación
     * @param doctorId identificador del médico; puede ser {@code null}
     * @return agendas ordenadas por fecha y hora de inicio
     * @throws AccesoDenegado si el usuario no es administrativo
     */
    List<AgendaMedica> listarAgendas(Usuario solicitante, Long doctorId);

    /**
     * Elimina una agenda existente.
     *
     * @param solicitante usuario que realiza la operación
     * @param id identificador de la agenda
     * @throws AccesoDenegado si el usuario no es administrativo
     * @throws EntidadNoEncontrada si la agenda no existe
     */
    void eliminarAgenda(Usuario solicitante, Long id);

    /**
     * Bloquea la agenda de un médico durante un rango de fechas.
     *
     * @param solicitante usuario que realiza la operación
     * @param excepcion excepción a registrar
     * @return excepción guardada con su identificador
     * @throws AccesoDenegado si el usuario no es administrativo
     * @throws ValidacionIncorrecta si los datos son inválidos
     * @throws EntidadNoEncontrada si el médico no existe
     */
    ExcepcionAgenda bloquearExcepcion(Usuario solicitante, ExcepcionAgenda excepcion);

    /**
     * Lista las excepciones de un médico, o todas si no se indica médico.
     *
     * @param solicitante usuario que realiza la operación
     * @param doctorId identificador del médico; puede ser {@code null}
     * @return excepciones registradas
     * @throws AccesoDenegado si el usuario no es administrativo
     */
    List<ExcepcionAgenda> listarExcepciones(Usuario solicitante, Long doctorId);

    /**
     * Elimina un bloqueo excepcional.
     *
     * @param solicitante usuario que realiza la operación
     * @param id identificador de la excepción
     * @throws AccesoDenegado si el usuario no es administrativo
     * @throws EntidadNoEncontrada si la excepción no existe
     */
    void eliminarExcepcion(Usuario solicitante, Long id);

    /**
     * Calcula la disponibilidad para citación de un médico en un periodo.
     * <p>
     * Cada franja activa se traduce en un {@link HuecoAgenda} con su capacidad
     * total, los huecos ocupados por citas no canceladas y las horas libres. Los
     * días cubiertos por una excepción se omiten.
     * </p>
     *
     * @param solicitante usuario que realiza la operación
     * @param doctorId identificador del médico
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @return disponibilidad ordenada por fecha y hora de inicio
     * @throws AccesoDenegado si el usuario no es administrativo
     * @throws ValidacionIncorrecta si el periodo es inválido
     * @throws EntidadNoEncontrada si el médico no existe
     */
    List<HuecoAgenda> consultarDisponibilidad(Usuario solicitante, Long doctorId,
                                              LocalDate desde, LocalDate hasta);
}
