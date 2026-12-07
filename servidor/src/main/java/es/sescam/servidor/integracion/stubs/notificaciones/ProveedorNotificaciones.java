package es.sescam.servidor.integracion.stubs.notificaciones;

import es.sescam.servidor.model.Notificacion;

/**
 * Contrato de entrega de notificaciones a los pacientes (CU-02).
 * <p>
 * Abstrae el canal de salida (correo, SMS o push) para que el servicio no
 * dependa de una implementación concreta. En esta iteración se usa un stub sin
 * red.
 * </p>
 */
public interface ProveedorNotificaciones {

    /**
     * Intenta entregar una notificación.
     *
     * @param notificacion notificación a entregar
     * @return {@code true} si la entrega se ha realizado; {@code false} en caso contrario
     */
    boolean enviar(Notificacion notificacion);
}
