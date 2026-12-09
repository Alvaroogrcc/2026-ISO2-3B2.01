package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.catalogo.CatalogoPruebasStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.EstadisticasGlobales;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.DoctorRepositoryMemoria;
import es.sescam.servidor.repository.InformeClinicoRepositoryMemoria;
import es.sescam.servidor.repository.ListaEsperaRepositoryMemoria;
import es.sescam.servidor.repository.NotificacionRepositoryMemoria;
import es.sescam.servidor.repository.PacienteRepositoryMemoria;
import es.sescam.servidor.repository.SeguimientoRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.repository.UsuarioRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.EstadisticaGlobalService;
import es.sescam.servidor.service.EstadisticaGlobalServiceImpl;

/**
 * Aceptación CU-21: estadísticas globales y reportes consolidados.
 */
class CU21EstadisticaGlobalAceptacionTest {

    private static final LocalDate DESDE = LocalDate.of(2026, 11, 1);
    private static final LocalDate HASTA = LocalDate.of(2026, 11, 30);

    private AuditoriaStub auditoria;
    private EstadisticaGlobalService servicio;
    private Usuario administrador;

    @BeforeEach
    void setUp() {
        PacienteRepositoryMemoria pacientes = new PacienteRepositoryMemoria();
        DoctorRepositoryMemoria doctores = new DoctorRepositoryMemoria();
        UsuarioRepositoryMemoria usuarios = new UsuarioRepositoryMemoria();
        SolicitudPruebaRepositoryMemoria solicitudes = new SolicitudPruebaRepositoryMemoria();
        CitaRepositoryMemoria citas = new CitaRepositoryMemoria();
        InformeClinicoRepositoryMemoria informes = new InformeClinicoRepositoryMemoria();
        NotificacionRepositoryMemoria notificaciones = new NotificacionRepositoryMemoria();
        ListaEsperaRepositoryMemoria listas = new ListaEsperaRepositoryMemoria();
        SeguimientoRepositoryMemoria seguimientos = new SeguimientoRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new EstadisticaGlobalServiceImpl(pacientes, doctores, usuarios, solicitudes,
                citas, informes, notificaciones, listas, seguimientos, new CatalogoPruebasStub(),
                auditoria);

        pacientes.save(new Paciente(1L, "Ana", "Lopez", "00000001A", null, "600000001",
                "paciente@example.invalid", "Calle Ficticia, 1", "HC-DEMO-0001"));
        administrador = SoporteAceptacion.usuario("u-admin-1", Rol.ADMINISTRADOR_SISTEMA);
        usuarios.save(administrador);
    }

    @Test
    void elAdministradorConsultaYExportaElReporteConsolidado() {
        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, null, null, null);

        assertEquals(1, estadisticas.getFilas().stream()
                .filter(fila -> "PACIENTES".equals(fila.getModulo()))
                .findFirst().orElseThrow().getCantidad());

        String csv = servicio.exportar(administrador, estadisticas);
        assertTrue(csv.startsWith("Modulo;Rol;TipoPrueba;Estado;Cantidad"));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("|ESTADISTICAS")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("|EXPORTACION_ESTADISTICAS")));
    }

    @Test
    void soloElAdministradorAccedeYSeValidanPeriodoYFiltros() {
        Usuario administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
        Usuario medico = SoporteAceptacion.usuario("u-med-1", Rol.MEDICO);

        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerEstadisticas(administrativo, DESDE, HASTA, null, null,
                        null));
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerEstadisticas(medico, DESDE, HASTA, null, null, null));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.obtenerEstadisticas(administrador, HASTA, DESDE, null, null,
                        null));
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerEstadisticas(null, DESDE, HASTA, null, null, null));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.exportar(administrador, null));
        assertThrows(AccesoDenegado.class,
                () -> servicio.exportar(administrativo, new EstadisticasGlobales()));
    }
}
