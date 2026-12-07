package es.sescam.servidor.integracion;

/**
 * Motivo por el que se rechaza una operación de integración hospitalaria
 * (RNF-SEG-03, CU-20).
 */
public enum MotivoRechazoIntegracion {

    /** No se ha informado ningún token SSO. */
    TOKEN_AUSENTE,

    /** El token SSO ha superado su fecha de caducidad. */
    TOKEN_CADUCADO,

    /** El token SSO ya no está registrado en el proveedor de identidad. */
    TOKEN_REVOCADO,

    /** El usuario autenticado está dado de baja. */
    USUARIO_INACTIVO,

    /** El proveedor de identidad no reconoce el token. */
    NO_AUTENTICADO,

    /** El usuario no posee ninguno de los roles autorizados. */
    SIN_PERMISO
}
