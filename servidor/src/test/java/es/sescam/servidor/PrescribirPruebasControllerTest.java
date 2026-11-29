package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.controller.SolicitudPruebaController;
import es.sescam.servidor.controller.SolicitudPruebaControllerImpl;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.SolicitudPruebaService;

class PrescribirPruebasControllerTest {

    @Test
    void delegaTodasLasOperacionesEnElServicio() {
        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);
        SolicitudPruebaService servicio = new ServicioEspia(solicitud);
        SolicitudPruebaController controller = new SolicitudPruebaControllerImpl(servicio);
        Usuario medico = new Usuario("med", "med", "Med", EnumSet.of(Rol.MEDICO));

        assertSame(solicitud, controller.prescribir(medico, solicitud));
        assertEquals(1, controller.listarPendientes(medico).size());
        assertSame(solicitud, controller.obtenerPorId(medico, 1L).orElseThrow());
        assertEquals(1, controller.listarTiposPrueba(medico).size());
    }

    static class ServicioEspia implements SolicitudPruebaService {
        final SolicitudPrueba solicitud;
        final List<String> operaciones = new ArrayList<>();

        ServicioEspia(SolicitudPrueba solicitud) {
            this.solicitud = solicitud;
        }

        @Override
        public SolicitudPrueba prescribir(Usuario usuario, SolicitudPrueba solicitud) {
            operaciones.add("PRESCRIBIR");
            return this.solicitud;
        }

        @Override
        public List<SolicitudPrueba> listarPendientes(Usuario usuario) {
            operaciones.add("PENDIENTES");
            return List.of(solicitud);
        }

        @Override
        public Optional<SolicitudPrueba> obtenerPorId(Usuario usuario, Long id) {
            operaciones.add("OBTENER");
            return Optional.of(solicitud);
        }

        @Override
        public List<TipoPrueba> listarTiposPrueba(Usuario usuario) {
            operaciones.add("TIPOS");
            return List.of(new TipoPrueba());
        }
    }
}
