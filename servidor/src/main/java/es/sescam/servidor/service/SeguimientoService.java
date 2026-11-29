package es.sescam.servidor.service;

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
 * Contrato de negocio de las pruebas de seguimiento periódico (CU-07, RF-07).
 * <p>
 * Permite al médico definir periodicidad y número de seguimientos a partir de una
 * solicitud de prueba, genera automáticamente la necesidad de citas futuras como
 * citas pendientes, permite al paciente consultarlas y permite cancelar y
 * reprogramar un seguimiento. Toda operación comprueba el rol y registra el
 * acceso en la auditoría; la creación de la regla también registra el evento
 * {@code REGLA_SEGUIMIENTO}.
 * </p>
 * <p>
 * Acceso autorizado: {@code MEDICO} para programar; {@code PACIENTE},
 * {@code MEDICO}, {@code ADMINISTRATIVO} y {@code ADMINISTRADOR_SISTEMA} para
 * consultar y cancelar; los tres últimos (salvo {@code PACIENTE}) para
 * reprogramar. Las operaciones trabajan en memoria y responden por debajo del
 * objetivo p95 de 2 s (RNF-EF-01).
 * </p>
 */
public interface SeguimientoService {

    /**
     * Define una regla de seguimiento y genera sus necesidades de cita futura.
     *
     * @param medico médico que prescribe el seguimiento; debe tener rol {@code MEDICO}
     * @param solicitudId identificador de la solicitud de prueba de origen
     * @param periodicidad periodicidad de los seguimientos
     * @param numeroSeguimientos número de seguimientos a generar; debe ser positivo
     * @param fechaInicio fecha del primer seguimiento
     * @return la regla aplicada, con estado {@code ACTIVA}
     * @throws AccesoDenegado si el usuario no es médico
     * @throws ValidacionIncorrecta si faltan o no son válidos los parámetros
     * @throws EntidadNoEncontrada si no existe la solicitud, el paciente, el médico o el tipo de prueba
     */
    ReglaSeguimiento programar(Usuario medico, Long solicitudId, Periodicidad periodicidad,
            int numeroSeguimientos, LocalDate fechaInicio);

    /**
     * Devuelve los seguimientos programados para un paciente.
     *
     * @param solicitante usuario que consulta
     * @param pacienteId identificador del paciente
     * @return seguimientos del paciente; nunca nulo
     * @throws AccesoDenegado si el rol del solicitante no está autorizado
     * @throws ValidacionIncorrecta si el identificador es nulo
     */
    List<Seguimiento> listarPorPaciente(Usuario solicitante, Long pacienteId);

    /**
     * Devuelve las reglas de seguimiento aplicadas a un paciente.
     *
     * @param solicitante usuario que consulta
     * @param pacienteId identificador del paciente
     * @return reglas del paciente; nunca nulo
     * @throws AccesoDenegado si el rol del solicitante no está autorizado
     * @throws ValidacionIncorrecta si el identificador es nulo
     */
    List<ReglaSeguimiento> listarReglasPorPaciente(Usuario solicitante, Long pacienteId);

    /**
     * Cancela un seguimiento y libera su cita asociada.
     *
     * @param usuario usuario que cancela
     * @param seguimientoId identificador del seguimiento
     * @return el seguimiento cancelado
     * @throws AccesoDenegado si el rol del usuario no está autorizado
     * @throws EntidadNoEncontrada si el seguimiento no existe
     * @throws ValidacionIncorrecta si el seguimiento ya estaba cancelado
     */
    Seguimiento cancelar(Usuario usuario, Long seguimientoId);

    /**
     * Reprograma la fecha prevista de un seguimiento pendiente o cancelado.
     *
     * @param usuario usuario que reprograma
     * @param seguimientoId identificador del seguimiento
     * @param nuevaFecha nueva fecha prevista
     * @return el seguimiento reprogramado
     * @throws AccesoDenegado si el rol del usuario no está autorizado
     * @throws EntidadNoEncontrada si el seguimiento no existe
     * @throws ValidacionIncorrecta si la fecha es nula o el estado no permite reprogramación
     */
    Seguimiento reprogramar(Usuario usuario, Long seguimientoId, LocalDate nuevaFecha);
}
