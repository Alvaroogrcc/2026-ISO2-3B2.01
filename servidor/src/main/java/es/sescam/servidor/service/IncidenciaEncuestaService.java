package es.sescam.servidor.service;

import java.util.List;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.EncuestaSatisfaccion;
import es.sescam.servidor.model.EstadoIncidencia;
import es.sescam.servidor.model.IncidenciaPaciente;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Contrato de negocio de incidencias y encuestas de satisfacción (CU-04).
 * <p>
 * El paciente registra incidencias sobre el servicio y responde encuestas de
 * satisfacción tras una prueba realizada. La administración consulta las
 * incidencias y actualiza su estado. Todas las operaciones comprueban el rol
 * (RNF-SEG-01) y registran el acceso en la auditoría (RNF-SEG-02).
 * </p>
 */
public interface IncidenciaEncuestaService {

    /**
     * Registra una incidencia de un paciente y devuelve la confirmación con su
     * número de seguimiento.
     *
     * @param usuario paciente autenticado
     * @param incidencia datos de la incidencia (categoría y descripción)
     * @return incidencia registrada con identificador asignado
     * @throws AccesoDenegado si el usuario no es un paciente identificable
     * @throws ValidacionIncorrecta si faltan datos obligatorios
     */
    IncidenciaPaciente registrarIncidencia(Usuario usuario, IncidenciaPaciente incidencia);

    /**
     * Obtiene una incidencia por su número de seguimiento.
     *
     * @param usuario usuario que consulta
     * @param incidenciaId identificador de la incidencia
     * @return incidencia encontrada
     * @throws AccesoDenegado si el usuario no tiene permiso o la incidencia no es propia
     * @throws ValidacionIncorrecta si el identificador es nulo
     * @throws EntidadNoEncontrada si la incidencia no existe
     */
    IncidenciaPaciente obtenerIncidencia(Usuario usuario, Long incidenciaId);

    /**
     * Lista las incidencias registradas para su consulta por administración.
     *
     * @param usuario usuario administrativo
     * @return lista de incidencias
     * @throws AccesoDenegado si el usuario no tiene un rol autorizado
     */
    List<IncidenciaPaciente> listarIncidencias(Usuario usuario);

    /**
     * Cambia el estado de una incidencia.
     *
     * @param usuario usuario administrativo
     * @param incidenciaId identificador de la incidencia
     * @param nuevoEstado nuevo estado
     * @return incidencia actualizada
     * @throws AccesoDenegado si el usuario no tiene un rol autorizado
     * @throws ValidacionIncorrecta si los datos son inválidos
     * @throws EntidadNoEncontrada si la incidencia no existe
     */
    IncidenciaPaciente cambiarEstadoIncidencia(Usuario usuario, Long incidenciaId,
                                               EstadoIncidencia nuevoEstado);

    /**
     * Registra la respuesta de una encuesta de satisfacción de una prueba.
     *
     * @param usuario paciente autenticado
     * @param encuesta datos de la encuesta
     * @return encuesta registrada
     * @throws AccesoDenegado si el usuario no es un paciente identificable o la prueba no es suya
     * @throws ValidacionIncorrecta si faltan datos, la prueba no está realizada o ya existe encuesta
     * @throws EntidadNoEncontrada si la prueba indicada no existe
     */
    EncuestaSatisfaccion responderEncuesta(Usuario usuario, EncuestaSatisfaccion encuesta);
}
