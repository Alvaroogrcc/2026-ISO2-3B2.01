package es.sescam.cliente.controller;

import es.sescam.cliente.model.InformeClinicoDTO;
import es.sescam.cliente.model.MensajeIntegracionDTO;
import es.sescam.cliente.model.OperacionAdmision;
import es.sescam.cliente.model.PacienteDTO;
import es.sescam.cliente.model.SolicitudPruebaDTO;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Controlador de presentación de la integración hospitalaria (CU-20).
 * <p>
 * Traduce las acciones de la vista en llamadas al cliente de la API y comunica
 * los resultados a la vista. No contiene reglas de negocio ni accede al modelo
 * del servidor.
 * </p>
 */
public interface IntegracionHospitalariaController {

    /**
     * Consulta los antecedentes clínicos de un paciente y los muestra.
     *
     * @param solicitante usuario que realiza la petición
     * @param pacienteId identificador del paciente
     */
    void obtenerAntecedentes(Solicitante solicitante, Long pacienteId);

    /**
     * Lista las imágenes de un estudio y las muestra.
     *
     * @param solicitante usuario que realiza la petición
     * @param mensajeDicom mensaje DICOM que identifica el estudio
     */
    void listarImagenes(Solicitante solicitante, MensajeIntegracionDTO mensajeDicom);

    /**
     * Envía una solicitud de prueba a la HCE y muestra el resultado.
     *
     * @param solicitante usuario que realiza la petición
     * @param solicitud solicitud prescrita
     */
    void enviarSolicitud(Solicitante solicitante, SolicitudPruebaDTO solicitud);

    /**
     * Envía un informe clínico a la HCE y muestra el resultado.
     *
     * @param solicitante usuario que realiza la petición
     * @param informe informe firmado
     */
    void enviarInforme(Solicitante solicitante, InformeClinicoDTO informe);

    /**
     * Sincroniza un paciente con Admisión y muestra el resultado.
     *
     * @param solicitante usuario que realiza la petición
     * @param paciente paciente a sincronizar
     * @param operacion alta, modificación o baja
     */
    void sincronizarPaciente(Solicitante solicitante, PacienteDTO paciente,
                             OperacionAdmision operacion);

    /**
     * Consulta los fallos de integración y los muestra.
     *
     * @param solicitante usuario que realiza la petición
     */
    void consultarFallos(Solicitante solicitante);

    /**
     * Reintenta un fallo registrado y muestra el resultado.
     *
     * @param solicitante usuario que realiza la petición
     * @param falloId identificador del fallo
     */
    void reintentar(Solicitante solicitante, Long falloId);

    /**
     * Reintenta los fallos pendientes y muestra el resultado.
     *
     * @param solicitante usuario que realiza la petición
     */
    void reintentarPendientes(Solicitante solicitante);
}
