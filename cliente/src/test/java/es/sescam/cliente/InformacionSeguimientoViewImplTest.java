package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.InformacionSeguimientoDTO;
import es.sescam.cliente.view.contratos.InformacionSeguimientoView;
import es.sescam.cliente.soporte.InformacionSeguimientoViewImpl;

/**
 * Pruebas de la vista de información de seguimiento sin interfaz gráfica
 * (CU-05).
 */
class InformacionSeguimientoViewImplTest {

    @Test
    void todosLosMetodosDeLaVistaSeEjecutanSinExcepcion() {
        InformacionSeguimientoView vista = new InformacionSeguimientoViewImpl();
        InformacionSeguimientoDTO seguimiento = new InformacionSeguimientoDTO();

        assertDoesNotThrow(
                () -> vista.mostrarInformacionSeguimientos(List.of(seguimiento)));
        assertDoesNotThrow(() -> vista.mostrarInformacionSeguimientos(List.of()));
        assertDoesNotThrow(() -> vista.mostrarInformacionSeguimiento(seguimiento));
        assertDoesNotThrow(() -> vista.mostrarInformacionSeguimiento(null));
        assertDoesNotThrow(() -> vista.mostrarMensaje("Mensaje"));
        assertDoesNotThrow(() -> vista.mostrarConfirmacion("Confirmación"));
        assertDoesNotThrow(() -> vista.mostrarError("Error"));
    }
}
