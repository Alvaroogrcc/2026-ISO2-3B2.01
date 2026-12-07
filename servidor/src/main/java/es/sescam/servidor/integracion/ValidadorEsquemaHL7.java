package es.sescam.servidor.integracion;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Validador estructural de mensajes HL7 v2 (RNF-FUN-02, CU-20).
 * <p>
 * Comprueba la versión del esquema, la cabecera {@code MSH}, el segmento de
 * paciente {@code PID} y la presencia de una orden {@code ORC}/{@code OBR} con
 * identificador. La validación completa contra el XSD oficial se conectará con
 * la integración real; este validador reproduce las reglas imprescindibles para
 * rechazar mensajes no conformes en las pruebas de contrato.
 * </p>
 */
public class ValidadorEsquemaHL7 implements ValidadorEsquemaIntegracion {

    private static final Set<String> VERSIONES_ADMITIDAS = Set.of("2.5.1", "2.5");

    @Override
    public ResultadoValidacion validar(MensajeIntegracion mensaje) {
        if (mensaje == null) {
            return ResultadoValidacion.incorrecto("El mensaje HL7 es obligatorio");
        }
        if (mensaje.tipo() != TipoMensajeIntegracion.HL7) {
            return ResultadoValidacion.incorrecto("El mensaje no es de tipo HL7");
        }
        List<String> errores = new ArrayList<>();
        validarVersion(mensaje.version(), errores);
        validarContenido(mensaje.contenido(), errores);
        return errores.isEmpty()
                ? ResultadoValidacion.correcto()
                : ResultadoValidacion.incorrecto(errores);
    }

    private void validarVersion(String version, List<String> errores) {
        if (version == null || version.isBlank()) {
            errores.add("La versión HL7 es obligatoria");
        } else if (!VERSIONES_ADMITIDAS.contains(version.trim())) {
            errores.add("Versión HL7 no admitida: " + version);
        }
    }

    private void validarContenido(String contenido, List<String> errores) {
        if (contenido == null || contenido.isBlank()) {
            errores.add("El contenido HL7 es obligatorio");
            return;
        }
        String[] segmentos = contenido.split("\\r\\n|\\r|\\n");
        String msh = buscarSegmento(segmentos, "MSH");
        if (msh == null) {
            errores.add("Falta el segmento MSH");
        } else {
            validarMsh(msh, errores);
        }
        String pid = buscarSegmento(segmentos, "PID");
        if (pid == null) {
            errores.add("Falta el segmento PID");
        } else {
            validarPid(pid, errores);
        }
        if (!tieneOrdenConIdentificador(segmentos)) {
            errores.add("Falta una orden ORC/OBR con identificador");
        }
    }

    private String buscarSegmento(String[] segmentos, String nombre) {
        for (String segmento : segmentos) {
            if (segmento != null && segmento.startsWith(nombre + "|")) {
                return segmento;
            }
        }
        return null;
    }

    private void validarMsh(String msh, List<String> errores) {
        String[] campos = msh.split("\\|", -1);
        if (campos.length < 9) {
            errores.add("El segmento MSH no contiene todos los campos obligatorios");
            return;
        }
        if (campos[1].isBlank()) {
            errores.add("El segmento MSH no informa los caracteres de codificación");
        }
        if (campos[8].isBlank()) {
            errores.add("El segmento MSH no informa el tipo de mensaje");
        }
    }

    private void validarPid(String pid, List<String> errores) {
        String[] campos = pid.split("\\|", -1);
        if (campos.length < 4 || campos[3].isBlank()) {
            errores.add("El segmento PID no informa el identificador del paciente");
        }
    }

    private boolean tieneOrdenConIdentificador(String[] segmentos) {
        for (String segmento : segmentos) {
            if (segmento == null) {
                continue;
            }
            if (segmento.startsWith("ORC|")) {
                String[] campos = segmento.split("\\|", -1);
                if (campos.length > 2 && !campos[2].isBlank()) {
                    return true;
                }
            }
            if (segmento.startsWith("OBR|")) {
                String[] campos = segmento.split("\\|", -1);
                if (campos.length > 3 && (!campos[2].isBlank() || !campos[3].isBlank())) {
                    return true;
                }
            }
        }
        return false;
    }
}
