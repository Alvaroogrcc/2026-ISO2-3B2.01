package es.sescam.servidor.integracion;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validador estructural de recursos FHIR en JSON (RNF-FUN-02, CU-20).
 * <p>
 * Comprueba la versión FHIR, que el contenido sea un objeto JSON y que el
 * recurso incluya los elementos mínimos de su tipo con valor no vacío. La
 * sustitución por un validador de JSON Schema oficial se realizará al conectar
 * la integración real; este contrato permite rechazar ya los mensajes no
 * conformes en las pruebas.
 * </p>
 */
public class ValidadorEsquemaFHIR implements ValidadorEsquemaIntegracion {

    private static final Set<String> VERSIONES_ADMITIDAS = Set.of("R4", "4.0.1", "R4B", "4.3.0");
    private static final Set<String> RECURSOS_ADMITIDOS = Set.of("Patient", "DiagnosticReport",
            "ServiceRequest", "Observation", "Bundle");
    private static final Pattern TIPO_RECURSO =
            Pattern.compile("\"resourceType\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern VALOR_ID =
            Pattern.compile("\"id\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern VALOR_REFERENCIA =
            Pattern.compile("\"reference\"\\s*:\\s*\"[^\"/]+/[^\"]+\"");
    private static final Pattern VALOR_TEXTO =
            Pattern.compile("\"(?:value|family|given|type)\"\\s*:\\s*\"([^\"]+)\"");

    @Override
    public ResultadoValidacion validar(MensajeIntegracion mensaje) {
        if (mensaje == null) {
            return ResultadoValidacion.incorrecto("El mensaje FHIR es obligatorio");
        }
        if (mensaje.tipo() != TipoMensajeIntegracion.FHIR) {
            return ResultadoValidacion.incorrecto("El mensaje no es de tipo FHIR");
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
            errores.add("La versión FHIR es obligatoria");
        } else if (!VERSIONES_ADMITIDAS.contains(version.trim())) {
            errores.add("Versión FHIR no admitida: " + version);
        }
    }

    private void validarContenido(String contenido, List<String> errores) {
        if (contenido == null || contenido.isBlank()) {
            errores.add("El contenido FHIR es obligatorio");
            return;
        }
        String json = contenido.trim();
        if (!json.startsWith("{") || !json.endsWith("}")) {
            errores.add("El contenido FHIR debe ser un objeto JSON");
            return;
        }
        Matcher matcher = TIPO_RECURSO.matcher(json);
        if (!matcher.find()) {
            errores.add("Falta el elemento resourceType");
            return;
        }
        String recurso = matcher.group(1);
        if (!RECURSOS_ADMITIDOS.contains(recurso)) {
            errores.add("Recurso FHIR no admitido: " + recurso);
            return;
        }
        validarElementosPorRecurso(recurso, json, errores);
    }

    private void validarElementosPorRecurso(String recurso, String json, List<String> errores) {
        switch (recurso) {
            case "Patient" -> validarPatient(json, errores);
            case "DiagnosticReport" -> validarDiagnosticReport(json, errores);
            case "Bundle" -> {
                if (!tieneValor(VALOR_ID, json)) {
                    errores.add("El recurso Bundle no informa id");
                }
                if (!tieneValor(VALOR_TEXTO, json)) {
                    errores.add("El recurso Bundle no informa type");
                }
            }
            default -> {
                if (!tieneValor(VALOR_ID, json) && !json.contains("\"identifier\"")) {
                    errores.add("El recurso " + recurso + " no informa id ni identifier");
                }
            }
        }
    }

    private void validarPatient(String json, List<String> errores) {
        if (!json.contains("\"identifier\"") && !json.contains("\"name\"")) {
            errores.add("El recurso Patient no informa identifier ni name");
            return;
        }
        if (json.contains("\"identifier\"") && !tieneValor(VALOR_TEXTO, json)) {
            errores.add("El recurso Patient no informa un valor de identifier");
        }
        if (json.contains("\"name\"") && !tieneValor(VALOR_TEXTO, json)) {
            errores.add("El recurso Patient no informa un valor de name");
        }
    }

    private void validarDiagnosticReport(String json, List<String> errores) {
        if (!tieneValor(VALOR_ID, json)) {
            errores.add("El recurso DiagnosticReport no informa id");
        }
        Matcher referencia = VALOR_REFERENCIA.matcher(json);
        if (!referencia.find()) {
            errores.add("El recurso DiagnosticReport no informa subject");
        }
    }

    private boolean tieneValor(Pattern patron, String json) {
        Matcher matcher = patron.matcher(json);
        while (matcher.find()) {
            if (!matcher.group(1).isBlank()) {
                return true;
            }
        }
        return false;
    }
}
