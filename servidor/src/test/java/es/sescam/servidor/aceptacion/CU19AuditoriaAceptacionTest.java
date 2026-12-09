package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.model.RegistroAuditoria;
import es.sescam.servidor.repository.AuditoriaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.AuditoriaServiceImpl;
import es.sescam.servidor.service.FiltroAuditoria;

/**
 * Aceptación CU-19: consulta de las pistas de auditoría por el administrador.
 */
class CU19AuditoriaAceptacionTest {

    private static final Instant AHORA = Instant.parse("2026-11-29T10:00:00Z");
    private static final Clock CLOCK = Clock.fixed(AHORA, ZoneOffset.UTC);

    private final AuditoriaServiceImpl servicio = new AuditoriaServiceImpl(
            new AuditoriaRepositoryMemoria(Duration.ofDays(90), CLOCK), CLOCK);
    private final Usuario administrador = SoporteAceptacion.usuario("u-admin", Rol.ADMINISTRADOR_SISTEMA);

    @Test
    void registraAccesosYEventosYElAdministradorLosConsulta() {
        servicio.registrarAcceso("u-medico", "paciente/1", "CONSULTAR", AHORA);
        servicio.registrarEvento("USUARIO_CREADO", "alta de usuario ficticio", AHORA);

        List<RegistroAuditoria> pistas = servicio.consultarPistas(administrador, FiltroAuditoria.todo());

        assertTrue(pistas.stream().anyMatch(p -> "ACCESO".equals(p.tipo())
                && "u-medico".equals(p.usuarioId()) && "paciente/1".equals(p.recurso())));
        assertTrue(pistas.stream().anyMatch(p -> "USUARIO_CREADO".equals(p.recurso())));
        assertEquals(1, servicio.consultarPistas(administrador,
                new FiltroAuditoria("u-medico", null, null, null, null)).size());
    }

    @Test
    void soloElAdministradorDelSistemaConsultaLasPistas() {
        Usuario medico = SoporteAceptacion.usuario("u-medico", Rol.MEDICO);
        assertThrows(AccesoDenegado.class,
                () -> servicio.consultarPistas(medico, FiltroAuditoria.todo()));
    }
}
