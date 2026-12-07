package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.EstadoSolicitud;
import es.sescam.cliente.model.HuecoAgendaDTO;
import es.sescam.cliente.model.SolicitudEstadoDTO;
import es.sescam.cliente.service.api.EstadoSolicitudesApiClient;
import es.sescam.cliente.soporte.EstadoSolicitudesApiClientDemo;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

class EstadoSolicitudesApiClientDemoTest {

    private final EstadoSolicitudesApiClient api =
            new EstadoSolicitudesApiClientDemo("http://localhost");
    private final Solicitante medico =
            new Solicitante("00000002B", RolSolicitante.DOCTOR);
    private final Solicitante administrador =
            new Solicitante("00000001A", RolSolicitante.ADMINISTRADOR);
    private final LocalDate lunes = LocalDate.of(2026, 11, 30);

    @Test
    void listaYDetallaSolicitudesDelMedico() {
        List<SolicitudEstadoDTO> solicitudes = api.listarMisSolicitudes(medico);

        assertEquals(3, solicitudes.size());
        assertEquals(101L, solicitudes.get(0).getSolicitudId());
        assertEquals(201L, api.obtenerDetalle(medico, 101L).getCitaId());
        assertEquals("http://localhost", api.getBaseUrl());
    }

    @Test
    void administradorActualizaElEstado() {
        SolicitudEstadoDTO actualizada = api.actualizarEstado(administrador, 101L,
                EstadoSolicitud.CANCELADA);
        assertEquals(EstadoSolicitud.CANCELADA, actualizada.getEstado());
        assertEquals(EstadoSolicitud.CANCELADA,
                api.obtenerDetalle(medico, 101L).getEstado());
    }

    @Test
    void consultaLaAgenda() {
        assertEquals(1, api.listarDisponibilidadAgenda(medico, lunes, lunes).size());
        assertEquals(2, api.listarDisponibilidadAgenda(medico, lunes, lunes.plusDays(1)).size());
        HuecoAgendaDTO hueco = api.listarDisponibilidadAgenda(medico, lunes, lunes).get(0);
        assertEquals(24, hueco.getSlotsTotales());
        assertThrows(ApiException.class,
                () -> api.listarDisponibilidadAgenda(medico, lunes.plusDays(1), lunes));
        assertThrows(ApiException.class,
                () -> api.listarDisponibilidadAgenda(medico, null, lunes));
    }

    @Test
    void validaRolesEIdentificacion() {
        assertThrows(ApiException.class, () -> api.listarMisSolicitudes(administrador));
        assertThrows(ApiException.class, () -> api.actualizarEstado(medico, 101L,
                EstadoSolicitud.CITADA));
        assertThrows(ApiException.class, () -> api.listarMisSolicitudes(null));
        Solicitante sinDni = new Solicitante("00000002B", RolSolicitante.DOCTOR) {
            @Override
            public String getDni() {
                return null;
            }
        };
        Solicitante dniBlanco = new Solicitante("00000002B", RolSolicitante.DOCTOR) {
            @Override
            public String getDni() {
                return " ";
            }
        };
        assertThrows(ApiException.class, () -> api.listarMisSolicitudes(sinDni));
        assertThrows(ApiException.class, () -> api.listarMisSolicitudes(dniBlanco));
    }

    @Test
    void validaIdentificadoresYEstado() {
        assertThrows(ApiException.class, () -> api.obtenerDetalle(medico, null));
        assertThrows(ApiException.class, () -> api.obtenerDetalle(medico, 999L));
        assertThrows(ApiException.class, () -> api.actualizarEstado(administrador, null,
                EstadoSolicitud.CITADA));
        assertThrows(ApiException.class, () -> api.actualizarEstado(administrador, 101L, null));
        assertThrows(ApiException.class, () -> api.actualizarEstado(administrador, 999L,
                EstadoSolicitud.CITADA));
        assertNull(api.obtenerDetalle(medico, 102L).getCitaId());
    }
}
