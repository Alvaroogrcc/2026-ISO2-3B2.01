package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.controller.PacienteController;
import es.sescam.servidor.controller.PacienteControllerImpl;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.PacienteService;

class GestionPacientesControllerTest {

    @Test
    void delegaTodasLasOperacionesEnElServicio() {
        Paciente paciente = new Paciente(1L, "Ana", "Lopez", "123", null, null, null, null, null);
        ServicioEspia servicio = new ServicioEspia(paciente);
        PacienteController controller = new PacienteControllerImpl(servicio);
        Usuario usuario = new Usuario("adm", "adm", "Adm", EnumSet.of(Rol.ADMINISTRATIVO));

        assertSame(paciente, controller.crearPaciente(usuario, paciente));
        assertSame(paciente, controller.obtenerPaciente(usuario, 1L).orElseThrow());
        assertEquals(1, controller.listarPacientes(usuario).size());
        assertSame(paciente, controller.actualizarPaciente(usuario, 1L, paciente));
        controller.darDeBajaPaciente(usuario, 1L);
        assertSame(paciente, controller.buscarPacientePorDni(usuario, "123").orElseThrow());
        assertEquals(List.of("CREAR", "BUSCAR_ID", "LISTAR", "ACTUALIZAR", "BAJA", "BUSCAR_DNI"),
                servicio.operaciones);
        assertTrue(servicio.usuario == usuario);
    }

    static class ServicioEspia implements PacienteService {
        final List<String> operaciones = new ArrayList<>();
        final Paciente paciente;
        Usuario usuario;

        ServicioEspia(Paciente paciente) {
            this.paciente = paciente;
        }

        @Override
        public Paciente crear(Usuario usuario, Paciente paciente) {
            operaciones.add("CREAR");
            this.usuario = usuario;
            return this.paciente;
        }

        @Override
        public Paciente actualizar(Usuario usuario, Long id, Paciente datos) {
            operaciones.add("ACTUALIZAR");
            this.usuario = usuario;
            return paciente;
        }

        @Override
        public void darDeBaja(Usuario usuario, Long id) {
            operaciones.add("BAJA");
            this.usuario = usuario;
        }

        @Override
        public Optional<Paciente> obtenerPorId(Usuario usuario, Long id) {
            operaciones.add("BUSCAR_ID");
            this.usuario = usuario;
            return Optional.of(paciente);
        }

        @Override
        public Optional<Paciente> buscarPorDni(Usuario usuario, String dni) {
            operaciones.add("BUSCAR_DNI");
            this.usuario = usuario;
            return Optional.of(paciente);
        }

        @Override
        public List<Paciente> listar(Usuario usuario) {
            operaciones.add("LISTAR");
            this.usuario = usuario;
            return List.of(paciente);
        }
    }
}
