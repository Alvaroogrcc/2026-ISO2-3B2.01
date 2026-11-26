package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.controller.NotificacionController;
import es.sescam.servidor.controller.NotificacionControllerImpl;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.NotificacionService;

/**
 * Pruebas de la delegación del controlador de notificaciones (CU-02).
 */
class NotificacionControllerImplTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 29);

    private final Usuario administrativo = new Usuario("adm-1", "adm", "Adm",
            EnumSet.of(Rol.ADMINISTRATIVO));

    @Test
    void procesarRecordatoriosDelegaEnElServicio() {
        ServicioEspia servicio = new ServicioEspia();
        NotificacionController controlador = new NotificacionControllerImpl(servicio);

        List<Notificacion> resultado = controlador.procesarRecordatorios(administrativo, HOY);

        assertSame(servicio.notificaciones, resultado);
        assertSame(administrativo, servicio.ultimoUsuario);
        assertEquals(HOY, servicio.ultimaFecha);
    }

    @Test
    void enviarPreparacionDelegaEnElServicio() {
        ServicioEspia servicio = new ServicioEspia();
        NotificacionController controlador = new NotificacionControllerImpl(servicio);

        Notificacion resultado = controlador.enviarPreparacion(administrativo, 7L);

        assertSame(servicio.notificacion, resultado);
        assertSame(administrativo, servicio.ultimoUsuario);
        assertEquals(7L, servicio.ultimoId);
    }

    @Test
    void notificarInformeDisponibleDelegaEnElServicio() {
        ServicioEspia servicio = new ServicioEspia();
        NotificacionController controlador = new NotificacionControllerImpl(servicio);

        Notificacion resultado = controlador.notificarInformeDisponible(administrativo, 8L);

        assertSame(servicio.notificacion, resultado);
        assertSame(administrativo, servicio.ultimoUsuario);
        assertEquals(8L, servicio.ultimoId);
    }

    @Test
    void listarPorPacienteDelegaEnElServicio() {
        ServicioEspia servicio = new ServicioEspia();
        NotificacionController controlador = new NotificacionControllerImpl(servicio);

        List<Notificacion> resultado = controlador.listarPorPaciente(administrativo, 9L);

        assertSame(servicio.notificaciones, resultado);
        assertSame(administrativo, servicio.ultimoUsuario);
        assertEquals(9L, servicio.ultimoId);
    }

    @Test
    void reintentarDelegaEnElServicio() {
        ServicioEspia servicio = new ServicioEspia();
        NotificacionController controlador = new NotificacionControllerImpl(servicio);

        Notificacion resultado = controlador.reintentar(administrativo, 10L);

        assertSame(servicio.notificacion, resultado);
        assertSame(administrativo, servicio.ultimoUsuario);
        assertEquals(10L, servicio.ultimoId);
    }

    @Test
    void reintentarPendientesDelegaEnElServicio() {
        ServicioEspia servicio = new ServicioEspia();
        NotificacionController controlador = new NotificacionControllerImpl(servicio);

        assertEquals(2, controlador.reintentarPendientes(administrativo));
        assertSame(administrativo, servicio.ultimoUsuario);
    }

    @Test
    void elConstructorRechazaUnServicioNulo() {
        assertThrows(NullPointerException.class, () -> new NotificacionControllerImpl(null));
    }

    /**
     * Doble del servicio que registra los argumentos de cada delegación.
     */
    private static final class ServicioEspia implements NotificacionService {

        private final Notificacion notificacion = new Notificacion();
        private final List<Notificacion> notificaciones =
                new ArrayList<>(List.of(new Notificacion(), new Notificacion()));
        private Usuario ultimoUsuario;
        private Long ultimoId;
        private LocalDate ultimaFecha;

        @Override
        public List<Notificacion> procesarRecordatorios(Usuario usuario, LocalDate hoy) {
            ultimoUsuario = usuario;
            ultimaFecha = hoy;
            return notificaciones;
        }

        @Override
        public Notificacion enviarPreparacion(Usuario usuario, Long solicitudId) {
            ultimoUsuario = usuario;
            ultimoId = solicitudId;
            return notificacion;
        }

        @Override
        public Notificacion notificarInformeDisponible(Usuario usuario, Long informeId) {
            ultimoUsuario = usuario;
            ultimoId = informeId;
            return notificacion;
        }

        @Override
        public List<Notificacion> listarPorPaciente(Usuario usuario, Long pacienteId) {
            ultimoUsuario = usuario;
            ultimoId = pacienteId;
            return notificaciones;
        }

        @Override
        public Notificacion reintentar(Usuario usuario, Long id) {
            ultimoUsuario = usuario;
            ultimoId = id;
            return notificacion;
        }

        @Override
        public int reintentarPendientes(Usuario usuario) {
            ultimoUsuario = usuario;
            return 2;
        }
    }
}
