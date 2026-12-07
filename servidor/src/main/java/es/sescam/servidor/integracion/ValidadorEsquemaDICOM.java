package es.sescam.servidor.integracion;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Validador estructural de metadatos DICOM (RNF-FUN-02, CU-20).
 * <p>
 * Comprueba la edición del estándar y los atributos que identifican el estudio,
 * la serie y la imagen. El contenido se expresa como pares
 * {@code atributo=valor} separados por punto y coma, que es el contrato
 * simulado del RIS/PACS en esta iteración. La validación contra el diccionario
 * DICOM completo se conectará con el PACS real.
 * </p>
 */
public class ValidadorEsquemaDICOM implements ValidadorEsquemaIntegracion {

    private static final Set<String> VERSIONES_ADMITIDAS = Set.of("2024e", "2023e");
    private static final List<String> ATRIBUTOS_OBLIGATORIOS = List.of("StudyInstanceUID",
            "SeriesInstanceUID", "SOPInstanceUID", "Modality");

    @Override
    public ResultadoValidacion validar(MensajeIntegracion mensaje) {
        if (mensaje == null) {
            return ResultadoValidacion.incorrecto("El mensaje DICOM es obligatorio");
        }
        if (mensaje.tipo() != TipoMensajeIntegracion.DICOM) {
            return ResultadoValidacion.incorrecto("El mensaje no es de tipo DICOM");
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
            errores.add("La edición DICOM es obligatoria");
        } else if (!VERSIONES_ADMITIDAS.contains(version.trim())) {
            errores.add("Edición DICOM no admitida: " + version);
        }
    }

    private void validarContenido(String contenido, List<String> errores) {
        if (contenido == null || contenido.isBlank()) {
            errores.add("El contenido DICOM es obligatorio");
            return;
        }
        Map<String, String> atributos = new LinkedHashMap<>();
        for (String par : contenido.split(";")) {
            int separador = par.indexOf('=');
            if (separador > 0) {
                atributos.put(par.substring(0, separador).trim(), par.substring(separador + 1).trim());
            }
        }
        for (String atributo : ATRIBUTOS_OBLIGATORIOS) {
            String valor = atributos.get(atributo);
            if (valor == null || valor.isBlank()) {
                errores.add("Falta el atributo DICOM " + atributo);
            }
        }
    }
}
