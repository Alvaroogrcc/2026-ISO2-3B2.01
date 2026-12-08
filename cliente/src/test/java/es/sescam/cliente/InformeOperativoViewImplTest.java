package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.InformeOperativoDTO;
import es.sescam.cliente.view.contratos.InformeOperativoView;
import es.sescam.cliente.soporte.InformeOperativoViewImpl;

class InformeOperativoViewImplTest {

    @Test
    void todasLasOperacionesSonSegurasSinInterfazGrafica() {
        InformeOperativoView vista = new InformeOperativoViewImpl();

        assertDoesNotThrow(() -> vista.mostrarInforme(new InformeOperativoDTO()));
        assertDoesNotThrow(() -> vista.mostrarCsv("csv"));
        assertDoesNotThrow(() -> vista.mostrarMensaje("mensaje"));
        assertDoesNotThrow(() -> vista.mostrarConfirmacion("confirmacion"));
        assertDoesNotThrow(() -> vista.mostrarError("error"));
    }
}
