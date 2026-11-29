package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.controller.InformeClinicoController;
import es.sescam.servidor.controller.InformeClinicoControllerImpl;
import es.sescam.servidor.model.ImagenMedica;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.InformeClinicoService;

class InformesClinicosControllerTest {

    @Test
    void delegaTodasLasOperacionesEnElServicio() {
        InformeClinico informe = new InformeClinico();
        ServicioEspia servicio = new ServicioEspia(informe);
        InformeClinicoController controller = new InformeClinicoControllerImpl(servicio);
        Usuario medico = new Usuario("med", "med", "Med", EnumSet.of(Rol.MEDICO));

        assertSame(informe, controller.crear(medico, informe));
        assertSame(informe, controller.actualizar(medico, 1L, informe));
        assertSame(informe, controller.firmar(medico, 1L));
        assertSame(informe, controller.obtenerPorId(medico, 1L).orElseThrow());
        assertEquals(1, controller.listarPorPaciente(medico, 1L).size());
        assertEquals(1, controller.listarImagenes(medico, 1L).size());
        assertEquals(List.of("CREAR", "ACTUALIZAR", "FIRMAR", "OBTENER", "LISTAR", "IMAGENES"),
                servicio.operaciones);
    }

    static class ServicioEspia implements InformeClinicoService {
        final InformeClinico informe;
        final List<String> operaciones = new ArrayList<>();

        ServicioEspia(InformeClinico informe) {
            this.informe = informe;
        }

        @Override
        public InformeClinico crear(Usuario usuario, InformeClinico datos) {
            operaciones.add("CREAR");
            return informe;
        }

        @Override
        public InformeClinico actualizar(Usuario usuario, Long id, InformeClinico datos) {
            operaciones.add("ACTUALIZAR");
            return informe;
        }

        @Override
        public InformeClinico firmar(Usuario usuario, Long id) {
            operaciones.add("FIRMAR");
            return informe;
        }

        @Override
        public Optional<InformeClinico> obtenerPorId(Usuario usuario, Long id) {
            operaciones.add("OBTENER");
            return Optional.of(informe);
        }

        @Override
        public List<InformeClinico> listarPorPaciente(Usuario usuario, Long pacienteId) {
            operaciones.add("LISTAR");
            return List.of(informe);
        }

        @Override
        public List<ImagenMedica> listarImagenes(Usuario usuario, Long solicitudId) {
            operaciones.add("IMAGENES");
            return List.of(new ImagenMedica());
        }
    }
}
