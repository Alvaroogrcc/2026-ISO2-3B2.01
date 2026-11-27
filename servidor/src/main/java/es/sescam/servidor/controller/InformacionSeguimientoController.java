package es.sescam.servidor.controller;

import java.util.List;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.InformacionSeguimiento;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Puerta de entrada del servidor para la información de seguimiento y
 * revisiones (CU-05).
 * <p>
 * Todas las operaciones se limitan a delegar en
 * {@link es.sescam.servidor.service.InformacionSeguimientoService}; las reglas
 * de negocio, el control de acceso y la auditoría viven en el servicio.
 * </p>
 */
public interface InformacionSeguimientoController {

    /**
     * Devuelve los seguimientos del paciente autenticado.
     *
     * @param usuario paciente autenticado
     * @return seguimientos propios; nunca nulo
     * @throws AccesoDenegado si el usuario no es un paciente identificado
     */
    List<InformacionSeguimiento> listarMisSeguimientos(Usuario usuario);

    /**
     * Devuelve las revisiones programadas del paciente autenticado.
     *
     * @param usuario paciente autenticado
     * @return revisiones en estado pendiente o reprogramado; nunca nulo
     * @throws AccesoDenegado si el usuario no es un paciente identificado
     */
    List<InformacionSeguimiento> listarRevisionesProgramadas(Usuario usuario);

    /**
     * Devuelve el detalle de un seguimiento con sus recomendaciones.
     *
     * @param usuario usuario que consulta
     * @param seguimientoId identificador del seguimiento
     * @return información del seguimiento
     * @throws ValidacionIncorrecta si el identificador es nulo
     * @throws EntidadNoEncontrada si el seguimiento no existe
     * @throws AccesoDenegado si el usuario no está autorizado
     */
    InformacionSeguimiento obtenerDetalle(Usuario usuario, Long seguimientoId);

    /**
     * Devuelve los seguimientos de un paciente.
     *
     * @param usuario usuario que consulta
     * @param pacienteId identificador del paciente
     * @return seguimientos del paciente; nunca nulo
     * @throws ValidacionIncorrecta si el identificador es nulo
     * @throws AccesoDenegado si el rol no está autorizado o el paciente intenta
     *         consultar los datos de otro paciente
     */
    List<InformacionSeguimiento> listarPorPaciente(Usuario usuario, Long pacienteId);
}
