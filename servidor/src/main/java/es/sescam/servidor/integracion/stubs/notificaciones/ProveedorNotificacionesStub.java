package es.sescam.servidor.integracion.stubs.notificaciones;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import es.sescam.servidor.model.Notificacion;

/**
 * Proveedor de notificaciones simulado, sin acceso a red (CU-02).
 * <p>
 * Registra las notificaciones entregadas y permite marcar destinatarios como
 * fallidos para probar los reintentos.
 * </p>
 */
public class ProveedorNotificacionesStub implements ProveedorNotificaciones {

    private final List<Notificacion> enviadas = Collections.synchronizedList(new ArrayList<>());
    private final Set<String> destinosFallidos = Collections.synchronizedSet(new HashSet<>());

    /**
     * Crea un proveedor simulado sin destinos fallidos.
     */
    public ProveedorNotificacionesStub() {
    }

    @Override
    public boolean enviar(Notificacion notificacion) {
        if (notificacion == null || notificacion.getDestinatario() == null) {
            return false;
        }
        if (destinosFallidos.contains(notificacion.getDestinatario())) {
            return false;
        }
        enviadas.add(notificacion);
        return true;
    }

    /**
     * Marca un destinatario para que sus envíos fallen.
     *
     * @param destinatario dirección o número de destino
     */
    public void marcarDestinoFallido(String destinatario) {
        if (destinatario != null) {
            destinosFallidos.add(destinatario);
        }
    }

    /**
     * Deja de simular fallos para todos los destinatarios.
     */
    public void limpiarDestinosFallidos() {
        destinosFallidos.clear();
    }

    /**
     * Devuelve las notificaciones entregadas correctamente.
     *
     * @return copia de las notificaciones enviadas
     */
    public List<Notificacion> getEnviadas() {
        synchronized (enviadas) {
            return new ArrayList<>(enviadas);
        }
    }
}
