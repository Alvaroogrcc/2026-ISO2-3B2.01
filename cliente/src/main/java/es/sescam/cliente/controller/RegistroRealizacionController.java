package es.sescam.cliente.controller;

import es.sescam.cliente.model.RegistroRealizacionDTO;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Contrato del controlador de presentación del registro de realización de
 * pruebas (CU-10).
 * <p>
 * Conecta la vista con el contrato API; no contiene reglas de negocio ni accede
 * a clases del servidor. Los errores de la API se muestran como mensajes en la
 * vista.
 * </p>
 */
public interface RegistroRealizacionController {

    /**
     * Registra la realización de la prueba y muestra el resultado.
     *
     * @param solicitante médico que registra la realización
     * @param realizacion datos de la cita, la solicitud y las incidencias
     */
    void registrar(Solicitante solicitante, RegistroRealizacionDTO realizacion);

    /**
     * Consulta y muestra el registro de realización de una cita.
     *
     * @param solicitante médico que consulta
     * @param citaId identificador de la cita
     */
    void consultarPorCita(Solicitante solicitante, Long citaId);

    /**
     * Muestra las incidencias documentadas para una solicitud de prueba.
     *
     * @param solicitante médico que consulta
     * @param solicitudId identificador de la solicitud de prueba
     */
    void consultarIncidenciasPorSolicitud(Solicitante solicitante, Long solicitudId);

    /**
     * Muestra las incidencias documentadas para un paciente.
     *
     * @param solicitante médico que consulta
     * @param pacienteId identificador del paciente
     */
    void consultarIncidenciasPorPaciente(Solicitante solicitante, Long pacienteId);

    /**
     * Muestra un registro de realización en la vista.
     *
     * @param registro registro a mostrar
     */
    void mostrarRegistro(RegistroRealizacionDTO registro);

    /**
     * Muestra un mensaje en la vista.
     *
     * @param mensaje texto a mostrar
     */
    void mostrarMensaje(String mensaje);
}
