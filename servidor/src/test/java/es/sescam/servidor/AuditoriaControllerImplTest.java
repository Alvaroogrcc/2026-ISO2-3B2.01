package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.controller.AuditoriaController;
import es.sescam.servidor.controller.AuditoriaControllerImpl;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.model.RegistroAuditoria;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.AuditoriaService;
import es.sescam.servidor.service.FiltroAuditoria;

/**
 * Pruebas del controlador de auditoría (CU-19).
 */
class AuditoriaControllerImplTest {

    @Test
    void delegaLaConsultaEnElServicio() {
        List<RegistroAuditoria> esperadas = List.of(new RegistroAuditoria(1L, "ACCESO",
                "u-admin", Instant.parse("2026-11-29T10:00:00Z"), "auditoria", "CONSULTAR", null));
        AuditoriaService servicio = new AuditoriaService() {
            @Override
            public List<RegistroAuditoria> consultarPistas(Usuario administrador,
                                                            FiltroAuditoria filtro) {
                return esperadas;
            }
        };
        AuditoriaController controlador = new AuditoriaControllerImpl(servicio);
        Usuario administrador = new Usuario("u-admin", "admin", "Admin", null);

        assertSame(esperadas, controlador.consultarPistas(administrador, FiltroAuditoria.todo()));
    }

    @Test
    void propagaElErrorDeAccesoDelServicio() {
        AuditoriaService servicio = (administrador, filtro) -> {
            throw new AccesoDenegado("sin permiso");
        };
        AuditoriaController controlador = new AuditoriaControllerImpl(servicio);

        assertEquals("sin permiso", assertThrows(AccesoDenegado.class,
                () -> controlador.consultarPistas(null, null)).getMessage());
    }
}
