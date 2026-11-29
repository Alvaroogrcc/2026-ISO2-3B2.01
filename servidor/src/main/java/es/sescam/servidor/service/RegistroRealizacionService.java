package es.sescam.servidor.service;

import java.util.List;
import java.util.Optional;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Incidencia;
import es.sescam.servidor.model.RegistroRealizacion;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Contrato de negocio para registrar la realización efectiva de una prueba (CU-10, RF-10).
 * <p>
 * Todas las operaciones reciben al {@link Usuario} solicitante y exigen el rol
 * {@code MEDICO} (RNF-SEG-01). Cada acceso a datos clínicos se notifica a la
 * auditoría centralizada con usuario, fecha y acción (RNF-SEG-02).
 * </p>
 */
public interface RegistroRealizacionService {

    /**
     * Registra la realización de la prueba asociada a una cita confirmada.
     * <p>
     * Precondiciones: el usuario debe ser médico; la cita y la solicitud de prueba
     * deben existir y pertenecer al mismo paciente; la cita debe estar confirmada;
     * y todas las incidencias indicadas deben tener descripción. La fecha y hora
     * de realización se asignan en el servidor.
     * </p>
     * <p>
     * Como resultado, la cita pasa a {@code REALIZADA}, se conserva el registro
     * con su fecha y hora, y cada incidencia queda vinculada a la cita, a la
     * solicitud de prueba y al paciente.
     * </p>
     *
     * @param usuario médico que registra la realización
     * @param realizacion datos de la cita, la solicitud y las incidencias
     * @return registro persistido, con identificador, fecha y estado de la cita
     * @throws AccesoDenegado si el usuario no tiene rol {@code MEDICO}
     * @throws ValidacionIncorrecta si faltan datos, la cita no está confirmada,
     *         la solicitud no corresponde al paciente o una incidencia está vacía
     * @throws EntidadNoEncontrada si la cita, la solicitud o su paciente no existen
     */
    RegistroRealizacion registrar(Usuario usuario, RegistroRealizacion realizacion);

    /**
     * Consulta el registro de realización de una cita.
     *
     * @param usuario médico que consulta
     * @param citaId identificador de la cita
     * @return registro encontrado o {@link Optional#empty()} si la cita no se ha realizado
     * @throws AccesoDenegado si el usuario no tiene rol {@code MEDICO}
     * @throws ValidacionIncorrecta si el identificador es nulo
     */
    Optional<RegistroRealizacion> obtenerPorCita(Usuario usuario, Long citaId);

    /**
     * Lista las incidencias documentadas para una solicitud de prueba.
     *
     * @param usuario médico que consulta
     * @param solicitudId identificador de la solicitud de prueba
     * @return incidencias de la prueba; nunca nulo
     * @throws AccesoDenegado si el usuario no tiene rol {@code MEDICO}
     * @throws ValidacionIncorrecta si el identificador es nulo
     */
    List<Incidencia> listarIncidenciasPorSolicitud(Usuario usuario, Long solicitudId);

    /**
     * Lista las incidencias documentadas para un paciente.
     *
     * @param usuario médico que consulta
     * @param pacienteId identificador del paciente
     * @return incidencias del paciente; nunca nulo
     * @throws AccesoDenegado si el usuario no tiene rol {@code MEDICO}
     * @throws ValidacionIncorrecta si el identificador es nulo
     */
    List<Incidencia> listarIncidenciasPorPaciente(Usuario usuario, Long pacienteId);
}
