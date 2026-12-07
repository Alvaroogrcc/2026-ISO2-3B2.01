package es.sescam.servidor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;

import org.junit.jupiter.api.BeforeEach;

import es.sescam.servidor.auditoria.AuditoriaStub;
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
 * Clase base para las pruebas de {@link NotificacionServiceImpl} con el setup
 * común y los helpers de construcción de datos de prueba.
 */
abstract class NotificacionServiceTestBase {

    static final LocalDate HOY = LocalDate.of(2026, 11, 29);
    static final LocalDate OBJETIVO = HOY.plusDays(1);

    NotificacionRepositoryMemoria notificacionRepository;
    PoliticaNotificacionStub politicaRepository;
    CitaRepositoryMemoria citaRepository;
    SolicitudPruebaRepositoryMemoria solicitudRepository;
    InformeClinicoRepositoryMemoria informeRepository;
    PacienteRepositoryMemoria pacienteRepository;
    ProveedorNotificacionesStub proveedor;
    AuditoriaStub auditoria;
    NotificacionServiceImpl servicio;

    Paciente paciente;
    Paciente otroPaciente;
    Doctor doctor;
    SolicitudPrueba solicitudConPreparacion;
    SolicitudPrueba solicitudSinPreparacion;
    InformeClinico informe;

    Usuario administrativo;
    Usuario administradorSistema;
    Usuario medico;
    Usuario usuarioPaciente;
    Usuario pacienteSinDni;
    Usuario pacienteAjeno;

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

    Cita cita(LocalDate fecha, String estado, Paciente destinatario) {
        return new Cita(null, fecha, LocalTime.of(9, 0), estado, destinatario, doctor);
    }

    SolicitudPrueba solicitud(Paciente destinatario, TipoPrueba tipo,
                              String preparacion) {
        return new SolicitudPrueba(null, Instant.now(), Prioridad.ORDINARIA, "Indicación",
                "Justificación", EstadoSolicitud.PENDIENTE, destinatario, doctor, tipo, false,
                preparacion, false, false, "v1", "medico");
    }

    Notificacion notificacion(Paciente destinatario, EstadoNotificacion estado,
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

    void configurarPolitica(Integer dias, CanalNotificacion canal, Integer maxIntentos,
                            Boolean activa) {
        PoliticaNotificacion politica = politicaRepository.findActiva().orElseThrow();
        politica.setDiasAntelacion(dias);
        politica.setCanal(canal);
        politica.setMaxIntentos(maxIntentos);
        politica.setActiva(activa);
        politicaRepository.save(politica);
    }

    void desactivarPoliticas() {
        for (PoliticaNotificacion politica : politicaRepository.findAll()) {
            politica.setActiva(false);
            politicaRepository.save(politica);
        }
    }
}
