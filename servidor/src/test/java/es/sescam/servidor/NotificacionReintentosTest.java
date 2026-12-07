package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.CanalNotificacion;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.EstadoNotificacion;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.repository.CitaRepository;
import es.sescam.servidor.service.NotificacionServiceImpl;

/**
 * Pruebas de los métodos de reintento de
 * {@link NotificacionServiceImpl} y verificación del constructor (CU-02).
 */
class NotificacionReintentosTest extends NotificacionServiceTestBase {

    @Test
    void reintentarUnaNotificacionFallidaLaReenviaYAudita() {
        Notificacion fallida = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 1));

        Notificacion resultado = servicio.reintentar(administrativo, fallida.getId());

        assertSame(fallida, resultado);
        assertEquals(EstadoNotificacion.ENVIADA, resultado.getEstado());
        assertEquals(2, resultado.getIntentos());
        assertNotNull(resultado.getFechaEnvio());
        assertNull(resultado.getError());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("REINTENTO")));
    }

    @Test
    void reintentarMantieneElFalloSiElProveedorVuelveAFallar() {
        Notificacion fallida = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 1));
        proveedor.marcarDestinoFallido(fallida.getDestinatario());

        Notificacion resultado = servicio.reintentar(administrativo, fallida.getId());

        assertEquals(EstadoNotificacion.FALLIDA, resultado.getEstado());
        assertEquals(2, resultado.getIntentos());
        assertNotNull(resultado.getError());
    }

    @Test
    void reintentarRechazaNotificacionesNoFallidasAgotadasONulas() {
        Notificacion enviada = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.ENVIADA, 1));
        Notificacion agotada = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 3));
        Notificacion nula = new Notificacion();
        nula.setEstado(null);
        Notificacion sinEstado = notificacionRepository.save(nula);

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reintentar(administrativo, enviada.getId()));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reintentar(administrativo, agotada.getId()));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reintentar(administrativo, sinEstado.getId()));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reintentar(administrativo, null));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.reintentar(administrativo, 999L));
    }

    @Test
    void reintentarRequiereRolAdministrativo() {
        Notificacion fallida = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 1));

        assertThrows(AccesoDenegado.class,
                () -> servicio.reintentar(medico, fallida.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.reintentar(null, fallida.getId()));
    }

    @Test
    void reintentarFallaSinPoliticaActiva() {
        Notificacion fallida = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 1));
        desactivarPoliticas();

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.reintentar(administrativo, fallida.getId()));
    }

    @Test
    void reintentarTrataElMaximoDeIntentosNuloComoUno() {
        configurarPolitica(1, CanalNotificacion.EMAIL, null, true);
        Notificacion fallida = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 0));

        assertEquals(EstadoNotificacion.ENVIADA,
                servicio.reintentar(administrativo, fallida.getId()).getEstado());
        Notificacion otra = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 1));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reintentar(administrativo, otra.getId()));
    }

    @Test
    void reintentarPendientesReenviaSoloLasQueNoHanAgotadoLosIntentos() {
        Notificacion reenviable = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 1));
        Notificacion agotada = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 3));
        Notificacion enviada = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.ENVIADA, 1));

        int reenviadas = servicio.reintentarPendientes(administrativo);

        assertEquals(1, reenviadas);
        assertEquals(EstadoNotificacion.ENVIADA, reenviable.getEstado());
        assertEquals(2, reenviable.getIntentos());
        assertEquals(EstadoNotificacion.FALLIDA, agotada.getEstado());
        assertEquals(3, agotada.getIntentos());
        assertEquals(EstadoNotificacion.ENVIADA, enviada.getEstado());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("REINTENTOS_PENDIENTES")));
    }

    @Test
    void reintentarPendientesDevuelveCeroSiElProveedorSigueFallando() {
        Notificacion fallida = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 1));
        proveedor.marcarDestinoFallido(fallida.getDestinatario());

        assertEquals(0, servicio.reintentarPendientes(administrativo));
        assertEquals(EstadoNotificacion.FALLIDA, fallida.getEstado());
        assertEquals(2, fallida.getIntentos());
    }

    @Test
    void reintentarPendientesRequiereRolYNoFallaSinPolitica() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.reintentarPendientes(medico));
        assertThrows(AccesoDenegado.class,
                () -> servicio.reintentarPendientes(null));
        desactivarPoliticas();
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.reintentarPendientes(administrativo));
    }

    @Test
    void elConstructorRechazaDependenciasNulas() {
        assertThrows(NullPointerException.class,
                () -> new NotificacionServiceImpl(null, politicaRepository, citaRepository,
                        solicitudRepository, informeRepository, pacienteRepository, proveedor,
                        auditoria));
    }
}
