package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.controller.ListaEsperaController;
import es.sescam.servidor.controller.ListaEsperaControllerImpl;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.ListaEsperaService;

/**
 * Pruebas de la delegación del controlador de listas de espera (CU-15).
 */
class ListaEsperaControllerImplTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 11, 30);

    private final Usuario administrativo =
            new Usuario("adm-1", "adm", "Adm", EnumSet.of(Rol.ADMINISTRATIVO));

    @Test
    void agregarDelegaEnElServicioConTodosLosArgumentos() {
        ServicioEspia servicio = new ServicioEspia();
        ListaEsperaController controlador = new ListaEsperaControllerImpl(servicio);

        ListaEspera resultado = controlador.agregar(administrativo, 1L, 2L,
                Prioridad.URGENTE);

        assertSame(servicio.entrada, resultado);
        assertSame(administrativo, servicio.ultimoUsuario);
        assertEquals(1L, servicio.ultimaSolicitudId);
        assertEquals(2L, servicio.ultimaCitaId);
        assertEquals(Prioridad.URGENTE, servicio.ultimaPrioridad);
    }

    @Test
    void listarPendientesDelegaEnElServicio() {
        ServicioEspia servicio = new ServicioEspia();
        ListaEsperaController controlador = new ListaEsperaControllerImpl(servicio);

        List<ListaEspera> resultado = controlador.listarPendientes(administrativo, 10L);

        assertSame(servicio.pendientes, resultado);
        assertSame(administrativo, servicio.ultimoUsuario);
        assertEquals(10L, servicio.ultimoTipoPruebaId);
    }

    @Test
    void reordenarDelegaEnElServicio() {
        ServicioEspia servicio = new ServicioEspia();
        ListaEsperaController controlador = new ListaEsperaControllerImpl(servicio);

        ListaEspera resultado = controlador.reordenar(administrativo, 3L,
                Prioridad.PREFERENTE);

        assertSame(servicio.entrada, resultado);
        assertSame(administrativo, servicio.ultimoUsuario);
        assertEquals(3L, servicio.ultimoId);
        assertEquals(Prioridad.PREFERENTE, servicio.ultimaPrioridad);
    }

    @Test
    void retirarDelegaEnElServicio() {
        ServicioEspia servicio = new ServicioEspia();
        ListaEsperaController controlador = new ListaEsperaControllerImpl(servicio);

        controlador.retirar(administrativo, 4L);

        assertSame(administrativo, servicio.ultimoUsuario);
        assertEquals(4L, servicio.ultimoId);
    }

    @Test
    void buscarHuecoDelegaEnElServicio() {
        ServicioEspia servicio = new ServicioEspia();
        ListaEsperaController controlador = new ListaEsperaControllerImpl(servicio);

        Optional<LocalTime> resultado = controlador.buscarHueco(administrativo, 5L, FECHA);

        assertEquals(servicio.hueco, resultado);
        assertSame(administrativo, servicio.ultimoUsuario);
        assertEquals(5L, servicio.ultimoDoctorId);
        assertEquals(FECHA, servicio.ultimaFecha);
    }

    @Test
    void asignarSiguienteDelegaEnElServicio() {
        ServicioEspia servicio = new ServicioEspia();
        ListaEsperaController controlador = new ListaEsperaControllerImpl(servicio);

        ListaEspera resultado = controlador.asignarSiguiente(administrativo, 10L, 5L, FECHA);

        assertSame(servicio.entrada, resultado);
        assertSame(administrativo, servicio.ultimoUsuario);
        assertEquals(10L, servicio.ultimoTipoPruebaId);
        assertEquals(5L, servicio.ultimoDoctorId);
        assertEquals(FECHA, servicio.ultimaFecha);
    }

    @Test
    void elConstructorRechazaUnServicioNulo() {
        assertThrows(NullPointerException.class, () -> new ListaEsperaControllerImpl(null));
    }

    /**
     * Doble del servicio que registra los argumentos de cada delegación.
     */
    private static final class ServicioEspia implements ListaEsperaService {

        private final ListaEspera entrada = new ListaEspera();
        private final List<ListaEspera> pendientes = new ArrayList<>(List.of(new ListaEspera()));
        private final Optional<LocalTime> hueco = Optional.of(LocalTime.of(9, 0));

        private Usuario ultimoUsuario;
        private Long ultimaSolicitudId;
        private Long ultimaCitaId;
        private Long ultimoId;
        private Long ultimoTipoPruebaId;
        private Long ultimoDoctorId;
        private LocalDate ultimaFecha;
        private Prioridad ultimaPrioridad;

        @Override
        public ListaEspera agregar(Usuario usuario, Long solicitudId, Long citaId,
                                   Prioridad prioridad) {
            ultimoUsuario = usuario;
            ultimaSolicitudId = solicitudId;
            ultimaCitaId = citaId;
            ultimaPrioridad = prioridad;
            return entrada;
        }

        @Override
        public List<ListaEspera> listarPendientes(Usuario usuario, Long tipoPruebaId) {
            ultimoUsuario = usuario;
            ultimoTipoPruebaId = tipoPruebaId;
            return pendientes;
        }

        @Override
        public ListaEspera reordenar(Usuario usuario, Long id, Prioridad nuevaPrioridad) {
            ultimoUsuario = usuario;
            ultimoId = id;
            ultimaPrioridad = nuevaPrioridad;
            return entrada;
        }

        @Override
        public void retirar(Usuario usuario, Long id) {
            ultimoUsuario = usuario;
            ultimoId = id;
        }

        @Override
        public Optional<LocalTime> buscarHueco(Usuario usuario, Long doctorId, LocalDate fecha) {
            ultimoUsuario = usuario;
            ultimoDoctorId = doctorId;
            ultimaFecha = fecha;
            return hueco;
        }

        @Override
        public ListaEspera asignarSiguiente(Usuario usuario, Long tipoPruebaId, Long doctorId,
                                            LocalDate fecha) {
            ultimoUsuario = usuario;
            ultimoTipoPruebaId = tipoPruebaId;
            ultimoDoctorId = doctorId;
            ultimaFecha = fecha;
            return entrada;
        }
    }
}
