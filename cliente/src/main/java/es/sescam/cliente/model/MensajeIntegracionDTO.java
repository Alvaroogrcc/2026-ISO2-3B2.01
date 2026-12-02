package es.sescam.cliente.model;

import java.util.Objects;

/**
 * Mensaje que el cliente intercambia con un sistema hospitalario (CU-20).
 * <p>
 * El contenido es una representación textual del mensaje: segmentos HL7, un
 * recurso FHIR en JSON o los atributos DICOM necesarios para localizar una
 * imagen. La versión identifica el esquema oficial contra el que se valida.
 * </p>
 */
public class MensajeIntegracionDTO {

    private TipoMensajeIntegracion tipo;
    private String version;
    private String contenido;

    /**
     * Crea un mensaje de integración vacío.
     */
    public MensajeIntegracionDTO() {
    }

    /**
     * Crea un mensaje de integración con todos sus datos.
     *
     * @param tipo formato del mensaje
     * @param version versión del esquema oficial
     * @param contenido representación textual del mensaje
     */
    public MensajeIntegracionDTO(TipoMensajeIntegracion tipo, String version, String contenido) {
        this.tipo = Objects.requireNonNull(tipo, "tipo");
        this.version = version;
        this.contenido = contenido;
    }

    /**
     * Devuelve el formato del mensaje.
     *
     * @return tipo de mensaje
     */
    public TipoMensajeIntegracion getTipo() {
        return tipo;
    }

    /**
     * Establece el formato del mensaje.
     *
     * @param tipo tipo de mensaje
     */
    public void setTipo(TipoMensajeIntegracion tipo) {
        this.tipo = Objects.requireNonNull(tipo, "tipo");
    }

    /**
     * Devuelve la versión del esquema oficial.
     *
     * @return versión del esquema
     */
    public String getVersion() {
        return version;
    }

    /**
     * Establece la versión del esquema oficial.
     *
     * @param version versión del esquema
     */
    public void setVersion(String version) {
        this.version = version;
    }

    /**
     * Devuelve la representación textual del mensaje.
     *
     * @return contenido del mensaje
     */
    public String getContenido() {
        return contenido;
    }

    /**
     * Establece la representación textual del mensaje.
     *
     * @param contenido contenido del mensaje
     */
    public void setContenido(String contenido) {
        this.contenido = contenido;
    }
}
