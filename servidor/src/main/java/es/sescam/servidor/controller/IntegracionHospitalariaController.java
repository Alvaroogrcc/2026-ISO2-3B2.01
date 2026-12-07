package es.sescam.servidor.controller;

import java.util.List;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.integracion.AntecedenteClinico;
import es.sescam.servidor.integracion.FalloIntegracion;
import es.sescam.servidor.integracion.IntegracionFallida;
import es.sescam.servidor.integracion.MensajeIntegracion;
import es.sescam.servidor.integracion.OperacionAdmision;
import es.sescam.servidor.model.ImagenMedica;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Puerta de entrada de la integración con sistemas hospitalarios (CU-20).
 * <p>
 * No contiene lógica: recibe el usuario ya autenticado y el token SSO que debe
 * propagarse, y delega en el servicio de integración.
 * </p>
 */
public interface IntegracionHospitalariaController {

    /**
     * Consulta los fallos de integración registrados.
     *
     * @param usuario administrador del sistema
     * @param tokenSSO token SSO del usuario
     * @return fallos registrados
     * @throws AccesoDenegado si el token no es válido o el usuario no tiene permiso
     */
    List<FalloIntegracion> consultarFallos(Usuario usuario, String tokenSSO);

    /**
     * Reintenta un fallo registrado.
     *
     * @param usuario administrador del sistema
     * @param tokenSSO token SSO del usuario
     * @param falloId identificador del fallo
     * @return fallo actualizado
     * @throws AccesoDenegado si el token no es válido o el usuario no tiene permiso
     * @throws EntidadNoEncontrada si el fallo no existe
     * @throws ValidacionIncorrecta si el fallo no admite reintento
     */
    FalloIntegracion reintentar(Usuario usuario, String tokenSSO, Long falloId);

    /**
     * Reintenta todos los fallos pendientes.
     *
     * @param usuario administrador del sistema
     * @param tokenSSO token SSO del usuario
     * @return número de fallos resueltos
     * @throws AccesoDenegado si el token no es válido o el usuario no tiene permiso
     */
    int reintentarPendientes(Usuario usuario, String tokenSSO);

    /**
     * Obtiene los antecedentes clínicos de un paciente desde la HCE.
     *
     * @param usuario médico o administrador del sistema
     * @param tokenSSO token SSO del usuario
     * @param pacienteId identificador del paciente
     * @return antecedentes clínicos
     * @throws AccesoDenegado si el token no es válido o el usuario no tiene permiso
     * @throws ValidacionIncorrecta si el identificador no es válido
     * @throws IntegracionFallida si la HCE no responde tras los reintentos
     */
    List<AntecedenteClinico> obtenerAntecedentes(Usuario usuario, String tokenSSO,
                                                 Long pacienteId);

    /**
     * Lista las imágenes de un estudio a través del RIS/PACS.
     *
     * @param usuario médico o administrador del sistema
     * @param tokenSSO token SSO del usuario
     * @param mensajeDicom mensaje DICOM que identifica el estudio
     * @return metadatos de las imágenes
     * @throws AccesoDenegado si el token no es válido o el usuario no tiene permiso
     * @throws ValidacionIncorrecta si el mensaje DICOM no cumple el esquema
     * @throws IntegracionFallida si el RIS/PACS no responde tras los reintentos
     */
    List<ImagenMedica> listarImagenes(Usuario usuario, String tokenSSO,
                                      MensajeIntegracion mensajeDicom);

    /**
     * Envía una solicitud de prueba a la HCE como mensaje HL7.
     *
     * @param usuario médico que prescribe
     * @param tokenSSO token SSO del usuario
     * @param solicitud solicitud prescrita
     * @throws AccesoDenegado si el token no es válido o el usuario no tiene permiso
     * @throws ValidacionIncorrecta si el mensaje no cumple el esquema HL7
     * @throws IntegracionFallida si la HCE no responde tras los reintentos
     */
    void enviarSolicitud(Usuario usuario, String tokenSSO, SolicitudPrueba solicitud);

    /**
     * Envía un informe clínico firmado a la HCE como recurso FHIR.
     *
     * @param usuario médico que firma el informe
     * @param tokenSSO token SSO del usuario
     * @param informe informe firmado
     * @throws AccesoDenegado si el token no es válido o el usuario no tiene permiso
     * @throws ValidacionIncorrecta si el mensaje no cumple el esquema FHIR
     * @throws IntegracionFallida si la HCE no responde tras los reintentos
     */
    void enviarInforme(Usuario usuario, String tokenSSO, InformeClinico informe);

    /**
     * Sincroniza un paciente con el sistema de Admisión.
     *
     * @param usuario personal administrativo o administrador del sistema
     * @param tokenSSO token SSO del usuario
     * @param paciente paciente a sincronizar
     * @param operacion alta, modificación o baja
     * @throws AccesoDenegado si el token no es válido o el usuario no tiene permiso
     * @throws ValidacionIncorrecta si el mensaje no cumple el esquema FHIR
     * @throws IntegracionFallida si Admisión no responde tras los reintentos
     */
    void sincronizarPaciente(Usuario usuario, String tokenSSO, Paciente paciente,
                             OperacionAdmision operacion);
}
