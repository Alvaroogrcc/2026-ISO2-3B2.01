package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.EnumSet;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.catalogo.CatalogoPruebasStub;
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

class EstadisticaGlobalAceptacionTest {

    @Test
    void elAdministradorConsultaYExportaElReporteConsolidado() {
        PacienteRepositoryMemoria pacientes = new PacienteRepositoryMemoria();
        DoctorRepositoryMemoria doctores = new DoctorRepositoryMemoria();
        UsuarioRepositoryMemoria usuarios = new UsuarioRepositoryMemoria();
        SolicitudPruebaRepositoryMemoria solicitudes = new SolicitudPruebaRepositoryMemoria();
        CitaRepositoryMemoria citas = new CitaRepositoryMemoria();
        InformeClinicoRepositoryMemoria informes = new InformeClinicoRepositoryMemoria();
        NotificacionRepositoryMemoria notificaciones = new NotificacionRepositoryMemoria();
        ListaEsperaRepositoryMemoria listas = new ListaEsperaRepositoryMemoria();
        SeguimientoRepositoryMemoria seguimientos = new SeguimientoRepositoryMemoria();
        AuditoriaStub auditoria = new AuditoriaStub();
        EstadisticaGlobalService servicio = new EstadisticaGlobalServiceImpl(pacientes, doctores,
                usuarios, solicitudes, citas, informes, notificaciones, listas, seguimientos,
                new CatalogoPruebasStub(), auditoria);

        Paciente paciente = new Paciente();
        paciente.setId(1L);
        paciente.setDni("00000001A");
        paciente.setNombre("Paciente");
        paciente.setApellidos("Demo");
        pacientes.save(paciente);
        Usuario administrador = new Usuario("u-admin", "admin", "Administrador",
                EnumSet.of(Rol.ADMINISTRADOR_SISTEMA));
        usuarios.save(administrador);

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador,
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null, null, null);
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
}
