package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.CanalNotificacion;
import es.sescam.cliente.model.EstadoNotificacion;
import es.sescam.cliente.model.NotificacionDTO;
import es.sescam.cliente.model.TipoNotificacion;
import es.sescam.cliente.service.api.NotificacionApiClient;
import es.sescam.cliente.soporte.NotificacionApiClientDemo;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

/**
 * Pruebas del contrato API de notificaciones (CU-02).
 */
class NotificacionApiClientDemoTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 29);

    private final Solicitante administrador =
            new Solicitante("12345678A", RolSolicitante.ADMINISTRADOR);
    private final Solicitante doctor = new Solicitante("12345678B", RolSolicitante.DOCTOR);
    private final Solicitante paciente = new Solicitante("00000001A", RolSolicitante.PACIENTE);

    @Test
    void devuelveLaUrlBaseConLaQueSeConstruyo() {
        NotificacionApiClient api = new NotificacionApiClientDemo("http://localhost:8080");

        assertEquals("http://localhost:8080", api.getBaseUrl());
    }

    @Test
    void exigeSolicitanteConDni() {
        NotificacionApiClient api = new NotificacionApiClientDemo("http://localhost");

        assertEquals(401, assertThrows(ApiException.class,
                () -> api.listarPorPaciente(null, 101L)).getError().getStatus());
        assertEquals(401, assertThrows(ApiException.class,
                () -> api.listarPorPaciente(new SolicitanteSinDni(null), 101L))
                .getError().getStatus());
        assertEquals(401, assertThrows(ApiException.class,
                () -> api.listarPorPaciente(new SolicitanteSinDni("   "), 101L))
                .getError().getStatus());
    }

    @Test
    void exigeElRolAdecuadoEnCadaOperacion() {
        NotificacionApiClient api = new NotificacionApiClientDemo("http://localhost");

        assertEquals(403, assertThrows(ApiException.class,
                () -> api.procesarRecordatorios(doctor, HOY)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.procesarRecordatorios(paciente, HOY)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.enviarPreparacion(administrador, 1L)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.enviarPreparacion(paciente, 1L)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.notificarInforme(administrador, 1L)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.notificarInforme(paciente, 1L)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.listarPorPaciente(doctor, 101L)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.reintentar(doctor, 3L)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.reintentarPendientes(paciente)).getError().getStatus());
    }

    @Test
    void validaLosParametrosObligatorios() {
        NotificacionApiClient api = new NotificacionApiClientDemo("http://localhost");

        assertEquals(400, assertThrows(ApiException.class,
                () -> api.procesarRecordatorios(administrador, null)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.enviarPreparacion(doctor, null)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.notificarInforme(doctor, null)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.listarPorPaciente(administrador, null)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.reintentar(administrador, null)).getError().getStatus());
    }

    @Test
    void listarPorPacienteDevuelveTresNotificacionesConUnaFallida() {
        NotificacionApiClient api = new NotificacionApiClientDemo("http://localhost");

        List<NotificacionDTO> notificaciones = api.listarPorPaciente(administrador, 101L);

        assertEquals(3, notificaciones.size());
        assertEquals(1, notificaciones.stream()
                .filter(notificacion -> notificacion.getEstado() == EstadoNotificacion.FALLIDA)
                .count());
        assertEquals(List.of(TipoNotificacion.RECORDATORIO_CITA,
                TipoNotificacion.PREPARACION_PRUEBA, TipoNotificacion.INFORME_DISPONIBLE),
                notificaciones.stream().map(NotificacionDTO::getTipo).toList());
        assertTrue(notificaciones.stream()
                .allMatch(notificacion -> notificacion.getCanal() == CanalNotificacion.EMAIL));
        assertEquals(3, api.listarPorPaciente(paciente, 101L).size());
        assertTrue(api.listarPorPaciente(administrador, 999L).isEmpty());
    }

    @Test
    void procesarRecordatoriosDevuelveUnaNotificacionEnviadaYLaAnadeAlHistorico() {
        NotificacionApiClient api = new NotificacionApiClientDemo("http://localhost");

        List<NotificacionDTO> procesadas = api.procesarRecordatorios(administrador, HOY);

        assertEquals(1, procesadas.size());
        NotificacionDTO notificacion = procesadas.get(0);
        assertEquals(TipoNotificacion.RECORDATORIO_CITA, notificacion.getTipo());
        assertEquals(EstadoNotificacion.ENVIADA, notificacion.getEstado());
        assertNotNull(notificacion.getFechaEnvio());
        assertEquals(4, api.listarPorPaciente(administrador, 101L).size());
    }

    @Test
    void enviarPreparacionYNotificarInformeGeneranLaNotificacion() {
        NotificacionApiClient api = new NotificacionApiClientDemo("http://localhost");

        NotificacionDTO preparacion = api.enviarPreparacion(doctor, 7L);
        NotificacionDTO informe = api.notificarInforme(doctor, 8L);

        assertEquals(TipoNotificacion.PREPARACION_PRUEBA, preparacion.getTipo());
        assertEquals(7L, preparacion.getReferenciaId());
        assertEquals(EstadoNotificacion.ENVIADA, preparacion.getEstado());
        assertEquals(TipoNotificacion.INFORME_DISPONIBLE, informe.getTipo());
        assertEquals(8L, informe.getReferenciaId());
        assertEquals(5, api.listarPorPaciente(administrador, 101L).size());
    }

    @Test
    void reintentarReenviaLaNotificacionFallida() {
        NotificacionApiClient api = new NotificacionApiClientDemo("http://localhost");

        NotificacionDTO resultado = api.reintentar(administrador, 3L);

        assertEquals(EstadoNotificacion.ENVIADA, resultado.getEstado());
        assertEquals(2, resultado.getIntentos());
        assertNull(resultado.getError());
        assertNotNull(resultado.getFechaEnvio());
    }

    @Test
    void reintentarRechazaNotificacionesNoFallidasOAgotadasYNoEncontradas() {
        NotificacionApiClient api = new NotificacionApiClientDemo("http://localhost");
        NotificacionDTO agotada = api.listarPorPaciente(administrador, 101L).get(2);
        agotada.setIntentos(3);

        assertEquals(400, assertThrows(ApiException.class,
                () -> api.reintentar(administrador, 1L)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.reintentar(administrador, 3L)).getError().getStatus());
        assertEquals(404, assertThrows(ApiException.class,
                () -> api.reintentar(administrador, 999L)).getError().getStatus());
    }

    @Test
    void reintentarPendientesReenviaSoloLasQuePuedenYDevuelveElNumero() {
        NotificacionApiClient api = new NotificacionApiClientDemo("http://localhost");

        assertEquals(1, api.reintentarPendientes(administrador));
        assertEquals(0, api.reintentarPendientes(administrador));
        assertTrue(api.listarPorPaciente(administrador, 101L).stream()
                .allMatch(notificacion -> notificacion.getEstado() == EstadoNotificacion.ENVIADA));
    }

    @Test
    void reintentarPendientesIgnoraLasNotificacionesAgotadas() {
        NotificacionApiClient api = new NotificacionApiClientDemo("http://localhost");
        NotificacionDTO agotada = api.listarPorPaciente(administrador, 101L).get(2);
        agotada.setIntentos(3);

        assertEquals(0, api.reintentarPendientes(administrador));
        assertEquals(EstadoNotificacion.FALLIDA, agotada.getEstado());
        assertEquals(3, agotada.getIntentos());
    }

    @Test
    void elDtoDeDemostracionConservaSusFechasYDestinatario() {
        NotificacionApiClient api = new NotificacionApiClientDemo("http://localhost");

        NotificacionDTO fallida = api.listarPorPaciente(administrador, 101L).get(2);

        assertNotNull(fallida.getFechaCreacion());
        assertNull(fallida.getFechaEnvio());
        assertEquals("No se pudo entregar la notificación", fallida.getError());
        assertEquals("paciente.demo@example.invalid", fallida.getDestinatario());
    }

    /**
     * Doble de {@link Solicitante} que permite simular un DNI nulo o en blanco.
     */
    private static final class SolicitanteSinDni extends Solicitante {

        private final String dni;

        private SolicitanteSinDni(String dni) {
            super("00000000T", RolSolicitante.ADMINISTRADOR);
            this.dni = dni;
        }

        @Override
        public String getDni() {
            return dni;
        }
    }
}
