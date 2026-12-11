package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.integracion.stubs.notificaciones.ProveedorNotificacionesStub;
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
    @DisplayName("TC-CU-02-01 - Un recordatorio por cita, sin duplicados, con auditoría")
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
    @DisplayName("TC-CU-02-02 - El administrador del sistema también procesa recordatorios")
    void administradorSistemaProcesaRecordatorios() {
        citas.save(new Cita(null, MANANA, LocalTime.of(9, 0), "CONFIRMADA", paciente, doctor));

        List<Notificacion> procesadas =
                servicio.procesarRecordatorios(administradorSistema, HOY);

        assertEquals(1, procesadas.size());
        assertEquals(EstadoNotificacion.ENVIADA, procesadas.get(0).getEstado());
    }

    @Test
    @DisplayName("TC-CU-02-03 - El médico no puede procesar recordatorios")
    void medicoNoProcesaRecordatorios() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.procesarRecordatorios(medico, HOY));
        assertTrue(notificaciones.findAll().isEmpty());
    }

    @Test
    @DisplayName("TC-CU-02-04 - Fecha de referencia nula")
    void fechaNulaRechazada() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.procesarRecordatorios(administrativo, null));
    }

    @Test
    @DisplayName("TC-CU-02-05 - Una cita cancelada no genera recordatorio")
    void citaCanceladaNoGeneraRecordatorio() {
        citas.save(new Cita(null, MANANA, LocalTime.of(9, 0), "CANCELADA", paciente, doctor));

        assertTrue(servicio.procesarRecordatorios(administrativo, HOY).isEmpty());
        assertTrue(notificaciones.findAll().isEmpty());
    }

    @Test
    @DisplayName("TC-CU-02-06 - El médico envía la preparación previa")
    void medicoEnviaPreparacion() {
        Notificacion preparacion = servicio.enviarPreparacion(medico,
                solicitudConPreparacion.getId());

        assertEquals(TipoNotificacion.PREPARACION_PRUEBA, preparacion.getTipo());
        assertEquals(EstadoNotificacion.ENVIADA, preparacion.getEstado());
    }

    @Test
    @DisplayName("TC-CU-02-07 - El administrativo envía la preparación previa")
    void administrativoEnviaPreparacion() {
        Notificacion preparacion = servicio.enviarPreparacion(administrativo,
                solicitudConPreparacion.getId());

        assertEquals(TipoNotificacion.PREPARACION_PRUEBA, preparacion.getTipo());
        assertEquals(EstadoNotificacion.ENVIADA, preparacion.getEstado());
    }

    @Test
    @DisplayName("TC-CU-02-08 - Una prueba sin preparación previa no se notifica")
    void pruebaSinPreparacionNoSeNotifica() {
        SolicitudPrueba sinPreparacion = solicitudes.save(new SolicitudPrueba(null, Instant.now(),
                Prioridad.ORDINARIA, "Indicación", "Justificación", EstadoSolicitud.PENDIENTE,
                paciente, doctor, null, false, null, false, false, "v1", "medico-demo"));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.enviarPreparacion(medico, sinPreparacion.getId()));
    }

    @Test
    @DisplayName("TC-CU-02-09 - Identificador de solicitud nulo")
    void solicitudNulaRechazada() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.enviarPreparacion(medico, null));
    }

    @Test
    @DisplayName("TC-CU-02-10 - Aviso de informe disponible al paciente")
    void notificaInformeDisponible() {
        Notificacion aviso = servicio.notificarInformeDisponible(medico, informe.getId());

        assertEquals(TipoNotificacion.INFORME_DISPONIBLE, aviso.getTipo());
        assertEquals(EstadoNotificacion.ENVIADA, aviso.getEstado());
        assertEquals(paciente.getEmail(), aviso.getDestinatario());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("INFORME_DISPONIBLE")));
    }

    @Test
    @DisplayName("TC-CU-02-11 - El paciente consulta su propio histórico")
    void pacienteConsultaSuHistorico() {
        servicio.enviarPreparacion(medico, solicitudConPreparacion.getId());
        servicio.notificarInformeDisponible(medico, informe.getId());

        assertEquals(2, servicio.listarPorPaciente(pacienteSesion, paciente.getId()).size());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("notificaciones/paciente/")));
    }

    @Test
    @DisplayName("TC-CU-02-12 - El administrador consulta cualquier histórico")
    void administradorConsultaHistorico() {
        servicio.enviarPreparacion(medico, solicitudConPreparacion.getId());
        servicio.notificarInformeDisponible(medico, informe.getId());

        assertEquals(2, servicio.listarPorPaciente(administradorSistema, paciente.getId()).size());
    }

    @Test
    @DisplayName("TC-CU-02-13 - El médico no consulta el histórico de notificaciones")
    void medicoNoConsultaHistorico() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(medico, paciente.getId()));
    }

    @Test
    @DisplayName("TC-CU-02-14 - Un paciente no consulta el histórico de otro paciente")
    void pacienteNoConsultaHistoricoAjeno() {
        Usuario pacienteAjeno = SoporteAceptacion.usuarioConDni("u-pac-2", "00000009Z",
                Rol.PACIENTE);

        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(pacienteAjeno, paciente.getId()));
    }

    @Test
    @DisplayName("TC-CU-02-15 - Identificador de paciente nulo en el histórico")
    void pacienteNuloEnHistoricoRechazado() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarPorPaciente(pacienteSesion, null));
    }

    @Test
    @DisplayName("TC-CU-02-16 - Reintento de una notificación fallida")
    void reintentaNotificacionFallida() {
        citas.save(new Cita(null, MANANA, LocalTime.of(9, 0), "CONFIRMADA", paciente, doctor));
        proveedor.marcarDestinoFallido(paciente.getEmail());
        Notificacion fallida = servicio.procesarRecordatorios(administrativo, HOY).get(0);
        assertEquals(EstadoNotificacion.FALLIDA, fallida.getEstado());
        assertEquals(1, fallida.getIntentos());

        proveedor.limpiarDestinosFallidos();
        Notificacion recuperada = servicio.reintentar(administrativo, fallida.getId());

        assertEquals(EstadoNotificacion.ENVIADA, recuperada.getEstado());
        assertEquals(2, recuperada.getIntentos());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("REINTENTO")));
    }

    @Test
    @DisplayName("TC-CU-02-17 - No se reintenta una notificación no fallida")
    void noReintentaNotificacionEnviada() {
        citas.save(new Cita(null, MANANA, LocalTime.of(9, 0), "CONFIRMADA", paciente, doctor));
        Notificacion enviada = servicio.procesarRecordatorios(administrativo, HOY).get(0);
        assertEquals(EstadoNotificacion.ENVIADA, enviada.getEstado());

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reintentar(administrativo, enviada.getId()));
    }

    @Test
    @DisplayName("TC-CU-02-18 - Reintento masivo de notificaciones pendientes")
    void reintentaPendientes() {
        citas.save(new Cita(null, MANANA, LocalTime.of(9, 0), "CONFIRMADA", paciente, doctor));
        proveedor.marcarDestinoFallido(paciente.getEmail());
        servicio.procesarRecordatorios(administrativo, HOY);

        proveedor.limpiarDestinosFallidos();
        assertEquals(1, servicio.reintentarPendientes(administrativo));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("REINTENTOS_PENDIENTES")));
    }
}
