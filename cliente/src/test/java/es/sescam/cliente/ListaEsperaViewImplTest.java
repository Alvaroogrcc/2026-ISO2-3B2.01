package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.ListaEsperaDTO;
import es.sescam.cliente.view.contratos.ListaEsperaView;
import es.sescam.cliente.soporte.ListaEsperaViewImpl;

/**
 * Pruebas de la vista de listas de espera sin interfaz gráfica (CU-15).
 */
class ListaEsperaViewImplTest {

    @Test
    void todosLosMetodosDeLaVistaSeEjecutanSinExcepcion() {
        ListaEsperaView vista = new ListaEsperaViewImpl();
        ListaEsperaDTO entrada = new ListaEsperaDTO();

        assertDoesNotThrow(() -> vista.mostrarListaEspera(List.of(entrada)));
        assertDoesNotThrow(() -> vista.mostrarListaEspera(List.of()));
        assertDoesNotThrow(() -> vista.mostrarEntrada(entrada));
        assertDoesNotThrow(() -> vista.mostrarEntrada(null));
        assertDoesNotThrow(() -> vista.mostrarHueco(Optional.of(LocalTime.of(9, 0))));
        assertDoesNotThrow(() -> vista.mostrarHueco(Optional.empty()));
        assertDoesNotThrow(() -> vista.mostrarMensaje("Mensaje"));
        assertDoesNotThrow(() -> vista.mostrarConfirmacion("Confirmación"));
        assertDoesNotThrow(() -> vista.mostrarError("Error"));
    }
}
