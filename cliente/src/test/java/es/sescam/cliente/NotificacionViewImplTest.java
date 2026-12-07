package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.NotificacionDTO;
import es.sescam.cliente.view.contratos.NotificacionView;
import es.sescam.cliente.soporte.NotificacionViewImpl;

/**
 * Pruebas de la vista de notificaciones sin interfaz gráfica (CU-02).
 */
class NotificacionViewImplTest {

    @Test
    void todosLosMetodosDeLaVistaSeEjecutanSinExcepcion() {
        NotificacionView vista = new NotificacionViewImpl();
        NotificacionDTO notificacion = new NotificacionDTO();

        assertDoesNotThrow(() -> vista.mostrarNotificaciones(List.of(notificacion)));
        assertDoesNotThrow(() -> vista.mostrarNotificaciones(List.of()));
        assertDoesNotThrow(() -> vista.mostrarNotificacion(notificacion));
        assertDoesNotThrow(() -> vista.mostrarNotificacion(null));
        assertDoesNotThrow(() -> vista.mostrarMensaje("Mensaje"));
        assertDoesNotThrow(() -> vista.mostrarConfirmacion("Confirmación"));
        assertDoesNotThrow(() -> vista.mostrarError("Error"));
    }
}
