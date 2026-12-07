package es.sescam.servidor.integracion;

import java.util.List;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.ImagenMedica;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.SolicitudPrueba;

/**
 * Integración con los sistemas hospitalarios corporativos (CU-20).
 * <p>
 * Centraliza el intercambio con la HCE, el sistema de Admisión y el RIS/PACS.
 * Cada operación valida el token SSO, comprueba el rol, valida el mensaje
 * HL7/FHIR/DICOM contra su esquema antes de procesarlo, audita el acceso a datos
 * clínicos y registra los fallos para reintentarlos (RNF-FUN-02, RNF-SEG-02 y
 * RNF-SEG-03).
 * </p>
 * <p>
 * Las implementaciones no deben exponer datos clínicos en los mensajes de error
 * ni en los registros de fallo. El token SSO nunca se audita.
 * </p>
 */
public interface ServicioIntegracionHospitalaria {

    /**
     * Obtiene los antecedentes clínicos de un paciente desde la HCE.
     *
     * @param contexto contexto autenticado con token SSO y usuario
     * @param pacienteId identificador del paciente
     * @return antecedentes clínicos del paciente
     * @throws AccesoDenegado si el token no es válido o el usuario no tiene permiso
     * @throws ValidacionIncorrecta si el identificador no es válido
     * @throws IntegracionFallida si la HCE no responde tras los reintentos
     */
    List<AntecedenteClinico> obtenerAntecedentes(ContextoIntegracion contexto, Long pacienteId);

    /**
     * Envía una solicitud de prueba a la HCE como mensaje HL7.
     *
     * @param contexto contexto autenticado
     * @param solicitud solicitud prescrita
     * @throws AccesoDenegado si el token no es válido o el usuario no tiene permiso
     * @throws ValidacionIncorrecta si el mensaje no cumple el esquema HL7
     * @throws IntegracionFallida si la HCE no responde tras los reintentos
     */
    void enviarSolicitud(ContextoIntegracion contexto, SolicitudPrueba solicitud);

    /**
     * Envía un informe clínico firmado a la HCE como recurso FHIR.
     *
     * @param contexto contexto autenticado
     * @param informe informe firmado
     * @throws AccesoDenegado si el token no es válido o el usuario no tiene permiso
     * @throws ValidacionIncorrecta si el mensaje no cumple el esquema FHIR
     * @throws IntegracionFallida si la HCE no responde tras los reintentos
     */
    void enviarInforme(ContextoIntegracion contexto, InformeClinico informe);

    /**
     * Sincroniza un paciente con el sistema de Admisión como recurso FHIR.
     *
     * @param contexto contexto autenticado
     * @param paciente paciente a sincronizar
     * @param operacion alta, modificación o baja
     * @throws AccesoDenegado si el token no es válido o el usuario no tiene permiso
     * @throws ValidacionIncorrecta si el mensaje no cumple el esquema FHIR
     * @throws IntegracionFallida si Admisión no responde tras los reintentos
     */
    void sincronizarPaciente(ContextoIntegracion contexto, Paciente paciente,
                             OperacionAdmision operacion);

    /**
     * Lista las imágenes de un estudio a través del RIS/PACS.
     *
     * @param contexto contexto autenticado
     * @param mensajeDicom mensaje DICOM que identifica el estudio
     * @return metadatos de las imágenes del estudio
     * @throws AccesoDenegado si el token no es válido o el usuario no tiene permiso
     * @throws ValidacionIncorrecta si el mensaje no cumple el esquema DICOM
     * @throws IntegracionFallida si el RIS/PACS no responde tras los reintentos
     */
    List<ImagenMedica> listarImagenes(ContextoIntegracion contexto,
                                      MensajeIntegracion mensajeDicom);

    /**
     * Consulta los fallos de integración registrados.
     *
     * @param contexto contexto autenticado de un administrador del sistema
     * @return fallos registrados
     * @throws AccesoDenegado si el token no es válido o el usuario no tiene permiso
     */
    List<FalloIntegracion> consultarFallos(ContextoIntegracion contexto);

    /**
     * Reintenta un fallo registrado.
     *
     * @param contexto contexto autenticado de un administrador del sistema
     * @param falloId identificador del fallo
     * @return fallo actualizado
     * @throws AccesoDenegado si el token no es válido o el usuario no tiene permiso
     * @throws EntidadNoEncontrada si el fallo no existe
     * @throws ValidacionIncorrecta si el fallo no admite reintento
     */
    FalloIntegracion reintentar(ContextoIntegracion contexto, Long falloId);

    /**
     * Reintenta todos los fallos pendientes.
     *
     * @param contexto contexto autenticado de un administrador del sistema
     * @return número de fallos resueltos
     * @throws AccesoDenegado si el token no es válido o el usuario no tiene permiso
     */
    int reintentarPendientes(ContextoIntegracion contexto);
}
