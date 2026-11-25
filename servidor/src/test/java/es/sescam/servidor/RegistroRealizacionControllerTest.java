package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.controller.RegistroRealizacionController;
import es.sescam.servidor.controller.RegistroRealizacionControllerImpl;
import es.sescam.servidor.model.Incidencia;
import es.sescam.servidor.model.RegistroRealizacion;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.RegistroRealizacionService;

/**
 * Pruebas de la puerta de entrada del CU-10. El servicio se sustituye por un
 * doble para comprobar que el controller solo delega.
 */
class RegistroRealizacionControllerTest {

    @Test
    void delegaTodasLasOperacionesEnElServicio() {
        RegistroRealizacion registro = new RegistroRealizacion(
                1L, 2L, 3L, 4L, "REALIZADA", null, List.of());
        Incidencia incidencia = new Incidencia(1L, 2L, 3L, 4L, "Incidencia", null);
        ServicioEspia servicio = new ServicioEspia(registro, incidencia);
        RegistroRealizacionController controller = new RegistroRealizacionControllerImpl(servicio);
        Usuario medico = new Usuario("med-1", "med", "Med", EnumSet.of(Rol.MEDICO));
        RegistroRealizacion datos = new RegistroRealizacion();

        assertSame(registro, controller.registrar(medico, datos));
        assertSame(registro, controller.obtenerPorCita(medico, 2L).orElseThrow());
        assertSame(incidencia, controller.listarIncidenciasPorSolicitud(medico, 3L).get(0));
        assertSame(incidencia, controller.listarIncidenciasPorPaciente(medico, 4L).get(0));

        assertEquals(List.of("REGISTRAR", "OBTENER", "SOLICITUD", "PACIENTE"), servicio.operaciones);
        assertSame(medico, servicio.ultimoUsuario);
        assertSame(datos, servicio.ultimaRealizacion);
        assertEquals(2L, servicio.ultimoCitaId);
        assertEquals(3L, servicio.ultimoSolicitudId);
        assertEquals(4L, servicio.ultimoPacienteId);
    }

    static class ServicioEspia implements RegistroRealizacionService {

        final List<String> operaciones = new ArrayList<>();
        final RegistroRealizacion registro;
        final Incidencia incidencia;
        Usuario ultimoUsuario;
        RegistroRealizacion ultimaRealizacion;
        Long ultimoCitaId;
        Long ultimoSolicitudId;
        Long ultimoPacienteId;

        ServicioEspia(RegistroRealizacion registro, Incidencia incidencia) {
            this.registro = registro;
            this.incidencia = incidencia;
        }

        @Override
        public RegistroRealizacion registrar(Usuario usuario, RegistroRealizacion realizacion) {
            operaciones.add("REGISTRAR");
            ultimoUsuario = usuario;
            ultimaRealizacion = realizacion;
            return registro;
        }

        @Override
        public Optional<RegistroRealizacion> obtenerPorCita(Usuario usuario, Long citaId) {
            operaciones.add("OBTENER");
            ultimoUsuario = usuario;
            ultimoCitaId = citaId;
            return Optional.of(registro);
        }

        @Override
        public List<Incidencia> listarIncidenciasPorSolicitud(Usuario usuario, Long solicitudId) {
            operaciones.add("SOLICITUD");
            ultimoUsuario = usuario;
            ultimoSolicitudId = solicitudId;
            return List.of(incidencia);
        }

        @Override
        public List<Incidencia> listarIncidenciasPorPaciente(Usuario usuario, Long pacienteId) {
            operaciones.add("PACIENTE");
            ultimoUsuario = usuario;
            ultimoPacienteId = pacienteId;
            return List.of(incidencia);
        }
    }
}
