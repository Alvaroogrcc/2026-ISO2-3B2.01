package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.integracion.stubs.notificaciones.ProveedorNotificacionesStub;

/**
 * Pruebas del proveedor de notificaciones simulado (CU-02).
 */
class ProveedorNotificacionesStubTest {

    private ProveedorNotificacionesStub proveedor;

    @BeforeEach
    void setUp() {
        proveedor = new ProveedorNotificacionesStub();
    }

    @Test
    void entregaNotificacionesConDestinatarioValido() {
        Notificacion notificacion = notificacion("paciente@example.invalid");

        assertTrue(proveedor.enviar(notificacion));
        assertEquals(1, proveedor.getEnviadas().size());
        assertEquals(notificacion, proveedor.getEnviadas().get(0));
    }

    @Test
    void rechazaNotificacionesNulasSinDestinatarioOFallidas() {
        assertFalse(proveedor.enviar(null));
        assertFalse(proveedor.enviar(notificacion(null)));

        proveedor.marcarDestinoFallido("paciente@example.invalid");
        assertFalse(proveedor.enviar(notificacion("paciente@example.invalid")));
        assertTrue(proveedor.getEnviadas().isEmpty());

        proveedor.limpiarDestinosFallidos();
        assertTrue(proveedor.enviar(notificacion("paciente@example.invalid")));
    }

    @Test
    void marcarDestinoNuloNoTieneEfecto() {
        proveedor.marcarDestinoFallido(null);

        assertTrue(proveedor.enviar(notificacion("paciente@example.invalid")));
    }

    @Test
    void getEnviadasDevuelveUnaCopia() {
        proveedor.enviar(notificacion("paciente@example.invalid"));

        proveedor.getEnviadas().clear();

        assertEquals(1, proveedor.getEnviadas().size());
    }

    private Notificacion notificacion(String destinatario) {
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario(destinatario);
        return notificacion;
    }
}
