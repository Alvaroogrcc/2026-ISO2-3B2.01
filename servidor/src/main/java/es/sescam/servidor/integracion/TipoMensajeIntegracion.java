package es.sescam.servidor.integracion;

/**
 * Formatos de intercambio admitidos por la integración hospitalaria (CU-20).
 */
public enum TipoMensajeIntegracion {

    /** Mensaje clínico HL7 v2. */
    HL7,

    /** Recurso FHIR en representación JSON. */
    FHIR,

    /** Metadatos de una imagen DICOM. */
    DICOM
}
