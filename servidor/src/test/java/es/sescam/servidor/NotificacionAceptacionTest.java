package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoNotificacion;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.integracion.stubs.notificaciones.ProveedorNotificacionesStub;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.InformeClinicoRepositoryMemoria;
import es.sescam.servidor.repository.NotificacionRepositoryMemoria;
import es.sescam.servidor.repository.PacienteRepositoryMemoria;
import es.sescam.servidor.repository.PoliticaNotificacionStub;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.NotificacionService;
import es.sescam.servidor.service.NotificacionServiceImpl;

/**
 * Prueba de aceptación del CU-02 con repositorios reales en memoria, proveedor
 * simulado y auditoría stub.
 */
class NotificacionAceptacionTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 29);
    private static final LocalDate MANANA = HOY.plusDays(1);

    private NotificacionRepositoryMemoria notificacionRepository;
    private ProveedorNotificacionesStub proveedor;
    private CitaRepositoryMemoria citaRepository;
    private AuditoriaStub auditoria;
    private NotificacionService servicio;
    private Usuario administrativo;
    private Usuario usuarioPaciente;
    private Paciente paciente;
    private Doctor doctor;

    @BeforeEach
    void setUp() {
        notificacionRepository = new NotificacionRepositoryMemoria();
        proveedor = new ProveedorNotificacionesStub();
        citaRepository = new CitaRepositoryMemoria();
        auditoria = new AuditoriaStub();
        PacienteRepositoryMemoria pacienteRepository = new PacienteRepositoryMemoria();

        paciente = pacienteRepository.save(new Paciente(null, "Ana", "Lopez", "00000001A", null,
                "600000001", "paciente@example.invalid", "Calle 1", "HC1"));
        doctor = new Doctor(1L, "Marta", "Ruiz", "00000003C", "COL-1", "Radiología",
                "600000003", "medico@example.invalid");
        administrativo = new Usuario("adm-1", "adm", "Adm", EnumSet.of(Rol.ADMINISTRATIVO));
        usuarioPaciente = new Usuario("pac-1", "pac", "Pac", "00000001A",
                EnumSet.of(Rol.PACIENTE));
        servicio = new NotificacionServiceImpl(notificacionRepository,
                new PoliticaNotificacionStub(), citaRepository,
                new SolicitudPruebaRepositoryMemoria(), new InformeClinicoRepositoryMemoria(),
                pacienteRepository, proveedor, auditoria);
    }

    @Test
    void flujoRecordatorioEnvioYConsultaDelHistoricoDelPaciente() {
        Cita cita = citaRepository.save(new Cita(null, MANANA, LocalTime.of(9, 30), "CONFIRMADA",
                paciente, doctor));

        List<Notificacion> recordatorios = servicio.procesarRecordatorios(administrativo, HOY);

        assertEquals(1, recordatorios.size());
        Notificacion recordatorio = recordatorios.get(0);
        assertEquals(EstadoNotificacion.ENVIADA, recordatorio.getEstado());
        assertEquals(cita.getId(), recordatorio.getReferenciaId());
        assertEquals(1, proveedor.getEnviadas().size());

        List<Notificacion> historico = servicio.listarPorPaciente(usuarioPaciente,
                paciente.getId());
        assertEquals(1, historico.size());
        assertEquals(recordatorio.getId(), historico.get(0).getId());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("RECORDATORIOS")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("LECTURA")));
    }

    @Test
    void flujoFalloDeEntregaReintentoYEnvioCorrecto() {
        citaRepository.save(new Cita(null, MANANA, LocalTime.of(10, 0), "CONFIRMADA", paciente,
                doctor));
        proveedor.marcarDestinoFallido(paciente.getEmail());

        Notificacion fallida = servicio.procesarRecordatorios(administrativo, HOY).get(0);
        assertEquals(EstadoNotificacion.FALLIDA, fallida.getEstado());
        assertEquals(1, fallida.getIntentos());
        assertEquals(1, notificacionRepository.findByEstado(EstadoNotificacion.FALLIDA).size());

        proveedor.limpiarDestinosFallidos();
        Notificacion reenviada = servicio.reintentar(administrativo, fallida.getId());

        assertEquals(EstadoNotificacion.ENVIADA, reenviada.getEstado());
        assertEquals(2, reenviada.getIntentos());
        assertTrue(notificacionRepository.findByEstado(EstadoNotificacion.FALLIDA).isEmpty());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("REINTENTO")));
    }

    @Test
    void elReintentoMasivoReenviaLasNotificacionesFallidasPendientes() {
        citaRepository.save(new Cita(null, MANANA, LocalTime.of(11, 0), "CONFIRMADA", paciente,
                doctor));
        proveedor.marcarDestinoFallido(paciente.getEmail());
        servicio.procesarRecordatorios(administrativo, HOY);

        proveedor.limpiarDestinosFallidos();

        assertEquals(1, servicio.reintentarPendientes(administrativo));
        assertTrue(notificacionRepository.findByEstado(EstadoNotificacion.FALLIDA).isEmpty());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("REINTENTOS_PENDIENTES")));
    }

    @Test
    void laAuditoriaRegistraTodosLosAccesosDelFlujo() {
        citaRepository.save(new Cita(null, MANANA, LocalTime.of(12, 0), "CONFIRMADA", paciente,
                doctor));
        servicio.procesarRecordatorios(administrativo, HOY);
        servicio.listarPorPaciente(usuarioPaciente, paciente.getId());

        assertTrue(auditoria.getEventos().size() >= 2);
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("RECORDATORIOS")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("LECTURA")));
    }
}
