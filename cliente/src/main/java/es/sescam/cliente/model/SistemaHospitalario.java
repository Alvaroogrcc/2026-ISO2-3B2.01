package es.sescam.cliente.model;

/**
 * Sistemas hospitalarios con los que se integra el cliente (CU-20).
 */
public enum SistemaHospitalario {

    /** Proveedor corporativo de identidad (Single Sign-On). */
    SSO,

    /** Historia clínica electrónica. */
    HCE,

    /** Sistema de gestión de pacientes y admisión. */
    ADMISION,

    /** Sistema de información radiológica y archivo de imágenes. */
    RIS_PACS,

    /** Gestión interna de los fallos de integración. */
    GESTION
}
