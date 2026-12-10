package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.RegistroAuditoria;
import es.sescam.servidor.repository.AuditoriaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.AuditoriaServiceImpl;
import es.sescam.servidor.service.FiltroAuditoria;

/**
 * Aceptación CU-19: auditoría de accesos y eventos.
 */
class CU19AuditoriaAceptacionTest {

    private static final Instant AHORA = Instant.parse("2026-11-29T10:00:00Z");
    private static final Clock CLOCK = Clock.fixed(AHORA, ZoneOffset.UTC);

    private AuditoriaServiceImpl servicio;
    private Usuario administrador;
    private Usuario medico;
    private Usuario administrativo;

    @BeforeEach
    void setUp() {
        servicio = new AuditoriaServiceImpl(
                new AuditoriaRepositoryMemoria(Duration.ofDays(90), CLOCK), CLOCK);
        administrador = SoporteAceptacion.usuario("u-admin", Rol.ADMINISTRADOR_SISTEMA);
        medico = SoporteAceptacion.usuario("u-medico", Rol.MEDICO);
        administrativo = SoporteAceptacion.usuario("u-adm", Rol.ADMINISTRATIVO);
    }

    @Test
    @DisplayName("TC-CU-19-01 - Registrar un acceso con todos los datos")
    void registrarAcceso() {
        servicio.registrarAcceso("u-medico", "paciente/1", "CONSULTAR", AHORA);

        RegistroAuditoria pista = consultarTodas().get(0);
        assertEquals("ACCESO", pista.tipo());
        assertEquals("u-medico", pista.usuarioId());
        assertEquals("paciente/1", pista.recurso());
        assertEquals("CONSULTAR", pista.accion());
        assertEquals(AHORA, pista.fechaHora());
    }

    @Test
    @DisplayName("TC-CU-19-02 - Un acceso sin usuario usa anonimo")
    void accesoUsuarioAnonimo() {
        servicio.registrarAcceso(null, "paciente/1", "CONSULTAR", AHORA);

        assertEquals("anonimo", consultarTodas().get(0).usuarioId());
    }

    @Test
    @DisplayName("TC-CU-19-03 - Un acceso sin recurso usa desconocido")
    void accesoRecursoDesconocido() {
        servicio.registrarAcceso("u-medico", null, "CONSULTAR", AHORA);

        assertEquals("desconocido", consultarTodas().get(0).recurso());
    }

    @Test
    @DisplayName("TC-CU-19-04 - Un acceso sin acción usa DESCONOCIDA")
    void accesoAccionDesconocida() {
        servicio.registrarAcceso("u-medico", "paciente/1", null, AHORA);

        assertEquals("DESCONOCIDA", consultarTodas().get(0).accion());
    }

    @Test
    @DisplayName("TC-CU-19-05 - Un acceso sin fecha usa el reloj")
    void accesoSinFecha() {
        servicio.registrarAcceso("u-medico", "paciente/1", "CONSULTAR", null);

        assertEquals(AHORA, consultarTodas().get(0).fechaHora());
    }

    @Test
    @DisplayName("TC-CU-19-06 - Registrar un evento con descripción")
    void registrarEvento() {
        servicio.registrarEvento("USUARIO_CREADO", "alta", AHORA);

        RegistroAuditoria pista = consultarTodas().get(0);
        assertEquals("EVENTO", pista.tipo());
        assertEquals("USUARIO_CREADO", pista.recurso());
        assertEquals("alta", pista.descripcion());
    }

    @Test
    @DisplayName("TC-CU-19-07 - Un evento sin tipo usa DESCONOCIDO")
    void eventoSinTipo() {
        servicio.registrarEvento(null, "alta", AHORA);

        assertEquals("DESCONOCIDO", consultarTodas().get(0).recurso());
    }

    @Test
    @DisplayName("TC-CU-19-08 - Un evento sin descripción queda vacío")
    void eventoSinDescripcion() {
        servicio.registrarEvento("USUARIO_CREADO", null, AHORA);

        assertEquals("", consultarTodas().get(0).descripcion());
    }

    @Test
    @DisplayName("TC-CU-19-09 - Un evento sin fecha usa el reloj")
    void eventoSinFecha() {
        servicio.registrarEvento("USUARIO_CREADO", "alta", null);

        assertEquals(AHORA, consultarTodas().get(0).fechaHora());
    }

    @Test
    @DisplayName("TC-CU-19-10 - Consultar todas las pistas")
    void consultarListadoCompleto() {
        servicio.registrarAcceso("u-medico", "paciente/1", "CONSULTAR", AHORA);
        servicio.registrarEvento("USUARIO_CREADO", "alta", AHORA);

        List<RegistroAuditoria> pistas = servicio.consultarPistas(administrador,
                FiltroAuditoria.todo());

        assertEquals(2, pistas.size());
    }

    @Test
    @DisplayName("TC-CU-19-11 - Un filtro nulo equivale a todo")
    void filtroNulo() {
        servicio.registrarAcceso("u-medico", "paciente/1", "CONSULTAR", AHORA);
        servicio.registrarEvento("USUARIO_CREADO", "alta", AHORA);

        assertEquals(2, servicio.consultarPistas(administrador, null).size());
    }

