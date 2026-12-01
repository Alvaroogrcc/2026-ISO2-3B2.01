package es.sescam.servidor.service;

import java.time.LocalDate;
import java.util.List;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.HuecoAgenda;
import es.sescam.servidor.model.SolicitudEstado;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Contrato de negocio de consulta del estado de solicitudes y agendas (CU-08).
 * <p>
 * El médico consulta el estado de tramitación de sus propias solicitudes y la
 * disponibilidad de su agenda de realización. Admisión actualiza el estado
 * cuando asigna, reprograma o cancela una cita, y el médico lo ve reflejado en
 * la siguiente consulta.
 * </p>
 * <p>
 * Todas las operaciones comprueban el rol (RNF-SEG-01) y registran el acceso en
 * la auditoría (RNF-SEG-02). Los mensajes de error no revelan datos clínicos.
 * Las consultas trabajan en memoria y responden por debajo del objetivo p95 de
 * 2 s (RNF-EF-01).
 * </p>
 */
public interface EstadoSolicitudesService {

    /**
     * Lista las solicitudes prescritas por el médico autenticado, ordenadas de
     * más reciente a más antigua.
     *
     * @param medico médico autenticado; debe tener rol {@code MEDICO} y DNI
     * @return solicitudes del médico con su estado
     * @throws AccesoDenegado si el usuario no es médico o no puede identificarse
     *         como doctor del sistema
     */
    List<SolicitudEstado> listarMisSolicitudes(Usuario medico);

    /**
     * Devuelve el detalle del estado de una solicitud del médico autenticado.
     *
     * @param medico médico autenticado
     * @param solicitudId identificador de la solicitud
     * @return estado de la solicitud
     * @throws ValidacionIncorrecta si el identificador es nulo
     * @throws EntidadNoEncontrada si la solicitud no existe
     * @throws AccesoDenegado si la solicitud pertenece a otro médico
     */
    SolicitudEstado obtenerDetalle(Usuario medico, Long solicitudId);

    /**
     * Consulta la disponibilidad de la agenda del médico autenticado en un
     * periodo, usando los horarios de atención configurados y las citas no
     * canceladas.
     *
     * @param medico médico autenticado
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @return disponibilidad por cada día con horario activo
     * @throws ValidacionIncorrecta si faltan fechas o el periodo es inválido
     * @throws AccesoDenegado si el usuario no es médico o no puede identificarse
     */
    List<HuecoAgenda> listarDisponibilidadAgenda(Usuario medico, LocalDate desde, LocalDate hasta);

    /**
     * Actualiza el estado de tramitación de una solicitud. Lo usa admisión al
     * asignar o reprogramar una cita ({@code CITADA}) o al cancelarla
     * ({@code CANCELADA}).
     *
     * @param usuario usuario administrativo o administrador del sistema
     * @param solicitudId identificador de la solicitud
     * @param nuevoEstado nuevo estado de la solicitud
     * @return estado actualizado
     * @throws AccesoDenegado si el usuario no tiene un rol autorizado
     * @throws ValidacionIncorrecta si el identificador o el estado son nulos o la
     *         transición no está permitida
     * @throws EntidadNoEncontrada si la solicitud no existe
     */
    SolicitudEstado actualizarEstado(Usuario usuario, Long solicitudId,
                                     EstadoSolicitud nuevoEstado);
}
