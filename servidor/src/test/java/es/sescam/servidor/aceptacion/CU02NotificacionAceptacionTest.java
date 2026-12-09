package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoInforme;
import es.sescam.servidor.model.EstadoNotificacion;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoNotificacion;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.notificaciones.ProveedorNotificacionesStub;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.InformeClinicoRepositoryMemoria;
import es.sescam.servidor.repository.NotificacionRepositoryMemoria;
import es.sescam.servidor.repository.PacienteRepositoryMemoria;
import es.sescam.servidor.repository.PoliticaNotificacionStub;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.NotificacionServiceImpl;

/**
 * Aceptación CU-02: notificaciones y recordatorios automáticos.
 */
class CU02NotificacionAceptacionTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 29);
    private static final LocalDate MANANA = HOY.plusDays(1);

    private NotificacionRepositoryMemoria notificaciones;
    private CitaRepositoryMemoria citas;
    private SolicitudPruebaRepositoryMemoria solicitudes;
    private InformeClinicoRepositoryMemoria informes;
    private ProveedorNotificacionesStub proveedor;
    private NotificacionServiceImpl servicio;
    private AuditoriaStub auditoria;
    private Paciente paciente;
    private Doctor doctor;
    private SolicitudPrueba solicitudConPreparacion;
    private InformeClinico informe;
    private Usuario administrativo;
    private Usuario administradorSistema;
    private Usuario medico;
    private Usuario pacienteSesion;

    @BeforeEach
    void setUp() {
        notificaciones = new NotificacionRepositoryMemoria();
        citas = new CitaRepositoryMemoria();
        solicitudes = new SolicitudPruebaRepositoryMemoria();
        informes = new InformeClinicoRepositoryMemoria();
        PacienteRepositoryMemoria pacientes = new PacienteRepositoryMemoria();
        proveedor = new ProveedorNotificacionesStub();
        auditoria = new AuditoriaStub();
        servicio = new NotificacionServiceImpl(notificaciones, new PoliticaNotificacionStub(), citas,
                solicitudes, informes, pacientes, proveedor, auditoria);

        paciente = pacientes.save(new Paciente(null, "Ana", "Lopez", "00000001A", null,
                "600000001", "paciente@example.invalid", "Calle Ficticia, 1", "HC-DEMO-0001"));
        doctor = SoporteAceptacion.doctor(1L, "00000002B");

        TipoPrueba tipo = new TipoPrueba(10L, "TAC abdominal", null, "Sala TAC", 30,
                "Ayuno de 6 horas", false, false, null, Prioridad.ORDINARIA, false);
        solicitudConPreparacion = solicitudes.save(new SolicitudPrueba(null, Instant.now(),
                Prioridad.ORDINARIA, "Indicación clínica", "Justificación clínica",
                EstadoSolicitud.PENDIENTE, paciente, doctor, tipo, false, "Ayuno de 6 horas",
                false, false, "v1", "medico-demo"));
        informe = informes.save(new InformeClinico(null, Instant.now(), "Sin hallazgos",
                "Normal", EstadoInforme.FIRMADO, solicitudConPreparacion, paciente, doctor));

        administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
        administradorSistema = SoporteAceptacion.usuario("u-admin-1", Rol.ADMINISTRADOR_SISTEMA);
        medico = SoporteAceptacion.usuario("u-med-1", Rol.MEDICO);
        pacienteSesion = SoporteAceptacion.usuarioConDni("u-pac-1", "00000001A", Rol.PACIENTE);
    }

    @Test
    void procesaRecordatoriosUnaSolaVezYAudita() {
        Cita cita = citas.save(new Cita(null, MANANA, LocalTime.of(9, 0), "CONFIRMADA",
                paciente, doctor));

        List<Notificacion> procesadas = servicio.procesarRecordatorios(administrativo, HOY);

        assertEquals(1, procesadas.size());
        Notificacion recordatorio = procesadas.get(0);
        assertEquals(TipoNotificacion.RECORDATORIO_CITA, recordatorio.getTipo());
        assertEquals(EstadoNotificacion.ENVIADA, recordatorio.getEstado());
        assertEquals(paciente.getEmail(), recordatorio.getDestinatario());
        assertEquals(cita.getId(), recordatorio.getReferenciaId());
        assertEquals(1, proveedor.getEnviadas().size());

        assertTrue(servicio.procesarRecordatorios(administrativo, HOY).isEmpty());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("RECORDATORIOS")));
    }

    @Test
    void enviaPreparacionYAvisoDeInformeAlPaciente() {
        Notificacion preparacion = servicio.enviarPreparacion(medico,
                solicitudConPreparacion.getId());
        assertEquals(TipoNotificacion.PREPARACION_PRUEBA, preparacion.getTipo());
        assertEquals(EstadoNotificacion.ENVIADA, preparacion.getEstado());

        Notificacion aviso = servicio.notificarInformeDisponible(medico, informe.getId());
        assertEquals(TipoNotificacion.INFORME_DISPONIBLE, aviso.getTipo());
        assertEquals(EstadoNotificacion.ENVIADA, aviso.getEstado());

        assertEquals(2, servicio.listarPorPaciente(pacienteSesion, paciente.getId()).size());
        assertEquals(2, servicio.listarPorPaciente(administradorSistema, paciente.getId()).size());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("INFORME_DISPONIBLE")));
    }

    @Test
    void aplicaElControlDeAccesoYLasValidaciones() {
        Usuario pacienteAjeno = SoporteAceptacion.usuarioConDni("u-pac-2", "00000009Z",
                Rol.PACIENTE);

        assertThrows(AccesoDenegado.class,
                () -> servicio.procesarRecordatorios(medico, HOY));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.procesarRecordatorios(administrativo, null));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(medico, paciente.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(pacienteAjeno, paciente.getId()));

        SolicitudPrueba sinPreparacion = solicitudes.save(new SolicitudPrueba(null, Instant.now(),
                Prioridad.ORDINARIA, "Indicación", "Justificación", EstadoSolicitud.PENDIENTE,
                paciente, doctor, null, false, null, false, false, "v1", "medico-demo"));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.enviarPreparacion(medico, sinPreparacion.getId()));
    }
}
