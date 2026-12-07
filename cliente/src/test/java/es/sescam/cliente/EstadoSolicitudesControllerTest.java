package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.controller.EstadoSolicitudesController;
import es.sescam.cliente.controller.EstadoSolicitudesControllerImpl;
import es.sescam.cliente.model.EstadoSolicitud;
import es.sescam.cliente.model.HuecoAgendaDTO;
import es.sescam.cliente.model.SolicitudEstadoDTO;
import es.sescam.cliente.service.api.EstadoSolicitudesApiClient;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.EstadoSolicitudesView;

class EstadoSolicitudesControllerTest {

    private final Solicitante medico =
            new Solicitante("00000002B", RolSolicitante.DOCTOR);
    private final SolicitudEstadoDTO solicitud = new SolicitudEstadoDTO();
    private final HuecoAgendaDTO hueco = new HuecoAgendaDTO();

    @Test
    void consultaYDelegaEnLaVista() {
        VistaEspia vista = new VistaEspia();
        EstadoSolicitudesController controlador =
                new EstadoSolicitudesControllerImpl(new ApiEspia(false), vista);

        controlador.consultarMisSolicitudes(medico);
        controlador.consultarDetalle(medico, 1L);
        controlador.consultarDisponibilidad(medico, LocalDate.of(2026, 11, 30),
                LocalDate.of(2026, 12, 1));
        controlador.actualizarEstado(medico, 1L, EstadoSolicitud.CITADA);

        assertEquals(1, vista.solicitudes.size());
        assertSame(solicitud, vista.detalle);
        assertEquals(1, vista.disponibilidad.size());
        assertEquals(1, vista.confirmaciones.size());
    }

    @Test
    void muestraErroresDeLaApi() {
        VistaEspia vista = new VistaEspia();
        EstadoSolicitudesController controlador =
                new EstadoSolicitudesControllerImpl(new ApiEspia(true), vista);

        controlador.consultarMisSolicitudes(medico);
        controlador.consultarDetalle(medico, 1L);
        controlador.consultarDisponibilidad(medico, LocalDate.now(), LocalDate.now());
        controlador.actualizarEstado(medico, 1L, EstadoSolicitud.CITADA);

        assertEquals(4, vista.errores.size());
    }

    @Test
    void delegaLasOperacionesDePresentacion() {
        VistaEspia vista = new VistaEspia();
        EstadoSolicitudesController controlador =
                new EstadoSolicitudesControllerImpl(new ApiEspia(false), vista);

        controlador.mostrarSolicitudes(List.of(solicitud));
        controlador.mostrarDetalle(solicitud);
        controlador.mostrarDisponibilidad(List.of(hueco));
        controlador.mostrarMensaje("mensaje");
        controlador.mostrarConfirmacion("confirmacion");
        controlador.mostrarError("error");

        assertEquals(1, vista.solicitudes.size());
        assertSame(solicitud, vista.detalle);
        assertEquals(1, vista.disponibilidad.size());
        assertEquals("mensaje", vista.mensajes.get(0));
        assertEquals("confirmacion", vista.confirmaciones.get(0));
        assertEquals("error", vista.errores.get(0));
    }

    @Test
    void exigeApiYVistaNoNulas() {
        assertThrows(NullPointerException.class,
                () -> new EstadoSolicitudesControllerImpl(null, new VistaEspia()));
        assertThrows(NullPointerException.class,
                () -> new EstadoSolicitudesControllerImpl(new ApiEspia(false), null));
    }

    private final class ApiEspia implements EstadoSolicitudesApiClient {

        private final boolean fallar;

        private ApiEspia(boolean fallar) {
            this.fallar = fallar;
        }

        @Override
        public String getBaseUrl() {
            return "http://localhost";
        }

        @Override
        public List<SolicitudEstadoDTO> listarMisSolicitudes(Solicitante solicitante) {
            if (fallar) {
                throw new ApiException(new ApiError("FORBIDDEN", "Sin permiso", 403));
            }
            return List.of(solicitud);
        }

        @Override
        public SolicitudEstadoDTO obtenerDetalle(Solicitante solicitante, Long solicitudId) {
            if (fallar) {
                throw new ApiException(new ApiError("NOT_FOUND", "No existe", 404));
            }
            return solicitud;
        }

        @Override
        public List<HuecoAgendaDTO> listarDisponibilidadAgenda(Solicitante solicitante,
                                                               LocalDate desde,
                                                               LocalDate hasta) {
            if (fallar) {
                throw new ApiException(new ApiError("INVALID", "Periodo inválido", 400));
            }
            return List.of(hueco);
        }

        @Override
        public SolicitudEstadoDTO actualizarEstado(Solicitante solicitante, Long solicitudId,
                                                   EstadoSolicitud nuevoEstado) {
            if (fallar) {
                throw new ApiException(new ApiError("FORBIDDEN", "Sin permiso", 403));
            }
            return solicitud;
        }
    }

    private static final class VistaEspia implements EstadoSolicitudesView {

        private List<SolicitudEstadoDTO> solicitudes = new ArrayList<>();
        private SolicitudEstadoDTO detalle;
        private List<HuecoAgendaDTO> disponibilidad = new ArrayList<>();
        private final List<String> mensajes = new ArrayList<>();
        private final List<String> confirmaciones = new ArrayList<>();
        private final List<String> errores = new ArrayList<>();

        @Override
        public void mostrarSolicitudes(List<SolicitudEstadoDTO> solicitudes) {
            this.solicitudes = new ArrayList<>(solicitudes);
        }

        @Override
        public void mostrarDetalle(SolicitudEstadoDTO solicitud) {
            this.detalle = solicitud;
        }

        @Override
        public void mostrarDisponibilidad(List<HuecoAgendaDTO> disponibilidad) {
            this.disponibilidad = new ArrayList<>(disponibilidad);
        }

        @Override
        public void mostrarMensaje(String mensaje) {
            mensajes.add(mensaje);
        }

        @Override
        public void mostrarConfirmacion(String mensaje) {
            confirmaciones.add(mensaje);
        }

        @Override
        public void mostrarError(String mensaje) {
            errores.add(mensaje);
        }
    }
}
