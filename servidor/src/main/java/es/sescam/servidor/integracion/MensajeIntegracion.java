package es.sescam.servidor.integracion;

import java.util.Objects;

/**
 * Mensaje que se va a intercambiar con un sistema hospitalario (CU-20).
 * <p>
 * El contenido es una representación textual del mensaje: segmentos HL7, un
 * recurso FHIR en JSON o los atributos DICOM necesarios para localizar una
 * imagen. La versión identifica el esquema oficial contra el que se valida.
 * </p>
 *
 * @param tipo formato del mensaje; no puede ser {@code null}
 * @param version versión del esquema oficial; puede ser {@code null} para que el
 *        validador informe del error
 * @param contenido representación textual del mensaje; puede ser {@code null}
 *        para que el validador informe del error
 */
public record MensajeIntegracion(TipoMensajeIntegracion tipo, String version, String contenido) {

    /**
     * Crea el mensaje validando el tipo.
     *
     * @param tipo formato del mensaje
     * @param version versión del esquema oficial
     * @param contenido representación textual del mensaje
     */
    public MensajeIntegracion {
        Objects.requireNonNull(tipo, "tipo");
    }
}
