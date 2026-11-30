package es.sescam.servidor.controller;

import java.time.LocalDate;
import java.util.List;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Periodicidad;
import es.sescam.servidor.model.ReglaSeguimiento;
import es.sescam.servidor.model.Seguimiento;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Puerta de entrada del servidor para la programación y consulta de seguimientos
 * periódicos (CU-07). Todas las reglas se delegan en {@code SeguimientoService}.
 */
public interface SeguimientoController {

    /**
     * Programa una regla de seguimiento a partir de una solicitud de prueba.
     *
     * @param medico médico que programa el seguimiento
     * @param solicitudId identificador de la solicitud de origen
     * @param periodicidad periodicidad elegida
     * @param numeroSeguimientos número de seguimientos a generar
     * @param fechaInicio fecha del primer seguimiento
     * @return la regla aplicada
     * @throws AccesoDenegado si el usuario no es médico
     * @throws ValidacionIncorrecta si los parámetros no son válidos
     * @throws EntidadNoEncontrada si no existe la solicitud o alguna entidad relacionada
     */
    ReglaSeguimiento programar(Usuario medico, Long solicitudId, Periodicidad periodicidad,
            int numeroSeguimientos, LocalDate fechaInicio);

    /**
     * Devuelve los seguimientos de un paciente.
     *
     * @param solicitante usuario que consulta
     * @param pacienteId identificador del paciente
     * @return seguimientos del paciente; nunca nulo
     * @throws AccesoDenegado si el rol no está autorizado
     * @throws ValidacionIncorrecta si el identificador es nulo
     */
    List<Seguimiento> listarPorPaciente(Usuario solicitante, Long pacienteId);

    /**
     * Devuelve las reglas de seguimiento aplicadas a un paciente.
     *
     * @param solicitante usuario que consulta
     * @param pacienteId identificador del paciente
     * @return reglas del paciente; nunca nulo
     * @throws AccesoDenegado si el rol no está autorizado
     * @throws ValidacionIncorrecta si el identificador es nulo
     */
    List<ReglaSeguimiento> listarReglasPorPaciente(Usuario solicitante, Long pacienteId);

    /**
     * Cancela un seguimiento y libera su cita asociada.
     *
     * @param usuario usuario que cancela
     * @param seguimientoId identificador del seguimiento
     * @return el seguimiento cancelado
     * @throws AccesoDenegado si el rol no está autorizado
     * @throws EntidadNoEncontrada si el seguimiento no existe
     * @throws ValidacionIncorrecta si ya estaba cancelado
     */
    Seguimiento cancelar(Usuario usuario, Long seguimientoId);

    /**
     * Reprograma la fecha prevista de un seguimiento.
     *
     * @param usuario usuario que reprograma
     * @param seguimientoId identificador del seguimiento
     * @param nuevaFecha nueva fecha prevista
     * @return el seguimiento reprogramado
     * @throws AccesoDenegado si el rol no está autorizado
     * @throws EntidadNoEncontrada si el seguimiento no existe
     * @throws ValidacionIncorrecta si la fecha no es válida o el estado no permite reprogramación
     */
    Seguimiento reprogramar(Usuario usuario, Long seguimientoId, LocalDate nuevaFecha);
}
