package es.sescam.servidor.service;

import java.util.List;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.InformacionSeguimiento;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Contrato de negocio de la información de seguimiento y revisiones (CU-05).
 * <p>
 * El paciente consulta sus pruebas de seguimiento y sus revisiones programadas,
 * junto con las recomendaciones asociadas a cada prueba. El personal sanitario y
 * administrativo puede consultar los seguimientos de cualquier paciente. La
 * información se obtiene de los repositorios en cada petición, por lo que una
 * reprogramación realizada en el CU-07 se refleja de forma inmediata.
 * </p>
 * <p>
 * Todas las operaciones comprueban el rol (RNF-SEG-01) y registran el acceso en
 * la auditoría (RNF-SEG-02). Los mensajes de error no revelan datos clínicos.
 * Las consultas trabajan en memoria y responden por debajo del objetivo p95 de
 * 2 s (RNF-EF-01).
 * </p>
 */
public interface InformacionSeguimientoService {

    /**
     * Devuelve los seguimientos del paciente autenticado, ordenados por fecha
     * prevista ascendente.
     *
     * @param usuario paciente autenticado; debe tener rol {@code PACIENTE}
     * @return seguimientos propios del paciente; nunca nulo
     * @throws AccesoDenegado si el usuario no es un paciente o no puede
     *         identificarse con un paciente del sistema
     */
    List<InformacionSeguimiento> listarMisSeguimientos(Usuario usuario);

    /**
     * Devuelve las revisiones programadas del paciente autenticado, es decir,
     * sus seguimientos en estado {@code PENDIENTE} o {@code REPROGRAMADO},
     * ordenados por fecha prevista ascendente.
     *
     * @param usuario paciente autenticado; debe tener rol {@code PACIENTE}
     * @return revisiones programadas del paciente; nunca nulo
     * @throws AccesoDenegado si el usuario no es un paciente o no puede
     *         identificarse con un paciente del sistema
     */
    List<InformacionSeguimiento> listarRevisionesProgramadas(Usuario usuario);

    /**
     * Devuelve el detalle de un seguimiento con sus recomendaciones.
     *
     * @param usuario usuario que consulta
     * @param seguimientoId identificador del seguimiento
     * @return información del seguimiento solicitado
     * @throws ValidacionIncorrecta si el identificador es nulo
     * @throws EntidadNoEncontrada si el seguimiento no existe
     * @throws AccesoDenegado si el usuario no está autorizado o es un paciente
     *         y el seguimiento no es suyo
     */
    InformacionSeguimiento obtenerDetalle(Usuario usuario, Long seguimientoId);

    /**
     * Devuelve los seguimientos de un paciente, ordenados por fecha prevista
     * ascendente.
     *
     * @param usuario usuario que consulta; un paciente solo puede consultar su
     *        propio identificador
     * @param pacienteId identificador del paciente
     * @return seguimientos del paciente; nunca nulo
     * @throws ValidacionIncorrecta si el identificador es nulo
     * @throws AccesoDenegado si el rol no está autorizado o el paciente intenta
     *         consultar los seguimientos de otro paciente
     */
    List<InformacionSeguimiento> listarPorPaciente(Usuario usuario, Long pacienteId);
}
