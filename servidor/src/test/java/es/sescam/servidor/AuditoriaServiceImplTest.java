package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.Auditoria;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.RegistroAuditoria;
import es.sescam.servidor.repository.AuditoriaRepository;
import es.sescam.servidor.repository.AuditoriaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.AuditoriaServiceImpl;
import es.sescam.servidor.service.FiltroAuditoria;

/**
 * Pruebas de aceptación del registro y consulta de auditoría (CU-19).
 */
class AuditoriaServiceImplTest {

    private static final Instant AHORA = Instant.parse("2026-11-29T10:00:00Z");

    private final Clock clock = Clock.fixed(AHORA, ZoneOffset.UTC);
    private final AuditoriaRepository repositorio = new AuditoriaRepositoryMemoria(
            Duration.ofDays(90), clock);
    private final AuditoriaServiceImpl servicio = new AuditoriaServiceImpl(repositorio, clock);
    private final Usuario administrador = administrador();

    @Test
    void registrarAccesoConUsuarioFechaYRecurso() {
        Instant fecha = Instant.parse("2026-11-29T09:00:00Z");
        servicio.registrarAcceso("u-medico", "paciente/1", "CONSULTAR", fecha);

        List<RegistroAuditoria> pistas = servicio.consultarPistas(administrador,
                FiltroAuditoria.todo());
        assertEquals(1, pistas.size());
        RegistroAuditoria acceso = pistas.get(0);
        assertEquals("ACCESO", acceso.tipo());
        assertEquals("u-medico", acceso.usuarioId());
        assertEquals(fecha, acceso.fechaHora());
        assertEquals("paciente/1", acceso.recurso());
        assertEquals("CONSULTAR", acceso.accion());

        List<RegistroAuditoria> siguiente = servicio.consultarPistas(administrador,
                FiltroAuditoria.todo());
        assertEquals(2, siguiente.size());
        assertEquals("u-admin", siguiente.get(1).usuarioId());
        assertEquals("auditoria", siguiente.get(1).recurso());
        assertEquals("CONSULTAR", siguiente.get(1).accion());
    }

    @Test
    void registrarAltasCambiosBajasYConsultasComoEventos() {
        servicio.registrarEvento("USUARIO_CREADO", "alta de usuario ficticio", AHORA);
        servicio.registrarEvento("USUARIO_MODIFICADO", "cambio de rol ficticio", AHORA);
        servicio.registrarEvento("USUARIO_ELIMINADO", "baja de usuario ficticio", AHORA);
        servicio.registrarEvento("CONSULTA", "consulta de datos ficticia", AHORA);

        List<RegistroAuditoria> altasCambiosBajas = servicio.consultarPistas(administrador,
                new FiltroAuditoria(null, "USUARIO", null, null, null));
        assertEquals(List.of("USUARIO_CREADO", "USUARIO_MODIFICADO", "USUARIO_ELIMINADO"),
                altasCambiosBajas.stream().map(RegistroAuditoria::recurso).toList());

        List<RegistroAuditoria> consultas = servicio.consultarPistas(administrador,
                new FiltroAuditoria(null, "CONSULTA", null, null, null));
        assertEquals(1, consultas.size());
        assertEquals("consulta de datos ficticia", consultas.get(0).descripcion());
    }

    @Test
    void administradorPuedeConsultarYFiltrar() {
        servicio.registrarAcceso("u-medico", "paciente/1", "CONSULTAR", AHORA);
        servicio.registrarAcceso("u-enfermera", "cita/2", "MODIFICAR", AHORA);

        List<RegistroAuditoria> porUsuario = servicio.consultarPistas(administrador,
                new FiltroAuditoria("medico", null, null, null, null));
        assertEquals(1, porUsuario.size());
        assertEquals("u-medico", porUsuario.get(0).usuarioId());

        List<RegistroAuditoria> porRecurso = servicio.consultarPistas(administrador,
                new FiltroAuditoria(null, "CITA", null, null, null));
        assertEquals(1, porRecurso.size());
        assertEquals("cita/2", porRecurso.get(0).recurso());

        List<RegistroAuditoria> porAccion = servicio.consultarPistas(administrador,
                new FiltroAuditoria("u-medico", null, "consultar", null, null));
        assertEquals(1, porAccion.size());
        assertEquals("CONSULTAR", porAccion.get(0).accion());

        List<RegistroAuditoria> porFecha = servicio.consultarPistas(administrador,
                new FiltroAuditoria(null, null, null, AHORA.plusSeconds(1), null));
        assertTrue(porFecha.isEmpty());
    }

    @Test
    void consultaRequiereAdministradorActivo() {
        servicio.registrarAcceso("u-medico", "paciente/1", "CONSULTAR", AHORA);

        Usuario medico = new Usuario("u2", "medico", "Médico", EnumSet.of(Rol.MEDICO));
        Usuario inactivo = new Usuario("u3", "admin", "Admin",
                EnumSet.of(Rol.ADMINISTRADOR_SISTEMA), false);

        assertThrows(AccesoDenegado.class,
                () -> servicio.consultarPistas(medico, FiltroAuditoria.todo()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.consultarPistas(inactivo, FiltroAuditoria.todo()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.consultarPistas(null, FiltroAuditoria.todo()));
    }

    @Test
    void validaRangoDeFechas() {
        FiltroAuditoria filtro = new FiltroAuditoria(null, null, null,
                AHORA.plusSeconds(1), AHORA);
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.consultarPistas(administrador, filtro));
    }

    @Test
    void aplicaPoliticaDeRetencion() {
        servicio.registrarAcceso("u-antiguo", "paciente/1", "CONSULTAR",
                AHORA.minus(Duration.ofDays(91)));
        servicio.registrarAcceso("u-reciente", "paciente/1", "CONSULTAR", AHORA);

        List<RegistroAuditoria> pistas = servicio.consultarPistas(administrador,
                FiltroAuditoria.todo());
        assertEquals(1, pistas.size());
        assertEquals("u-reciente", pistas.get(0).usuarioId());
        assertFalse(pistas.stream().anyMatch(p -> "u-antiguo".equals(p.usuarioId())));
    }

    @Test
    void registrosSonInmutablesParaLaAplicacion() {
        Auditoria auditoria = servicio;
        auditoria.registrarEvento("ALTA", "usuario ficticio", AHORA);

        List<RegistroAuditoria> pistas = servicio.consultarPistas(administrador,
                FiltroAuditoria.todo());
        assertNotNull(pistas);
        assertThrows(UnsupportedOperationException.class,
                () -> pistas.add(pistas.get(0)));
        assertThrows(UnsupportedOperationException.class, () -> pistas.clear());
    }

    private Usuario administrador() {
        return new Usuario("u-admin", "admin", "Administrador",
                EnumSet.of(Rol.ADMINISTRADOR_SISTEMA));
    }
}
