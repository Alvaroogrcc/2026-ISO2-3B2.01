package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.controller.InformacionSeguimientoController;
import es.sescam.servidor.controller.InformacionSeguimientoControllerImpl;
import es.sescam.servidor.model.InformacionSeguimiento;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.InformacionSeguimientoService;

/**
 * Pruebas de la delegación del controlador de información de seguimiento
 * (CU-05).
 */
class InformacionSeguimientoControllerImplTest {

    private final Usuario paciente = new Usuario("u-paciente", "paciente.demo",
            "Paciente Demo", "00000001A", EnumSet.of(Rol.PACIENTE));

    @Test
    void listarMisSeguimientosDelegaEnElServicio() {
        ServicioEspia servicio = new ServicioEspia();
        InformacionSeguimientoController controlador =
                new InformacionSeguimientoControllerImpl(servicio);

        List<InformacionSeguimiento> resultado = controlador.listarMisSeguimientos(paciente);

        assertSame(servicio.seguimientos, resultado);
        assertSame(paciente, servicio.ultimoUsuario);
    }

    @Test
    void listarRevisionesProgramadasDelegaEnElServicio() {
        ServicioEspia servicio = new ServicioEspia();
        InformacionSeguimientoController controlador =
                new InformacionSeguimientoControllerImpl(servicio);

        List<InformacionSeguimiento> resultado =
                controlador.listarRevisionesProgramadas(paciente);

        assertSame(servicio.revisiones, resultado);
        assertSame(paciente, servicio.ultimoUsuario);
    }

    @Test
    void obtenerDetalleDelegaEnElServicio() {
        ServicioEspia servicio = new ServicioEspia();
        InformacionSeguimientoController controlador =
                new InformacionSeguimientoControllerImpl(servicio);

        InformacionSeguimiento resultado = controlador.obtenerDetalle(paciente, 7L);

        assertSame(servicio.detalle, resultado);
        assertSame(paciente, servicio.ultimoUsuario);
        assertEquals(7L, servicio.ultimoSeguimientoId);
    }

    @Test
    void listarPorPacienteDelegaEnElServicio() {
        ServicioEspia servicio = new ServicioEspia();
        InformacionSeguimientoController controlador =
                new InformacionSeguimientoControllerImpl(servicio);

        List<InformacionSeguimiento> resultado = controlador.listarPorPaciente(paciente, 101L);

        assertSame(servicio.seguimientos, resultado);
        assertSame(paciente, servicio.ultimoUsuario);
        assertEquals(101L, servicio.ultimoPacienteId);
    }

    @Test
    void elConstructorRechazaUnServicioNulo() {
        assertThrows(NullPointerException.class,
                () -> new InformacionSeguimientoControllerImpl(null));
    }

    /**
     * Doble del servicio que registra los argumentos de cada delegación.
     */
    private static final class ServicioEspia implements InformacionSeguimientoService {

        private final InformacionSeguimiento detalle = new InformacionSeguimiento(1L, 2L, 3L,
                4L, 5L, "Prueba", 1, null, null, "Recomendaciones", null, null);
        private final List<InformacionSeguimiento> seguimientos =
                new ArrayList<>(List.of(detalle));
        private final List<InformacionSeguimiento> revisiones =
                new ArrayList<>(List.of(detalle));

        private Usuario ultimoUsuario;
        private Long ultimoSeguimientoId;
        private Long ultimoPacienteId;

        @Override
        public List<InformacionSeguimiento> listarMisSeguimientos(Usuario usuario) {
            ultimoUsuario = usuario;
            return seguimientos;
        }

        @Override
        public List<InformacionSeguimiento> listarRevisionesProgramadas(Usuario usuario) {
            ultimoUsuario = usuario;
            return revisiones;
        }

        @Override
        public InformacionSeguimiento obtenerDetalle(Usuario usuario, Long seguimientoId) {
            ultimoUsuario = usuario;
            ultimoSeguimientoId = seguimientoId;
            return detalle;
        }

        @Override
        public List<InformacionSeguimiento> listarPorPaciente(Usuario usuario, Long pacienteId) {
            ultimoUsuario = usuario;
            ultimoPacienteId = pacienteId;
            return seguimientos;
        }
    }
}
