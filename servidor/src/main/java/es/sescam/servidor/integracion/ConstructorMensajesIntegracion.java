package es.sescam.servidor.integracion;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.SolicitudPrueba;

/**
 * Construye los mensajes HL7/FHIR/DICOM que se validan antes de enviarlos a los
 * sistemas hospitalarios (RNF-FUN-02, CU-20).
 * <p>
 * Los mensajes se generan con los datos del dominio. Si falta un dato
 * obligatorio, el mensaje se construye igualmente con el campo vacío para que
 * el validador de esquema lo rechace y no se procese parcialmente.
 * </p>
 */
public final class ConstructorMensajesIntegracion {

    private static final DateTimeFormatter FORMATO_HL7 =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss").withZone(ZoneOffset.UTC);
    private static final String VERSION_HL7 = "2.5.1";
    private static final String VERSION_FHIR = "R4";
    private static final String VERSION_DICOM = "2024e";

    private ConstructorMensajesIntegracion() {
    }

    /**
     * Construye un mensaje HL7 ORM de solicitud de prueba.
     *
     * @param solicitud solicitud prescrita
     * @return mensaje HL7 listo para validar
     */
    public static MensajeIntegracion solicitudHL7(SolicitudPrueba solicitud) {
        String id = solicitud == null ? "" : texto(solicitud.getId());
        Paciente paciente = solicitud == null ? null : solicitud.getPaciente();
        String pacienteId = paciente == null ? "" : texto(paciente.getId());
        String dni = paciente == null ? "" : limpiarHL7(paciente.getDni());
        String apellidos = paciente == null ? "" : limpiarHL7(paciente.getApellidos());
        String nombre = paciente == null ? "" : limpiarHL7(paciente.getNombre());
        String doctorId = solicitud == null || solicitud.getDoctor() == null
                ? "" : texto(solicitud.getDoctor().getId());
        String prueba = solicitud == null || solicitud.getTipoPrueba() == null
                ? "" : limpiarHL7(solicitud.getTipoPrueba().getNombre());
        String fecha = solicitud == null || solicitud.getFechaSolicitud() == null
                ? "" : FORMATO_HL7.format(solicitud.getFechaSolicitud());

        String contenido = "MSH|^~\\&|RADIO|SESCAM|HCE|SESCAM|" + fecha
                + "||ORM^O01|MSG-" + id + "|P|" + VERSION_HL7 + "\r\n"
                + "PID|" + pacienteId + "||" + dni + "||" + apellidos + "^" + nombre + "\r\n"
                + "ORC|NW|" + id + "\r\n"
                + "OBR|" + id + "|" + id + "|" + prueba + "|||||||||||||||" + doctorId + "\r\n";
        return new MensajeIntegracion(TipoMensajeIntegracion.HL7, VERSION_HL7, contenido);
    }

    /**
     * Construye un recurso FHIR DiagnosticReport para un informe firmado.
     *
     * @param informe informe clínico
     * @return mensaje FHIR listo para validar
     */
    public static MensajeIntegracion informeFHIR(InformeClinico informe) {
        String id = informe == null ? "" : texto(informe.getId());
        String pacienteId = informe == null || informe.getPaciente() == null
                ? "" : texto(informe.getPaciente().getId());
        String conclusion = informe == null ? "" : escaparJson(informe.getConclusion());
        String contenido = "{\"resourceType\":\"DiagnosticReport\",\"id\":\"" + id
                + "\",\"status\":\"final\",\"subject\":{\"reference\":\"Patient/" + pacienteId
                + "\"},\"conclusion\":\"" + conclusion + "\"}";
        return new MensajeIntegracion(TipoMensajeIntegracion.FHIR, VERSION_FHIR, contenido);
    }

    /**
     * Construye un recurso FHIR Patient con los datos demográficos.
     *
     * @param paciente paciente a sincronizar
     * @return mensaje FHIR listo para validar
     */
    public static MensajeIntegracion pacienteFHIR(Paciente paciente) {
        String id = paciente == null ? "" : texto(paciente.getId());
        String dni = paciente == null ? "" : escaparJson(paciente.getDni());
        String apellidos = paciente == null ? "" : escaparJson(paciente.getApellidos());
        String nombre = paciente == null ? "" : escaparJson(paciente.getNombre());
        String nacimiento = paciente == null || paciente.getFechaNacimiento() == null
                ? "" : paciente.getFechaNacimiento().toString();
        String contenido = "{\"resourceType\":\"Patient\",\"id\":\"" + id
                + "\",\"identifier\":[{\"system\":\"urn:sescam:dni\",\"value\":\"" + dni
                + "\"}],\"name\":[{\"family\":\"" + apellidos + "\",\"given\":[\"" + nombre
                + "\"]}],\"birthDate\":\"" + nacimiento + "\"}";
        return new MensajeIntegracion(TipoMensajeIntegracion.FHIR, VERSION_FHIR, contenido);
    }

    /**
     * Construye un mensaje DICOM con los atributos que identifican un estudio.
     *
     * @param estudioId Study Instance UID
     * @param serie Series Instance UID
     * @param sop SOP Instance UID
     * @param modalidad modalidad DICOM
     * @return mensaje DICOM listo para validar
     */
    public static MensajeIntegracion estudioDICOM(String estudioId, String serie, String sop,
                                                  String modalidad) {
        String contenido = "StudyInstanceUID=" + limpiarDicom(estudioId)
                + ";SeriesInstanceUID=" + limpiarDicom(serie)
                + ";SOPInstanceUID=" + limpiarDicom(sop)
                + ";Modality=" + limpiarDicom(modalidad);
        return new MensajeIntegracion(TipoMensajeIntegracion.DICOM, VERSION_DICOM, contenido);
    }

    /**
     * Extrae el valor de un atributo DICOM del contenido.
     *
     * @param mensaje mensaje DICOM
     * @param atributo nombre del atributo
     * @return valor del atributo, o cadena vacía si no está
     */
    public static String extraerAtributoDicom(MensajeIntegracion mensaje, String atributo) {
        if (mensaje == null || mensaje.contenido() == null || atributo == null) {
            return "";
        }
        for (String par : mensaje.contenido().split(";")) {
            int separador = par.indexOf('=');
            if (separador > 0 && par.substring(0, separador).trim().equals(atributo)) {
                return par.substring(separador + 1).trim();
            }
        }
        return "";
    }

    private static String texto(Long valor) {
        return valor == null ? "" : valor.toString();
    }

    private static String limpiarHL7(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.replace('|', ' ').replace('^', ' ').replace('~', ' ').replace('\\', ' ')
                .replace('\r', ' ').replace('\n', ' ').trim();
    }

    private static String limpiarDicom(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.replace(';', ' ').replace('=', ' ').trim();
    }

    private static String escaparJson(String valor) {
        if (valor == null) {
            return "";
        }
        StringBuilder resultado = new StringBuilder(valor.length());
        for (int indice = 0; indice < valor.length(); indice++) {
            char caracter = valor.charAt(indice);
            switch (caracter) {
                case '"' -> resultado.append("\\\"");
                case '\\' -> resultado.append("\\\\");
                case '\b' -> resultado.append("\\b");
                case '\f' -> resultado.append("\\f");
                case '\n' -> resultado.append("\\n");
                case '\r' -> resultado.append("\\r");
                case '\t' -> resultado.append("\\t");
                default -> {
                    if (caracter >= 0x20) {
                        resultado.append(caracter);
                    }
                }
            }
        }
        return resultado.toString();
    }
}
