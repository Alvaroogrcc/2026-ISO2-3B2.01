package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.HuecoAgendaDTO;
import es.sescam.cliente.model.SolicitudEstadoDTO;
import es.sescam.cliente.view.contratos.EstadoSolicitudesView;
import es.sescam.cliente.soporte.EstadoSolicitudesViewImpl;

class EstadoSolicitudesViewImplTest {

    @Test
    void todasLasOperacionesSonSegurasSinInterfazGrafica() {
        EstadoSolicitudesView vista = new EstadoSolicitudesViewImpl();
        SolicitudEstadoDTO solicitud = new SolicitudEstadoDTO();
        HuecoAgendaDTO hueco = new HuecoAgendaDTO(LocalDate.of(2026, 11, 30),
                LocalTime.of(8, 0), LocalTime.of(14, 0), 24, 2, 22,
                List.of(LocalTime.of(8, 30)));

        assertDoesNotThrow(() -> vista.mostrarSolicitudes(List.of(solicitud)));
        assertDoesNotThrow(() -> vista.mostrarDetalle(solicitud));
        assertDoesNotThrow(() -> vista.mostrarDisponibilidad(List.of(hueco)));
        assertDoesNotThrow(() -> vista.mostrarMensaje("mensaje"));
        assertDoesNotThrow(() -> vista.mostrarConfirmacion("confirmacion"));
        assertDoesNotThrow(() -> vista.mostrarError("error"));
    }
}
