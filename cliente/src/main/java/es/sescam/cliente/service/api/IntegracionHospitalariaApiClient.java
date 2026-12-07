package es.sescam.cliente.service.api;

import java.util.List;

import es.sescam.cliente.model.AntecedenteClinicoDTO;
import es.sescam.cliente.model.FalloIntegracionDTO;
import es.sescam.cliente.model.ImagenMedicaDTO;
import es.sescam.cliente.model.InformeClinicoDTO;
import es.sescam.cliente.model.MensajeIntegracionDTO;
import es.sescam.cliente.model.OperacionAdmision;
import es.sescam.cliente.model.PacienteDTO;
import es.sescam.cliente.model.SolicitudPruebaDTO;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

/**
 * Contrato API de la integración con sistemas hospitalarios (CU-20).
 * <p>
 * El solicitante se identifica por DNI. La consulta de antecedentes y de
 * imágenes está disponible para {@code DOCTOR} y {@code ADMINISTRADOR}; el envío
 * de solicitudes e informes a la HCE está reservado a {@code DOCTOR}; la
 * sincronización con Admisión y la gestión de fallos corresponden al rol
 * {@code ADMINISTRADOR}. La autorización definitiva se aplica de nuevo en el
 * servidor.
 * </p>
 */
public interface IntegracionHospitalariaApiClient {

    /**
     * Devuelve la URL base de la API.
     *
     * @return URL base configurada
     */
    String getBaseUrl();

    /**
     * Obtiene los antecedentes clínicos de un paciente desde la HCE.
     *
     * @param solicitante médico o administrador que realiza la petición
     * @param pacienteId identificador del paciente
     * @return antecedentes clínicos
     * @throws ApiException si el solicitante no está autorizado o falta el identificador
     */
    List<AntecedenteClinicoDTO> obtenerAntecedentes(Solicitante solicitante, Long pacienteId);

    /**
     * Lista las imágenes de un estudio a través del RIS/PACS.
     *
     * @param solicitante médico o administrador que realiza la petición
     * @param mensajeDicom mensaje DICOM que identifica el estudio
     * @return metadatos de las imágenes
     * @throws ApiException si el solicitante no está autorizado o el mensaje no es válido
     */
    List<ImagenMedicaDTO> listarImagenes(Solicitante solicitante,
                                         MensajeIntegracionDTO mensajeDicom);

    /**
     * Envía una solicitud de prueba a la HCE como mensaje HL7.
     *
     * @param solicitante médico que prescribe
     * @param solicitud solicitud prescrita
     * @throws ApiException si el solicitante no está autorizado o la solicitud no es válida
     */
    void enviarSolicitud(Solicitante solicitante, SolicitudPruebaDTO solicitud);

    /**
     * Envía un informe clínico firmado a la HCE como recurso FHIR.
     *
     * @param solicitante médico que firma el informe
     * @param informe informe firmado
     * @throws ApiException si el solicitante no está autorizado o el informe no es válido
     */
    void enviarInforme(Solicitante solicitante, InformeClinicoDTO informe);

    /**
     * Sincroniza un paciente con el sistema de Admisión.
     *
     * @param solicitante administrador que realiza la petición
     * @param paciente paciente a sincronizar
     * @param operacion alta, modificación o baja
     * @throws ApiException si el solicitante no está autorizado o faltan datos
     */
    void sincronizarPaciente(Solicitante solicitante, PacienteDTO paciente,
                             OperacionAdmision operacion);

    /**
     * Consulta los fallos de integración registrados.
     *
     * @param solicitante administrador que realiza la petición
     * @return fallos registrados
     * @throws ApiException si el solicitante no está autorizado
     */
    List<FalloIntegracionDTO> consultarFallos(Solicitante solicitante);

    /**
     * Reintenta un fallo registrado.
     *
     * @param solicitante administrador que realiza la petición
     * @param falloId identificador del fallo
     * @return fallo actualizado
     * @throws ApiException si el solicitante no está autorizado, el fallo no existe
     *         o no admite reintento
     */
    FalloIntegracionDTO reintentar(Solicitante solicitante, Long falloId);

    /**
     * Reintenta todos los fallos pendientes.
     *
     * @param solicitante administrador que realiza la petición
     * @return número de fallos resueltos
     * @throws ApiException si el solicitante no está autorizado
     */
    int reintentarPendientes(Solicitante solicitante);
}
