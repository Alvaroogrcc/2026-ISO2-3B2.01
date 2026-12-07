package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.EntradaHistorialPruebaDTO;
import es.sescam.cliente.model.EstadoSolicitud;
import es.sescam.cliente.view.contratos.HistorialPruebasView;
import es.sescam.cliente.soporte.HistorialPruebasViewImpl;

class HistorialPruebasViewImplTest {

    @Test
    void todasLasOperacionesSonSegurasSinInterfazGrafica() {
        HistorialPruebasView vista = new HistorialPruebasViewImpl();
        EntradaHistorialPruebaDTO entrada = new EntradaHistorialPruebaDTO(1L, 2L, 3L,
                "TAC", "TAC", Instant.parse("2026-11-01T08:00:00Z"),
                Instant.parse("2026-11-02T09:00:00Z"), EstadoSolicitud.INFORMADA,
                4L, "Resumen", "Contenido");

        assertDoesNotThrow(() -> vista.mostrarHistorial(List.of(entrada)));
        assertDoesNotThrow(() -> vista.mostrarDetalle(entrada));
        assertDoesNotThrow(() -> vista.mostrarMensaje("mensaje"));
        assertDoesNotThrow(() -> vista.mostrarConfirmacion("confirmacion"));
        assertDoesNotThrow(() -> vista.mostrarError("error"));
    }
}
