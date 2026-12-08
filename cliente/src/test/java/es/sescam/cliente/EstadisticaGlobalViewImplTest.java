package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.EstadisticasGlobalesDTO;
import es.sescam.cliente.view.contratos.EstadisticaGlobalView;
import es.sescam.cliente.soporte.EstadisticaGlobalViewImpl;

class EstadisticaGlobalViewImplTest {

    @Test
    void todasLasOperacionesSonSegurasSinInterfazGrafica() {
        EstadisticaGlobalView vista = new EstadisticaGlobalViewImpl();

        assertDoesNotThrow(() -> vista.mostrarEstadisticas(new EstadisticasGlobalesDTO()));
        assertDoesNotThrow(() -> vista.mostrarCsv("csv"));
        assertDoesNotThrow(() -> vista.mostrarMensaje("mensaje"));
        assertDoesNotThrow(() -> vista.mostrarConfirmacion("confirmacion"));
        assertDoesNotThrow(() -> vista.mostrarError("error"));
    }
}
