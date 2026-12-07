package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.controller.NotificacionController;
import es.sescam.cliente.controller.NotificacionControllerImpl;
import es.sescam.cliente.model.NotificacionDTO;
import es.sescam.cliente.service.api.NotificacionApiClient;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.NotificacionView;

/**
 * Pruebas del controlador de presentación de notificaciones (CU-02).
 */
class NotificacionControllerTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 29);

    private final Solicitante administrador =
            new Solicitante("12345678A", RolSolicitante.ADMINISTRADOR);

    @Test
    void procesarRecordatoriosDelegaYConfirmaElNumeroProcesado() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        NotificacionController controlador = new NotificacionControllerImpl(api, vista);

        controlador.procesarRecordatorios(administrador, HOY);

        assertEquals(HOY, api.ultimaFecha);
        assertEquals(1, vista.ultimasNotificaciones.size());
        assertSame(api.notificacion, vista.ultimasNotificaciones.get(0));
        assertEquals("Recordatorios procesados: 1", vista.ultimaConfirmacion);
        assertNull(vista.ultimoError);
    }

    @Test
    void enviarPreparacionDelegaYMuestraLaNotificacion() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        NotificacionController controlador = new NotificacionControllerImpl(api, vista);

        controlador.enviarPreparacion(administrador, 5L);

        assertEquals(5L, api.ultimoId);
        assertSame(api.notificacion, vista.ultimaNotificacion);
        assertEquals("Preparación previa enviada correctamente", vista.ultimaConfirmacion);
    }

    @Test
    void notificarInformeDelegaYMuestraLaNotificacion() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        NotificacionController controlador = new NotificacionControllerImpl(api, vista);

        controlador.notificarInforme(administrador, 6L);

        assertEquals(6L, api.ultimoId);
        assertSame(api.notificacion, vista.ultimaNotificacion);
        assertEquals("Aviso de informe disponible enviado correctamente",
                vista.ultimaConfirmacion);
    }

    @Test
    void listarPorPacienteDelegaYEntregaLaListaALaVista() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        NotificacionController controlador = new NotificacionControllerImpl(api, vista);

        controlador.listarPorPaciente(administrador, 7L);

        assertEquals(7L, api.ultimoId);
        assertEquals(1, vista.ultimasNotificaciones.size());
        assertEquals("Notificaciones del paciente: 1", vista.ultimoMensaje);
    }

    @Test
    void reintentarDelegaYMuestraLaNotificacion() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        NotificacionController controlador = new NotificacionControllerImpl(api, vista);

        controlador.reintentar(administrador, 8L);

        assertEquals(8L, api.ultimoId);
        assertSame(api.notificacion, vista.ultimaNotificacion);
        assertEquals("Notificación reenviada correctamente", vista.ultimaConfirmacion);
    }

    @Test
    void reintentarPendientesDelegaYMuestraElNumeroReenviado() {
        ApiEspia api = new ApiEspia();
        api.reenviadas = 2;
        VistaEspia vista = new VistaEspia();
        NotificacionController controlador = new NotificacionControllerImpl(api, vista);

        controlador.reintentarPendientes(administrador);

        assertEquals("Notificaciones reenviadas: 2", vista.ultimoMensaje);
        assertEquals("Reintento de notificaciones completado", vista.ultimaConfirmacion);
    }

    @Test
    void capturaLosErroresDeTodasLasOperaciones() {
        ApiEspia api = new ApiEspia();
        api.error = new ApiException(new ApiError("FORBIDDEN",
                "Solo el personal administrativo puede gestionar notificaciones", 403));
        VistaEspia vista = new VistaEspia();
        NotificacionController controlador = new NotificacionControllerImpl(api, vista);

        controlador.procesarRecordatorios(administrador, HOY);
        assertEquals("Solo el personal administrativo puede gestionar notificaciones",
                vista.ultimoError);
        assertNull(vista.ultimaConfirmacion);
        assertTrue(vista.ultimasNotificaciones.isEmpty());

        controlador.enviarPreparacion(administrador, 1L);
        assertEquals("Solo el personal administrativo puede gestionar notificaciones",
                vista.ultimoError);
        assertNull(vista.ultimaNotificacion);

        controlador.notificarInforme(administrador, 1L);
        assertEquals("Solo el personal administrativo puede gestionar notificaciones",
                vista.ultimoError);

        controlador.listarPorPaciente(administrador, 1L);
        assertEquals("Solo el personal administrativo puede gestionar notificaciones",
                vista.ultimoError);
        assertTrue(vista.ultimasNotificaciones.isEmpty());

        controlador.reintentar(administrador, 1L);
        assertEquals("Solo el personal administrativo puede gestionar notificaciones",
                vista.ultimoError);

        controlador.reintentarPendientes(administrador);
        assertEquals("Solo el personal administrativo puede gestionar notificaciones",
                vista.ultimoError);
    }

    @Test
    void elConstructorRechazaDependenciasNulas() {
        VistaEspia vista = new VistaEspia();

        assertThrows(NullPointerException.class,
                () -> new NotificacionControllerImpl(null, vista));
        assertThrows(NullPointerException.class,
                () -> new NotificacionControllerImpl(new ApiEspia(), null));
    }

    /**
     * Doble de la API que registra las llamadas y permite inyectar un error.
     */
    private static final class ApiEspia implements NotificacionApiClient {

        private final NotificacionDTO notificacion = new NotificacionDTO(1L, 10L, null, null,
                "destino", "asunto", "mensaje", null, null, null, 1, 2L, null);
        private Long ultimoId;
        private LocalDate ultimaFecha;
        private int reenviadas = 1;
        private ApiException error;

        @Override
        public String getBaseUrl() {
            return "http://localhost";
        }

        @Override
        public List<NotificacionDTO> procesarRecordatorios(Solicitante solicitante,
                                                           LocalDate hoy) {
            comprobarError();
            ultimaFecha = hoy;
            return new ArrayList<>(List.of(notificacion));
        }

        @Override
        public NotificacionDTO enviarPreparacion(Solicitante solicitante, Long solicitudId) {
            comprobarError();
            ultimoId = solicitudId;
            return notificacion;
        }

        @Override
        public NotificacionDTO notificarInforme(Solicitante solicitante, Long informeId) {
            comprobarError();
            ultimoId = informeId;
            return notificacion;
        }

        @Override
        public List<NotificacionDTO> listarPorPaciente(Solicitante solicitante, Long pacienteId) {
            comprobarError();
            ultimoId = pacienteId;
            return new ArrayList<>(List.of(notificacion));
        }

        @Override
        public NotificacionDTO reintentar(Solicitante solicitante, Long id) {
            comprobarError();
            ultimoId = id;
            return notificacion;
        }

        @Override
        public int reintentarPendientes(Solicitante solicitante) {
            comprobarError();
            return reenviadas;
        }

        private void comprobarError() {
            if (error != null) {
                throw error;
            }
        }
    }

    /**
     * Doble de la vista que captura lo que el controlador le comunica.
     */
    private static final class VistaEspia implements NotificacionView {

        private List<NotificacionDTO> ultimasNotificaciones = new ArrayList<>();
        private NotificacionDTO ultimaNotificacion;
        private String ultimoMensaje;
        private String ultimaConfirmacion;
        private String ultimoError;

        @Override
        public void mostrarNotificaciones(List<NotificacionDTO> notificaciones) {
            ultimasNotificaciones = new ArrayList<>(notificaciones);
        }

        @Override
        public void mostrarNotificacion(NotificacionDTO notificacion) {
            ultimaNotificacion = notificacion;
        }

        @Override
        public void mostrarMensaje(String mensaje) {
            ultimoMensaje = mensaje;
        }

        @Override
        public void mostrarConfirmacion(String mensaje) {
            ultimaConfirmacion = mensaje;
        }

        @Override
        public void mostrarError(String mensaje) {
            ultimoError = mensaje;
        }
    }
}