    @Test
    @DisplayName("TC-CU-19-12 - Filtrar por usuario")
    void filtrarPorUsuario() {
        servicio.registrarAcceso("u-medico", "paciente/1", "CONSULTAR", AHORA);
        servicio.registrarAcceso("u-adm", "paciente/2", "CONSULTAR", AHORA);

        List<RegistroAuditoria> pistas = servicio.consultarPistas(administrador,
                new FiltroAuditoria("u-medico", null, null, null, null));

        assertEquals(1, pistas.size());
        assertEquals("u-medico", pistas.get(0).usuarioId());
    }

    @Test
    @DisplayName("TC-CU-19-13 - Filtrar por recurso sin distinguir mayúsculas")
    void filtrarPorRecurso() {
        servicio.registrarAcceso("u-medico", "paciente/1", "CONSULTAR", AHORA);
        servicio.registrarAcceso("u-medico", "informe/1", "CONSULTAR", AHORA);

        List<RegistroAuditoria> pistas = servicio.consultarPistas(administrador,
                new FiltroAuditoria(null, "PACIENTE", null, null, null));

        assertEquals(1, pistas.size());
        assertEquals("paciente/1", pistas.get(0).recurso());
    }

    @Test
    @DisplayName("TC-CU-19-14 - Filtrar por acción")
    void filtrarPorAccion() {
        servicio.registrarAcceso("u-medico", "paciente/1", "CONSULTAR", AHORA);
        servicio.registrarAcceso("u-medico", "paciente/1", "MODIFICAR", AHORA);

        List<RegistroAuditoria> pistas = servicio.consultarPistas(administrador,
                new FiltroAuditoria(null, null, "CONSULTAR", null, null));

        assertEquals(1, pistas.size());
        assertEquals("CONSULTAR", pistas.get(0).accion());
    }

    @Test
    @DisplayName("TC-CU-19-15 - Filtrar por rango inclusivo")
    void filtrarPorRango() {
        servicio.registrarAcceso("u-medico", "paciente/1", "CONSULTAR", AHORA.minusSeconds(1800));
        servicio.registrarAcceso("u-medico", "paciente/2", "CONSULTAR", AHORA.plusSeconds(7200));

        List<RegistroAuditoria> pistas = servicio.consultarPistas(administrador,
                new FiltroAuditoria(null, null, null, AHORA.minusSeconds(3600),
                        AHORA.plusSeconds(3600)));

        assertEquals(1, pistas.size());
        assertEquals("paciente/1", pistas.get(0).recurso());
    }

    @Test
    @DisplayName("TC-CU-19-16 - Un rango invertido es rechazado")
    void rangoInvertido() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.consultarPistas(administrador,
                new FiltroAuditoria(null, null, null, AHORA, AHORA.minusSeconds(3600))));
    }

    @Test
    @DisplayName("TC-CU-19-17 - La consulta registra su propio acceso")
    void consultaAuditaSuAcceso() {
        servicio.consultarPistas(administrador, FiltroAuditoria.todo());

        List<RegistroAuditoria> pistas = servicio.consultarPistas(administrador,
                FiltroAuditoria.todo());

        assertTrue(pistas.stream().anyMatch(p -> "u-admin".equals(p.usuarioId())
                && "auditoria".equals(p.recurso()) && "CONSULTAR".equals(p.accion())));
    }

    @Test
    @DisplayName("TC-CU-19-18 - Un filtro en blanco no filtra")
    void filtroEnBlanco() {
        servicio.registrarAcceso("u-medico", "paciente/1", "CONSULTAR", AHORA);
        servicio.registrarAcceso("u-adm", "paciente/2", "CONSULTAR", AHORA);

        assertEquals(2, servicio.consultarPistas(administrador,
                new FiltroAuditoria(" ", " ", " ", null, null)).size());
    }

    @Test
    @DisplayName("TC-CU-19-19 - El médico no consulta la auditoría")
    void medicoNoConsulta() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.consultarPistas(medico, FiltroAuditoria.todo()));
    }

    @Test
    @DisplayName("TC-CU-19-20 - El administrativo no consulta la auditoría")
    void administrativoNoConsulta() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.consultarPistas(administrativo, FiltroAuditoria.todo()));
    }

    @Test
    @DisplayName("TC-CU-19-21 - Un administrador inactivo no consulta")
    void administradorInactivo() {
        Usuario adminInactivo = new Usuario("u-admin-x", "u-admin-x", "Admin X",
                java.util.Set.of(Rol.ADMINISTRADOR_SISTEMA), false);

        assertThrows(AccesoDenegado.class,
                () -> servicio.consultarPistas(adminInactivo, FiltroAuditoria.todo()));
    }

    @Test
    @DisplayName("TC-CU-19-22 - Una sesión nula es rechazada")
    void sesionNula() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.consultarPistas(null, FiltroAuditoria.todo()));
    }

    @Test
    @DisplayName("TC-CU-19-23 - La retención descarta pistas antiguas")
    void retencionDescarta() {
        servicio.registrarAcceso("u-medico", "paciente/1", "CONSULTAR", AHORA.minus(Duration.ofDays(200)));

        assertTrue(consultarTodas().isEmpty());
    }

    @Test
    @DisplayName("TC-CU-19-24 - La retención conserva pistas recientes")
    void retencionConserva() {
        servicio.registrarAcceso("u-medico", "paciente/1", "CONSULTAR", AHORA.minus(Duration.ofDays(10)));

        assertEquals(1, consultarTodas().size());
    }

    private List<RegistroAuditoria> consultarTodas() {
        return servicio.consultarPistas(administrador, FiltroAuditoria.todo());
    }
}
