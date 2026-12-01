package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.controller.EstadoSolicitudesController;
import es.sescam.servidor.controller.EstadoSolicitudesControllerImpl;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.HuecoAgenda;
import es.sescam.servidor.model.SolicitudEstado;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.EstadoSolicitudesService;

class EstadoSolicitudesControllerImplTest {

    @Test
    void delegaEnElServicio() {
        SolicitudEstado estado = new SolicitudEstado();
        HuecoAgenda hueco = new HuecoAgenda();
        ServicioEspia servicio = new ServicioEspia(estado, hueco);
        EstadoSolicitudesController controlador = new EstadoSolicitudesControllerImpl(servicio);
        Usuario usuario = new Usuario("u1", "medico", "Médico",
                java.util.EnumSet.of(es.sescam.servidor.seguridad.Rol.MEDICO));

        assertEquals(List.of(estado), controlador.listarMisSolicitudes(usuario));
        assertSame(estado, controlador.obtenerDetalle(usuario, 10L));
        assertEquals(List.of(hueco), controlador.listarDisponibilidadAgenda(usuario,
                LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 1)));
        assertSame(estado, controlador.actualizarEstado(usuario, 10L, EstadoSolicitud.CITADA));
        assertEquals(10L, servicio.ultimaSolicitud);
        assertEquals(EstadoSolicitud.CITADA, servicio.ultimoEstado);
    }

    @Test
    void exigeServicioNoNulo() {
        assertThrows(NullPointerException.class, () -> new EstadoSolicitudesControllerImpl(null));
    }

    private static final class ServicioEspia implements EstadoSolicitudesService {

        private final SolicitudEstado estado;
        private final HuecoAgenda hueco;
        private Long ultimaSolicitud;
        private EstadoSolicitud ultimoEstado;

        private ServicioEspia(SolicitudEstado estado, HuecoAgenda hueco) {
            this.estado = estado;
            this.hueco = hueco;
        }

        @Override
        public List<SolicitudEstado> listarMisSolicitudes(Usuario medico) {
            return List.of(estado);
        }

        @Override
        public SolicitudEstado obtenerDetalle(Usuario medico, Long solicitudId) {
            ultimaSolicitud = solicitudId;
            return estado;
        }

        @Override
        public List<HuecoAgenda> listarDisponibilidadAgenda(Usuario medico, LocalDate desde,
                                                            LocalDate hasta) {
            return List.of(hueco);
        }

        @Override
        public SolicitudEstado actualizarEstado(Usuario usuario, Long solicitudId,
                                                EstadoSolicitud nuevoEstado) {
            ultimaSolicitud = solicitudId;
            ultimoEstado = nuevoEstado;
            return estado;
        }
    }
}
