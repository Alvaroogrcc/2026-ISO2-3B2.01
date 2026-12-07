package es.sescam.servidor.integracion;

/**
 * Acción que puede repetirse cuando falla una operación de integración (CU-20).
 */
@FunctionalInterface
public interface OperacionReintentable {

    /**
     * Ejecuta la operación.
     */
    void ejecutar();
}
