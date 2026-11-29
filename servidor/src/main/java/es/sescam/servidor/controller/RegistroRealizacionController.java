package es.sescam.servidor.controller;

import java.util.List;
import java.util.Optional;

import es.sescam.servidor.model.Incidencia;
import es.sescam.servidor.model.RegistroRealizacion;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Puerta de entrada del servidor para el registro de realización de pruebas (CU-10).
 * <p>
 * Solo delega en el servicio; las reglas de negocio, el control de acceso y la
 * auditoría residen en la capa de servicio.
 * </p>
 */
public interface RegistroRealizacionController {

    /**
     * Registra la realización de una prueba.
     *
     * @param usuario médico que registra la realización
     * @param realizacion datos de la cita, la solicitud y las incidencias
     * @return registro persistido
     */
    RegistroRealizacion registrar(Usuario usuario, RegistroRealizacion realizacion);

    /**
     * Consulta el registro de realización de una cita.
     *
     * @param usuario médico que consulta
     * @param citaId identificador de la cita
     * @return registro encontrado o {@link Optional#empty()}
     */
    Optional<RegistroRealizacion> obtenerPorCita(Usuario usuario, Long citaId);

    /**
     * Lista las incidencias de una solicitud de prueba.
     *
     * @param usuario médico que consulta
     * @param solicitudId identificador de la solicitud de prueba
     * @return incidencias de la prueba
     */
    List<Incidencia> listarIncidenciasPorSolicitud(Usuario usuario, Long solicitudId);

    /**
     * Lista las incidencias de un paciente.
     *
     * @param usuario médico que consulta
     * @param pacienteId identificador del paciente
     * @return incidencias del paciente
     */
    List<Incidencia> listarIncidenciasPorPaciente(Usuario usuario, Long pacienteId);
}
