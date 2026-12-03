package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.controller.HistorialPruebasController;
import es.sescam.servidor.controller.HistorialPruebasControllerImpl;
import es.sescam.servidor.model.EntradaHistorialPrueba;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.HistorialPruebasService;

class HistorialPruebasControllerImplTest {

    private final Usuario usuario = new Usuario("u1", "paciente", "Paciente",
            "00000001A", java.util.EnumSet.of(Rol.PACIENTE));

    @Test
    void delegaEnElServicio() {
        EntradaHistorialPrueba entrada = new EntradaHistorialPrueba(1L, 2L, 3L, "TAC", "TAC",
                Instant.parse("2026-11-01T08:00:00Z"), Instant.parse("2026-11-02T09:00:00Z"),
                EstadoSolicitud.INFORMADA, 4L, "Resumen", "Contenido");
        ServicioEspia servicio = new ServicioEspia(entrada);
        HistorialPruebasController controlador = new HistorialPruebasControllerImpl(servicio);

        assertSame(entrada, controlador.obtenerDetalle(usuario, 1L));
        assertEquals(List.of(entrada), controlador.listarMisPruebas(usuario));
        assertTrue(servicio.listarLlamado);
        assertEquals(1L, servicio.ultimaSolicitud);
    }

    @Test
    void exigeServicioNoNulo() {
        assertThrows(NullPointerException.class, () -> new HistorialPruebasControllerImpl(null));
    }

    private static final class ServicioEspia implements HistorialPruebasService {

        private final EntradaHistorialPrueba entrada;
        private boolean listarLlamado;
        private Long ultimaSolicitud;

        private ServicioEspia(EntradaHistorialPrueba entrada) {
            this.entrada = entrada;
        }

        @Override
        public List<EntradaHistorialPrueba> listarMisPruebas(Usuario usuario) {
            listarLlamado = true;
            return List.of(entrada);
        }

        @Override
        public EntradaHistorialPrueba obtenerDetalle(Usuario usuario, Long solicitudId) {
            ultimaSolicitud = solicitudId;
            return entrada;
        }
    }
}
