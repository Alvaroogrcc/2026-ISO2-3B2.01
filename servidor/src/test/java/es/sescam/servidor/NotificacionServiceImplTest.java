package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.CanalNotificacion;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoInforme;
import es.sescam.servidor.model.EstadoNotificacion;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.PoliticaNotificacion;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoNotificacion;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.notificaciones.ProveedorNotificacionesStub;
import es.sescam.servidor.repository.CitaRepository;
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
 * Pruebas unitarias de las reglas de negocio de notificaciones (CU-02).
 */
class NotificacionServiceImplTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 29);
    private static final LocalDate OBJETIVO = HOY.plusDays(1);

    private NotificacionRepositoryMemoria notificacionRepository;
    private PoliticaNotificacionStub politicaRepository;
    private CitaRepositoryMemoria citaRepository;
    private SolicitudPruebaRepositoryMemoria solicitudRepository;
    private InformeClinicoRepositoryMemoria informeRepository;
    private PacienteRepositoryMemoria pacienteRepository;
    private ProveedorNotificacionesStub proveedor;
    private AuditoriaStub auditoria;
    private NotificacionServiceImpl servicio;

    private Paciente paciente;
    private Paciente otroPaciente;
    private Doctor doctor;
    private SolicitudPrueba solicitudConPreparacion;
    private SolicitudPrueba solicitudSinPreparacion;
    private InformeClinico informe;

    private Usuario administrativo;
    private Usuario administradorSistema;
    private Usuario medico;
    private Usuario usuarioPaciente;
    private Usuario pacienteSinDni;
    private Usuario pacienteAjeno;

    @BeforeEach
    void setUp() {
        notificacionRepository = new NotificacionRepositoryMemoria();
        politicaRepository = new PoliticaNotificacionStub();
        citaRepository = new CitaRepositoryMemoria();
        solicitudRepository = new SolicitudPruebaRepositoryMemoria();
        informeRepository = new InformeClinicoRepositoryMemoria();
        pacienteRepository = new PacienteRepositoryMemoria();
        proveedor = new ProveedorNotificacionesStub();
        auditoria = new AuditoriaStub();

        paciente = pacienteRepository.save(new Paciente(null, "Ana", "Lopez", "00000001A", null,
                "600000001", "paciente@example.invalid", "Calle 1", "HC1"));
        otroPaciente = pacienteRepository.save(new Paciente(null, "Luis", "Gomez", "00000002B",
                null, "600000002", "otro@example.invalid", "Calle 2", "HC2"));
        doctor = new Doctor(1L, "Marta", "Ruiz", "00000003C", "COL-1", "Radiología",
                "600000003", "medico@example.invalid");

        TipoPrueba conPreparacion = new TipoPrueba(10L, "TAC abdominal", null, "Sala", 30,
                "Ayuno de 6 horas", true, false, null, Prioridad.ORDINARIA, false);
        TipoPrueba sinPreparacion = new TipoPrueba(11L, "Radiografía", null, "Sala", 10,
                "  ", false, false, null, Prioridad.ORDINARIA, false);
        solicitudConPreparacion = solicitudRepository.save(solicitud(paciente, conPreparacion,
                "Ayuno de 6 horas"));
        solicitudSinPreparacion = solicitudRepository.save(solicitud(paciente, sinPreparacion,
                null));
        informe = informeRepository.save(new InformeClinico(null, Instant.now(), "Contenido",
                "Conclusión", EstadoInforme.BORRADOR, solicitudConPreparacion, paciente, doctor));

        administrativo = new Usuario("adm-1", "adm", "Adm",
                EnumSet.of(Rol.ADMINISTRATIVO));
        administradorSistema = new Usuario("admin-1", "admin", "Admin",
                EnumSet.of(Rol.ADMINISTRADOR_SISTEMA));
        medico = new Usuario("med-1", "med", "Med", EnumSet.of(Rol.MEDICO));
        usuarioPaciente = new Usuario("pac-1", "pac", "Pac", "00000001A",
                EnumSet.of(Rol.PACIENTE));
        pacienteSinDni = new Usuario("pac-2", "pac2", "Pac 2", EnumSet.of(Rol.PACIENTE));
        pacienteAjeno = new Usuario("pac-3", "pac3", "Pac 3", "99999999Z",
                EnumSet.of(Rol.PACIENTE));

        servicio = new NotificacionServiceImpl(notificacionRepository, politicaRepository,
                citaRepository, solicitudRepository, informeRepository, pacienteRepository,
                proveedor, auditoria);
    }

    @Test
    void procesarRecordatoriosNotificaSoloLasCitasNoCanceladasDeLaFechaObjetivo() {
        Cita valida = citaRepository.save(cita(OBJETIVO, "CONFIRMADA", paciente));
        citaRepository.save(cita(OBJETIVO, "CANCELADA", paciente));
        citaRepository.save(cita(OBJETIVO.plusDays(1), "CONFIRMADA", paciente));
        Cita otra = citaRepository.save(cita(OBJETIVO, "PENDIENTE", otroPaciente));

        List<Notificacion> procesadas = servicio.procesarRecordatorios(administrativo, HOY);

        assertEquals(2, procesadas.size());
        assertEquals(2, proveedor.getEnviadas().size());
        assertEquals(2, notificacionRepository.findAll().size());
        for (Notificacion notificacion : procesadas) {
            assertEquals(TipoNotificacion.RECORDATORIO_CITA, notificacion.getTipo());
            assertEquals(CanalNotificacion.EMAIL, notificacion.getCanal());
            assertEquals(EstadoNotificacion.ENVIADA, notificacion.getEstado());
            assertEquals(1, notificacion.getIntentos());
            assertNotNull(notificacion.getFechaCreacion());
            assertNotNull(notificacion.getFechaEnvio());
            assertNull(notificacion.getError());
        }
        assertEquals(List.of(valida.getId(), otra.getId()),
                procesadas.stream().map(Notificacion::getReferenciaId).sorted().toList());
        assertTrue(procesadas.get(0).getMensaje().contains("30/11/2026"));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("RECORDATORIOS")));
    }

    @Test
    void procesarRecordatoriosEsIdempotentePorPacienteTipoYReferencia() {
        citaRepository.save(cita(OBJETIVO, "CONFIRMADA", paciente));

        assertEquals(1, servicio.procesarRecordatorios(administrativo, HOY).size());
        assertTrue(servicio.procesarRecordatorios(administrativo, HOY).isEmpty());
        assertEquals(1, notificacionRepository.findAll().size());
    }

    @Test
    void procesarRecordatoriosSoloEvitaDuplicadosExactos() {
        Cita cita = citaRepository.save(cita(OBJETIVO, "CONFIRMADA", paciente));
        Notificacion otroTipo = notificacion(paciente, EstadoNotificacion.PENDIENTE, 0);
        otroTipo.setTipo(TipoNotificacion.PREPARACION_PRUEBA);
        otroTipo.setReferenciaId(cita.getId());
        notificacionRepository.save(otroTipo);
        Notificacion otraReferencia = notificacion(paciente, EstadoNotificacion.PENDIENTE, 0);
        otraReferencia.setReferenciaId(999L);
        notificacionRepository.save(otraReferencia);
        Notificacion sinPaciente = new Notificacion();
        sinPaciente.setTipo(TipoNotificacion.RECORDATORIO_CITA);
        sinPaciente.setReferenciaId(cita.getId());
        notificacionRepository.save(sinPaciente);

        assertEquals(1, servicio.procesarRecordatorios(administrativo, HOY).size());
        assertEquals(4, notificacionRepository.findAll().size());
    }

    @Test
    void procesarRecordatoriosRequiereRolAdminYFecha() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.procesarRecordatorios(medico, HOY));
        assertThrows(AccesoDenegado.class,
                () -> servicio.procesarRecordatorios(null, HOY));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.procesarRecordatorios(administrativo, null));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    void procesarRecordatoriosPermiteAlAdministradorDelSistema() {
        citaRepository.save(cita(OBJETIVO, "CONFIRMADA", paciente));

        assertEquals(1, servicio.procesarRecordatorios(administradorSistema, HOY).size());
    }

    @Test
    void procesarRecordatoriosFallaSinPoliticaActiva() {
        desactivarPoliticas();

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.procesarRecordatorios(administrativo, HOY));
    }

    @Test
    void procesarRecordatoriosUsaTelefonoCuandoLaPoliticaEsSms() {
        configurarPolitica(1, CanalNotificacion.SMS, 3, true);
        citaRepository.save(cita(OBJETIVO, "CONFIRMADA", paciente));

        Notificacion notificacion = servicio.procesarRecordatorios(administrativo, HOY).get(0);

        assertEquals("600000001", notificacion.getDestinatario());
        assertEquals(CanalNotificacion.SMS, notificacion.getCanal());
    }

    @Test
    void procesarRecordatoriosUsaIdentificadorPushCuandoLaPoliticaEsPush() {
        configurarPolitica(1, CanalNotificacion.PUSH, 3, true);
        citaRepository.save(cita(OBJETIVO, "CONFIRMADA", paciente));

        Notificacion notificacion = servicio.procesarRecordatorios(administrativo, HOY).get(0);

        assertEquals("paciente-" + paciente.getId(), notificacion.getDestinatario());
        assertEquals(CanalNotificacion.PUSH, notificacion.getCanal());
    }

    @Test
    void procesarRecordatoriosConCanalYDiasNulosUsaEmailYElDiaActual() {
        configurarPolitica(null, null, 3, true);
        citaRepository.save(cita(HOY, "CONFIRMADA", paciente));

        Notificacion notificacion = servicio.procesarRecordatorios(administrativo, HOY).get(0);

        assertEquals(CanalNotificacion.EMAIL, notificacion.getCanal());
        assertEquals(paciente.getEmail(), notificacion.getDestinatario());
    }

    @Test
    void procesarRecordatoriosIgnoraCitasSinPacienteYSinIdentificadorDePaciente() {
        citaRepository.save(cita(OBJETIVO, "CONFIRMADA", null));
        Paciente sinId = new Paciente();
        sinId.setEmail("sinid@example.invalid");
        citaRepository.save(cita(OBJETIVO, "CONFIRMADA", sinId));

        assertTrue(servicio.procesarRecordatorios(administrativo, HOY).isEmpty());
    }

    @Test
    void procesarRecordatoriosIgnoraElementosNulosDelRepositorioDeCitas() {
        Cita valida = citaRepository.save(cita(OBJETIVO, "CONFIRMADA", paciente));
        NotificacionServiceImpl servicioConCitaNula = new NotificacionServiceImpl(
                notificacionRepository, politicaRepository,
                new CitaRepositoryConNulo(citaRepository, valida), solicitudRepository,
                informeRepository, pacienteRepository, proveedor, auditoria);

        assertEquals(1, servicioConCitaNula.procesarRecordatorios(administrativo, HOY).size());
    }

    @Test
    void procesarRecordatoriosMarcaFallidaCuandoElProveedorNoEntrega() {
        proveedor.marcarDestinoFallido(paciente.getEmail());
        citaRepository.save(cita(OBJETIVO, "CONFIRMADA", paciente));

        Notificacion notificacion = servicio.procesarRecordatorios(administrativo, HOY).get(0);

        assertEquals(EstadoNotificacion.FALLIDA, notificacion.getEstado());
        assertEquals(1, notificacion.getIntentos());
        assertNotNull(notificacion.getError());
        assertNull(notificacion.getFechaEnvio());
    }

    @Test
    void enviarPreparacionNotificaAlPacienteYAudita() {
        Notificacion notificacion = servicio.enviarPreparacion(medico,
                solicitudConPreparacion.getId());

        assertEquals(TipoNotificacion.PREPARACION_PRUEBA, notificacion.getTipo());
        assertEquals(CanalNotificacion.EMAIL, notificacion.getCanal());
        assertEquals(paciente.getEmail(), notificacion.getDestinatario());
        assertEquals(solicitudConPreparacion.getId(), notificacion.getReferenciaId());
        assertEquals(EstadoNotificacion.ENVIADA, notificacion.getEstado());
        assertTrue(notificacion.getMensaje().contains("Ayuno de 6 horas"));
        assertEquals(1, notificacionRepository.findAll().size());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("PREPARACION")));
    }

    @Test
    void enviarPreparacionPermiteAlPersonalAdministrativo() {
        assertEquals(EstadoNotificacion.ENVIADA,
                servicio.enviarPreparacion(administrativo, solicitudConPreparacion.getId())
                        .getEstado());
    }

    @Test
    void enviarPreparacionRechazaSolicitudSinPreparacionInexistenteONula() {
        SolicitudPrueba conPreparacionEnBlanco = solicitudRepository.save(solicitud(paciente,
                new TipoPrueba(13L, "TAC", null, "Sala", 30, "   ", false, false, null,
                        Prioridad.ORDINARIA, false), "   "));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.enviarPreparacion(medico, solicitudSinPreparacion.getId()));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.enviarPreparacion(medico, conPreparacionEnBlanco.getId()));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.enviarPreparacion(medico, null));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.enviarPreparacion(medico, 999L));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    void enviarPreparacionRechazaSolicitudSinPaciente() {
        SolicitudPrueba sinPaciente = solicitud(null, new TipoPrueba(12L, "TAC", null, "Sala",
                30, "Ayuno", false, false, null, Prioridad.ORDINARIA, false), "Ayuno");
        SolicitudPrueba guardada = solicitudRepository.save(sinPaciente);

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.enviarPreparacion(medico, guardada.getId()));
    }

    @Test
    void enviarPreparacionRechazaSolicitudConPacienteSinIdentificador() {
        Paciente sinId = new Paciente();
        sinId.setEmail("sinid@example.invalid");
        SolicitudPrueba guardada = solicitudRepository.save(solicitud(sinId,
                new TipoPrueba(14L, "TAC", null, "Sala", 30, "Ayuno", false, false, null,
                        Prioridad.ORDINARIA, false), "Ayuno"));

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.enviarPreparacion(medico, guardada.getId()));
    }

    @Test
    void enviarPreparacionRequiereRolMedicoOAdministrativo() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.enviarPreparacion(administradorSistema,
                        solicitudConPreparacion.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.enviarPreparacion(usuarioPaciente,
                        solicitudConPreparacion.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.enviarPreparacion(null, solicitudConPreparacion.getId()));
    }

    @Test
    void notificarInformeDisponibleGeneraLaNotificacionYAudita() {
        Notificacion notificacion = servicio.notificarInformeDisponible(medico, informe.getId());

        assertEquals(TipoNotificacion.INFORME_DISPONIBLE, notificacion.getTipo());
        assertEquals(paciente.getEmail(), notificacion.getDestinatario());
        assertEquals(informe.getId(), notificacion.getReferenciaId());
        assertEquals(EstadoNotificacion.ENVIADA, notificacion.getEstado());
        assertTrue(notificacion.getMensaje().contains("informe"));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("INFORME_DISPONIBLE")));
    }

    @Test
    void notificarInformeDisponiblePermiteAlPersonalAdministrativo() {
        assertEquals(EstadoNotificacion.ENVIADA, servicio.notificarInformeDisponible(
                administrativo, informe.getId()).getEstado());
    }

    @Test
    void notificarInformeRechazaIdentificadoresYRolesNoValidos() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.notificarInformeDisponible(medico, null));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.notificarInformeDisponible(medico, 999L));
        assertThrows(AccesoDenegado.class,
                () -> servicio.notificarInformeDisponible(administradorSistema, informe.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.notificarInformeDisponible(null, informe.getId()));
    }

    @Test
    void notificarInformeRechazaInformeSinPaciente() {
        InformeClinico sinPaciente = informeRepository.save(new InformeClinico(null, Instant.now(),
                "Contenido", "Conclusión", EstadoInforme.BORRADOR, solicitudConPreparacion, null,
                doctor));

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.notificarInformeDisponible(medico, sinPaciente.getId()));
    }

    @Test
    void notificarInformeRechazaInformeConPacienteSinIdentificador() {
        Paciente sinId = new Paciente();
        InformeClinico guardado = informeRepository.save(new InformeClinico(null, Instant.now(),
                "Contenido", "Conclusión", EstadoInforme.BORRADOR, solicitudConPreparacion, sinId,
                doctor));

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.notificarInformeDisponible(medico, guardado.getId()));
    }

    @Test
    void listarPorPacientePermiteAlPacienteConsultarSuPropioHistorico() {
        Notificacion notificacion = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.ENVIADA, 1));

        List<Notificacion> historico = servicio.listarPorPaciente(usuarioPaciente,
                paciente.getId());

        assertEquals(List.of(notificacion.getId()),
                historico.stream().map(Notificacion::getId).toList());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("LECTURA")));
    }

    @Test
    void listarPorPacientePermiteAlAdministradorConsultarCualquierPaciente() {
        notificacionRepository.save(notificacion(otroPaciente, EstadoNotificacion.ENVIADA, 1));

        assertEquals(1, servicio.listarPorPaciente(administradorSistema,
                otroPaciente.getId()).size());
    }

    @Test
    void listarPorPacienteRechazaPacienteAjenoSinDniYSinRolAutorizado() {
        Usuario pacienteDeOtro = new Usuario("pac-5", "pac5", "Pac 5", "00000002B",
                EnumSet.of(Rol.PACIENTE));

        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(pacienteAjeno, paciente.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(pacienteDeOtro, paciente.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(pacienteSinDni, paciente.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(new Usuario("pac-4", "pac4", "Pac 4",
                        "88888888X", EnumSet.of(Rol.PACIENTE)), paciente.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(medico, paciente.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(null, paciente.getId()));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    void listarPorPacienteRechazaIdentificadorNulo() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarPorPaciente(usuarioPaciente, null));
    }

    @Test
    void reintentarUnaNotificacionFallidaLaReenviaYAudita() {
        Notificacion fallida = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 1));

        Notificacion resultado = servicio.reintentar(administrativo, fallida.getId());

        assertSame(fallida, resultado);
        assertEquals(EstadoNotificacion.ENVIADA, resultado.getEstado());
        assertEquals(2, resultado.getIntentos());
        assertNotNull(resultado.getFechaEnvio());
        assertNull(resultado.getError());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("REINTENTO")));
    }

    @Test
    void reintentarMantieneElFalloSiElProveedorVuelveAFallar() {
        Notificacion fallida = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 1));
        proveedor.marcarDestinoFallido(fallida.getDestinatario());

        Notificacion resultado = servicio.reintentar(administrativo, fallida.getId());

        assertEquals(EstadoNotificacion.FALLIDA, resultado.getEstado());
        assertEquals(2, resultado.getIntentos());
        assertNotNull(resultado.getError());
    }

    @Test
    void reintentarRechazaNotificacionesNoFallidasAgotadasONulas() {
        Notificacion enviada = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.ENVIADA, 1));
        Notificacion agotada = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 3));
        Notificacion nula = new Notificacion();
        nula.setEstado(null);
        Notificacion sinEstado = notificacionRepository.save(nula);

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reintentar(administrativo, enviada.getId()));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reintentar(administrativo, agotada.getId()));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reintentar(administrativo, sinEstado.getId()));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reintentar(administrativo, null));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.reintentar(administrativo, 999L));
    }

    @Test
    void reintentarRequiereRolAdministrativo() {
        Notificacion fallida = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 1));

        assertThrows(AccesoDenegado.class,
                () -> servicio.reintentar(medico, fallida.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.reintentar(null, fallida.getId()));
    }

    @Test
    void reintentarFallaSinPoliticaActiva() {
        Notificacion fallida = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 1));
        desactivarPoliticas();

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.reintentar(administrativo, fallida.getId()));
    }

    @Test
    void reintentarTrataElMaximoDeIntentosNuloComoUno() {
        configurarPolitica(1, CanalNotificacion.EMAIL, null, true);
        Notificacion fallida = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 0));

        assertEquals(EstadoNotificacion.ENVIADA,
                servicio.reintentar(administrativo, fallida.getId()).getEstado());
        Notificacion otra = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 1));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reintentar(administrativo, otra.getId()));
    }

    @Test
    void reintentarPendientesReenviaSoloLasQueNoHanAgotadoLosIntentos() {
        Notificacion reenviable = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 1));
        Notificacion agotada = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 3));
        Notificacion enviada = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.ENVIADA, 1));

        int reenviadas = servicio.reintentarPendientes(administrativo);

        assertEquals(1, reenviadas);
        assertEquals(EstadoNotificacion.ENVIADA, reenviable.getEstado());
        assertEquals(2, reenviable.getIntentos());
        assertEquals(EstadoNotificacion.FALLIDA, agotada.getEstado());
        assertEquals(3, agotada.getIntentos());
        assertEquals(EstadoNotificacion.ENVIADA, enviada.getEstado());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("REINTENTOS_PENDIENTES")));
    }

    @Test
    void reintentarPendientesDevuelveCeroSiElProveedorSigueFallando() {
        Notificacion fallida = notificacionRepository.save(
                notificacion(paciente, EstadoNotificacion.FALLIDA, 1));
        proveedor.marcarDestinoFallido(fallida.getDestinatario());

        assertEquals(0, servicio.reintentarPendientes(administrativo));
        assertEquals(EstadoNotificacion.FALLIDA, fallida.getEstado());
        assertEquals(2, fallida.getIntentos());
    }

    @Test
    void reintentarPendientesRequiereRolYNoFallaSinPolitica() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.reintentarPendientes(medico));
        assertThrows(AccesoDenegado.class,
                () -> servicio.reintentarPendientes(null));
        desactivarPoliticas();
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.reintentarPendientes(administrativo));
    }

    @Test
    void elConstructorRechazaDependenciasNulas() {
        assertThrows(NullPointerException.class,
                () -> new NotificacionServiceImpl(null, politicaRepository, citaRepository,
                        solicitudRepository, informeRepository, pacienteRepository, proveedor,
                        auditoria));
    }

    private Cita cita(LocalDate fecha, String estado, Paciente destinatario) {
        return new Cita(null, fecha, LocalTime.of(9, 0), estado, destinatario, doctor);
    }

    private SolicitudPrueba solicitud(Paciente destinatario, TipoPrueba tipo,
                                      String preparacion) {
        return new SolicitudPrueba(null, Instant.now(), Prioridad.ORDINARIA, "Indicación",
                "Justificación", EstadoSolicitud.PENDIENTE, destinatario, doctor, tipo, false,
                preparacion, false, false, "v1", "medico");
    }

    private Notificacion notificacion(Paciente destinatario, EstadoNotificacion estado,
                                      int intentos) {
        Notificacion notificacion = new Notificacion();
        notificacion.setPaciente(destinatario);
        notificacion.setTipo(TipoNotificacion.RECORDATORIO_CITA);
        notificacion.setCanal(CanalNotificacion.EMAIL);
        notificacion.setDestinatario(destinatario.getEmail());
        notificacion.setAsunto("Recordatorio");
        notificacion.setMensaje("Mensaje");
        notificacion.setFechaCreacion(Instant.now());
        notificacion.setEstado(estado);
        notificacion.setIntentos(intentos);
        notificacion.setReferenciaId(1L);
        notificacion.setError(estado == EstadoNotificacion.FALLIDA ? "error" : null);
        return notificacion;
    }

    private void configurarPolitica(Integer dias, CanalNotificacion canal, Integer maxIntentos,
                                    Boolean activa) {
        PoliticaNotificacion politica = politicaRepository.findActiva().orElseThrow();
        politica.setDiasAntelacion(dias);
        politica.setCanal(canal);
        politica.setMaxIntentos(maxIntentos);
        politica.setActiva(activa);
        politicaRepository.save(politica);
    }

    private void desactivarPoliticas() {
        for (PoliticaNotificacion politica : politicaRepository.findAll()) {
            politica.setActiva(false);
            politicaRepository.save(politica);
        }
    }

    /**
     * Repositorio de citas que devuelve un elemento nulo para cubrir la defensa del
     * servicio frente a datos incompletos.
     */
    private static final class CitaRepositoryConNulo implements CitaRepository {

        private final CitaRepository delegado;
        private final Cita valida;

        private CitaRepositoryConNulo(CitaRepository delegado, Cita valida) {
            this.delegado = delegado;
            this.valida = valida;
        }

        @Override
        public List<Cita> findAll() {
            List<Cita> citas = new ArrayList<>();
            citas.add(null);
            citas.add(valida);
            return citas;
        }

        @Override
        public Optional<Cita> findById(Long id) {
            return delegado.findById(id);
        }

        @Override
        public Cita save(Cita cita) {
            return delegado.save(cita);
        }

        @Override
        public List<Cita> findByPacienteId(Long pacienteId) {
            return delegado.findByPacienteId(pacienteId);
        }

        @Override
        public List<Cita> findByDoctorIdAndFecha(Long doctorId, LocalDate fecha) {
            return delegado.findByDoctorIdAndFecha(doctorId, fecha);
        }
    }
}
