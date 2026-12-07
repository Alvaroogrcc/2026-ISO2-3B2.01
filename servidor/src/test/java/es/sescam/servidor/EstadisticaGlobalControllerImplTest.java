package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.controller.EstadisticaGlobalController;
import es.sescam.servidor.controller.EstadisticaGlobalControllerImpl;
import es.sescam.servidor.model.EstadisticasGlobales;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.EstadisticaGlobalService;

class EstadisticaGlobalControllerImplTest {

    @Test
    void delegaEnElServicio() {
        EstadisticasGlobales estadisticas = new EstadisticasGlobales();
        ServicioEspia servicio = new ServicioEspia(estadisticas);
        EstadisticaGlobalController controlador =
                new EstadisticaGlobalControllerImpl(servicio);
        Usuario administrador = new Usuario("u1", "admin", "Admin",
                java.util.EnumSet.of(Rol.ADMINISTRADOR_SISTEMA));
        LocalDate desde = LocalDate.of(2026, 11, 1);
        LocalDate hasta = LocalDate.of(2026, 11, 30);

        assertSame(estadisticas, controlador.obtenerEstadisticas(administrador, desde, hasta,
                "CITAS", Rol.MEDICO, 2L));
        assertEquals("csv", controlador.exportar(administrador, estadisticas));
        assertEquals("CITAS", servicio.modulo);
        assertEquals(Rol.MEDICO, servicio.rol);
        assertEquals(2L, servicio.tipoPruebaId);
    }

    @Test
    void exigeServicioNoNulo() {
        assertThrows(NullPointerException.class,
                () -> new EstadisticaGlobalControllerImpl(null));
    }

    private static final class ServicioEspia implements EstadisticaGlobalService {

        private final EstadisticasGlobales estadisticas;
        private String modulo;
        private Rol rol;
        private Long tipoPruebaId;

        private ServicioEspia(EstadisticasGlobales estadisticas) {
            this.estadisticas = estadisticas;
        }

        @Override
        public EstadisticasGlobales obtenerEstadisticas(Usuario usuario, LocalDate desde,
                                                         LocalDate hasta, String modulo,
                                                         Rol rol, Long tipoPruebaId) {
            this.modulo = modulo;
            this.rol = rol;
            this.tipoPruebaId = tipoPruebaId;
            return estadisticas;
        }

        @Override
        public String exportar(Usuario usuario, EstadisticasGlobales estadisticas) {
            return "csv";
        }
    }
}
