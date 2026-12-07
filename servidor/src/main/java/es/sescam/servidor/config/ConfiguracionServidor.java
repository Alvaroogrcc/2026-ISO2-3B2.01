package es.sescam.servidor.config;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import es.sescam.servidor.admision.ServicioAdmisionStub;
import es.sescam.servidor.autorizacion.ServicioAutorizacionClinicaStub;
import es.sescam.servidor.catalogo.CatalogoPruebas;
import es.sescam.servidor.catalogo.CatalogoPruebasStub;
import es.sescam.servidor.controller.AgendaMedicaController;
import es.sescam.servidor.controller.AgendaMedicaControllerImpl;
import es.sescam.servidor.controller.AuditoriaController;
import es.sescam.servidor.controller.AuditoriaControllerImpl;
import es.sescam.servidor.controller.CitaController;
import es.sescam.servidor.controller.CitaControllerImpl;
import es.sescam.servidor.controller.DoctorController;
import es.sescam.servidor.controller.DoctorControllerImpl;
import es.sescam.servidor.controller.EstadisticaGlobalController;
import es.sescam.servidor.controller.EstadisticaGlobalControllerImpl;
import es.sescam.servidor.controller.EstadisticaMedicoController;
import es.sescam.servidor.controller.EstadisticaMedicoControllerImpl;
import es.sescam.servidor.controller.EstadoSolicitudesController;
import es.sescam.servidor.controller.EstadoSolicitudesControllerImpl;
import es.sescam.servidor.controller.GestionUsuariosController;
import es.sescam.servidor.controller.GestionUsuariosControllerImpl;
import es.sescam.servidor.controller.HistorialPruebasController;
import es.sescam.servidor.controller.HistorialPruebasControllerImpl;
import es.sescam.servidor.controller.IncidenciaEncuestaController;
import es.sescam.servidor.controller.IncidenciaEncuestaControllerImpl;
import es.sescam.servidor.controller.InformacionSeguimientoController;
import es.sescam.servidor.controller.InformacionSeguimientoControllerImpl;
import es.sescam.servidor.controller.InformeClinicoController;
import es.sescam.servidor.controller.InformeClinicoControllerImpl;
import es.sescam.servidor.controller.InformeOperativoController;
import es.sescam.servidor.controller.InformeOperativoControllerImpl;
import es.sescam.servidor.controller.IntegracionHospitalariaController;
import es.sescam.servidor.controller.IntegracionHospitalariaControllerImpl;
import es.sescam.servidor.controller.ListaEsperaController;
import es.sescam.servidor.controller.ListaEsperaControllerImpl;
import es.sescam.servidor.controller.NotificacionController;
import es.sescam.servidor.controller.NotificacionControllerImpl;
import es.sescam.servidor.controller.PacienteController;
import es.sescam.servidor.controller.PacienteControllerImpl;
import es.sescam.servidor.controller.ParametrosMaestrosController;
import es.sescam.servidor.controller.ParametrosMaestrosControllerImpl;
import es.sescam.servidor.controller.RegistroRealizacionController;
import es.sescam.servidor.controller.RegistroRealizacionControllerImpl;
import es.sescam.servidor.controller.SeguimientoController;
import es.sescam.servidor.controller.SeguimientoControllerImpl;
import es.sescam.servidor.controller.SolicitudPruebaController;
import es.sescam.servidor.controller.SolicitudPruebaControllerImpl;
import es.sescam.servidor.hce.ServicioHCEStub;
import es.sescam.servidor.imagenes.ServicioImagenesStub;
import es.sescam.servidor.integracion.FalloIntegracionRepositoryMemoria;
import es.sescam.servidor.integracion.PoliticaReintentos;
import es.sescam.servidor.integracion.ProveedorAntecedentesHCEStub;
import es.sescam.servidor.integracion.ServicioIntegracionHospitalariaImpl;
import es.sescam.servidor.integracion.ServicioSesionIntegracionSSO;
import es.sescam.servidor.integracion.ValidadorEsquemaIntegracionCompuesto;
import es.sescam.servidor.model.AgendaMedica;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoInforme;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Modalidad;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.ParametroPrioridad;
import es.sescam.servidor.model.PoliticaCitacion;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.Protocolo;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.notificaciones.ProveedorNotificacionesStub;
import es.sescam.servidor.repository.AgendaMedicaRepositoryMemoria;
import es.sescam.servidor.repository.AuditoriaRepositoryMemoria;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.DoctorRepositoryMemoria;
import es.sescam.servidor.repository.EncuestaSatisfaccionRepositoryMemoria;
import es.sescam.servidor.repository.IncidenciaPacienteRepositoryMemoria;
import es.sescam.servidor.repository.IncidenciaRepositoryMemoria;
import es.sescam.servidor.repository.InformeClinicoRepositoryMemoria;
import es.sescam.servidor.repository.ListaEsperaRepositoryMemoria;
import es.sescam.servidor.repository.NotificacionRepositoryMemoria;
import es.sescam.servidor.repository.PacienteRepositoryMemoria;
import es.sescam.servidor.repository.ParametrosMaestrosRepositoryMemoria;
import es.sescam.servidor.repository.PoliticaNotificacionStub;
import es.sescam.servidor.repository.RegistroRealizacionRepositoryMemoria;
import es.sescam.servidor.repository.ReglaSeguimientoRepositoryMemoria;
import es.sescam.servidor.repository.SeguimientoRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.repository.UsuarioRepositoryMemoria;
import es.sescam.servidor.seguridad.ControlAcceso;
import es.sescam.servidor.seguridad.ControlAccesoBasico;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.ServicioAutenticacionSSOMemoria;
import es.sescam.servidor.seguridad.ServicioSesiones;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.AgendaMedicaServiceImpl;
import es.sescam.servidor.service.AuditoriaServiceImpl;
import es.sescam.servidor.service.CitaService;
import es.sescam.servidor.service.CitaServiceImpl;
import es.sescam.servidor.service.DoctorServiceImpl;
import es.sescam.servidor.service.EstadisticaGlobalServiceImpl;
import es.sescam.servidor.service.EstadisticaMedicoServiceImpl;
import es.sescam.servidor.service.EstadoSolicitudesServiceImpl;
import es.sescam.servidor.service.GestionUsuariosServiceImpl;
import es.sescam.servidor.service.HistorialPruebasServiceImpl;
import es.sescam.servidor.service.IncidenciaEncuestaServiceImpl;
import es.sescam.servidor.service.InformacionSeguimientoServiceImpl;
import es.sescam.servidor.service.InformeClinicoServiceImpl;
import es.sescam.servidor.service.InformeOperativoServiceImpl;
import es.sescam.servidor.service.ListaEsperaServiceImpl;
import es.sescam.servidor.service.NotificacionServiceImpl;
import es.sescam.servidor.service.PacienteServiceImpl;
import es.sescam.servidor.service.ParametrosMaestrosServiceImpl;
import es.sescam.servidor.service.RegistroRealizacionServiceImpl;
import es.sescam.servidor.service.SeguimientoServiceImpl;
import es.sescam.servidor.service.SolicitudPruebaServiceImpl;

/**
 * Grafo de dependencias del servidor y datos de demostración.
 * <p>
 * Es el único punto del servidor que construye implementaciones concretas
 * (regla de dependencia 5 de {@code AGENTS.md}). Lo comparten la demo por
 * consola y el servidor HTTP para que ambos trabajen sobre el mismo estado.
 * </p>
 */
public class ConfiguracionServidor {

    public static final String TOKEN_ADMIN = "token-u-admin";
    public static final String TOKEN_MEDICO = "token-u-medico";
    public static final String TOKEN_ADMINISTRATIVO = "token-u-admision";
    public static final String TOKEN_PACIENTE = "token-u-paciente";

    public final AuditoriaServiceImpl auditoria;
    public final ControlAcceso controlAcceso;
    public final ServicioAutenticacionSSOMemoria sso = new ServicioAutenticacionSSOMemoria();
    public final ServicioSesiones servicioSesiones;
    public final ServicioSesionIntegracionSSO sesionesIntegracion;
    public final CatalogoPruebas catalogo = new CatalogoPruebasStub();
    public final ServicioHCEStub servicioHCE = new ServicioHCEStub();
    public final ServicioAdmisionStub servicioAdmision = new ServicioAdmisionStub();
    public final ServicioImagenesStub servicioImagenes = new ServicioImagenesStub();
    public final ProveedorAntecedentesHCEStub proveedorAntecedentes =
            new ProveedorAntecedentesHCEStub();
    public final FalloIntegracionRepositoryMemoria fallosIntegracion =
            new FalloIntegracionRepositoryMemoria();

    public final AgendaMedicaRepositoryMemoria agendaMedicaRepository =
            new AgendaMedicaRepositoryMemoria();
    public final CitaRepositoryMemoria citaRepository = new CitaRepositoryMemoria();
    public final DoctorRepositoryMemoria doctorRepository = new DoctorRepositoryMemoria();
    public final InformeClinicoRepositoryMemoria informeRepository =
            new InformeClinicoRepositoryMemoria();
    public final IncidenciaRepositoryMemoria incidenciaRepository =
            new IncidenciaRepositoryMemoria();
    public final IncidenciaPacienteRepositoryMemoria incidenciaPacienteRepository =
            new IncidenciaPacienteRepositoryMemoria();
    public final EncuestaSatisfaccionRepositoryMemoria encuestaRepository =
            new EncuestaSatisfaccionRepositoryMemoria();
    public final ListaEsperaRepositoryMemoria listaEsperaRepository =
            new ListaEsperaRepositoryMemoria();
    public final NotificacionRepositoryMemoria notificacionRepository =
            new NotificacionRepositoryMemoria();
    public final PacienteRepositoryMemoria pacienteRepository = new PacienteRepositoryMemoria();
    public final RegistroRealizacionRepositoryMemoria registroRepository =
            new RegistroRealizacionRepositoryMemoria();
    public final ParametrosMaestrosRepositoryMemoria parametrosRepository =
            new ParametrosMaestrosRepositoryMemoria();
    public final PoliticaNotificacionStub politicaNotificacionRepository =
            new PoliticaNotificacionStub();
    public final ProveedorNotificacionesStub proveedorNotificaciones =
            new ProveedorNotificacionesStub();
    public final ReglaSeguimientoRepositoryMemoria reglaSeguimientoRepository =
            new ReglaSeguimientoRepositoryMemoria();
    public final SeguimientoRepositoryMemoria seguimientoRepository =
            new SeguimientoRepositoryMemoria();
    public final SolicitudPruebaRepositoryMemoria solicitudRepository =
            new SolicitudPruebaRepositoryMemoria();
    public final UsuarioRepositoryMemoria usuarioRepository = new UsuarioRepositoryMemoria();

    public final AgendaMedicaController agendaMedicaController;
    public final AuditoriaController auditoriaController;
    public final CitaController citaController;
    public final DoctorController doctorController;
    public final EstadisticaGlobalController estadisticaGlobalController;
    public final EstadisticaMedicoController estadisticaMedicoController;
    public final EstadoSolicitudesController estadoSolicitudesController;
    public final GestionUsuariosController gestionUsuariosController;
    public final HistorialPruebasController historialPruebasController;
    public final IncidenciaEncuestaController incidenciaEncuestaController;
    public final InformacionSeguimientoController informacionSeguimientoController;
    public final InformeClinicoController informeController;
    public final InformeOperativoController informeOperativoController;
    public final IntegracionHospitalariaController integracionController;
    public final ListaEsperaController listaEsperaController;
    public final NotificacionController notificacionController;
    public final PacienteController pacienteController;
    public final ParametrosMaestrosController parametrosController;
    public final RegistroRealizacionController registroController;
    public final SeguimientoController seguimientoController;
    public final SolicitudPruebaController solicitudController;

    public final Usuario administrador;
    public final Usuario medico;
    public final Usuario administrativo;
    public final Usuario usuarioPaciente;

    public final Paciente pacienteDemo;
    public final Doctor medicoDemo;
    public final TipoPrueba tipoPruebaDemo;
    public final SolicitudPrueba solicitudDemo;
    public final SolicitudPrueba solicitudPendienteDemo;
    public final Cita citaDemo;
    public final InformeClinico informeDemo;

    /**
     * Construye el grafo y siembra los datos de demostración.
     */
    public ConfiguracionServidor() {
        this.auditoria = new AuditoriaServiceImpl(
                new AuditoriaRepositoryMemoria(Duration.ofDays(90)));
        this.controlAcceso = new ControlAccesoBasico(auditoria);
        this.auditoriaController = new AuditoriaControllerImpl(auditoria);
        this.sesionesIntegracion = new ServicioSesionIntegracionSSO(sso);

        CitaService citaService = new CitaServiceImpl(citaRepository, auditoria);
        this.citaController = new CitaControllerImpl(citaService);
        this.doctorController = new DoctorControllerImpl(new DoctorServiceImpl(doctorRepository));
        this.estadoSolicitudesController = new EstadoSolicitudesControllerImpl(
                new EstadoSolicitudesServiceImpl(solicitudRepository, doctorRepository,
                        citaRepository, registroRepository, parametrosRepository, auditoria));
        this.gestionUsuariosController = new GestionUsuariosControllerImpl(
                new GestionUsuariosServiceImpl(usuarioRepository, controlAcceso, auditoria),
                controlAcceso);
        this.historialPruebasController = new HistorialPruebasControllerImpl(
                new HistorialPruebasServiceImpl(solicitudRepository, registroRepository,
                        informeRepository, pacienteRepository, auditoria));
        this.incidenciaEncuestaController = new IncidenciaEncuestaControllerImpl(
                new IncidenciaEncuestaServiceImpl(incidenciaPacienteRepository, encuestaRepository,
                        pacienteRepository, solicitudRepository, auditoria));
        this.informeController = new InformeClinicoControllerImpl(
                new InformeClinicoServiceImpl(informeRepository, solicitudRepository,
                        servicioImagenes, servicioHCE,
                        new ServicioAutorizacionClinicaStub(solicitudRepository), auditoria));
        this.informeOperativoController = new InformeOperativoControllerImpl(
                new InformeOperativoServiceImpl(doctorRepository, citaRepository,
                        parametrosRepository, listaEsperaRepository, auditoria));
        this.estadisticaGlobalController = new EstadisticaGlobalControllerImpl(
                new EstadisticaGlobalServiceImpl(pacienteRepository, doctorRepository,
                        usuarioRepository, solicitudRepository, citaRepository, informeRepository,
                        notificacionRepository, listaEsperaRepository, seguimientoRepository,
                        catalogo, auditoria));
        this.estadisticaMedicoController = new EstadisticaMedicoControllerImpl(
                new EstadisticaMedicoServiceImpl(doctorRepository, solicitudRepository,
                        citaRepository, registroRepository, seguimientoRepository, auditoria));
        this.listaEsperaController = new ListaEsperaControllerImpl(
                new ListaEsperaServiceImpl(listaEsperaRepository, solicitudRepository,
                        citaRepository, citaService, parametrosRepository, auditoria));
        this.notificacionController = new NotificacionControllerImpl(
                new NotificacionServiceImpl(notificacionRepository,
                        politicaNotificacionRepository, citaRepository, solicitudRepository,
                        informeRepository, pacienteRepository, proveedorNotificaciones,
                        auditoria));
        this.pacienteController = new PacienteControllerImpl(
                new PacienteServiceImpl(pacienteRepository, auditoria, servicioAdmision));
        this.parametrosController = new ParametrosMaestrosControllerImpl(
                new ParametrosMaestrosServiceImpl(parametrosRepository, auditoria));
        this.agendaMedicaController = new AgendaMedicaControllerImpl(
                new AgendaMedicaServiceImpl(agendaMedicaRepository, doctorRepository,
                        citaRepository, auditoria));
        this.registroController = new RegistroRealizacionControllerImpl(
                new RegistroRealizacionServiceImpl(registroRepository, incidenciaRepository,
                        citaRepository, solicitudRepository, auditoria));
        this.seguimientoController = new SeguimientoControllerImpl(
                new SeguimientoServiceImpl(reglaSeguimientoRepository, seguimientoRepository,
                        solicitudRepository, citaRepository, auditoria));
        this.informacionSeguimientoController = new InformacionSeguimientoControllerImpl(
                new InformacionSeguimientoServiceImpl(seguimientoRepository,
                        reglaSeguimientoRepository, pacienteRepository, catalogo,
                        parametrosRepository, auditoria));
        this.solicitudController = new SolicitudPruebaControllerImpl(
                new SolicitudPruebaServiceImpl(solicitudRepository, pacienteRepository,
                        doctorRepository, catalogo, servicioHCE, auditoria));
        this.integracionController = new IntegracionHospitalariaControllerImpl(
                new ServicioIntegracionHospitalariaImpl(sesionesIntegracion,
                        new ValidadorEsquemaIntegracionCompuesto(), servicioHCE,
                        proveedorAntecedentes, servicioAdmision, servicioImagenes, auditoria,
                        fallosIntegracion, PoliticaReintentos.porDefecto(), java.time.Clock.systemUTC()));

        this.administrador = new Usuario("u-admin", "admin.demo", "Administrador Demo",
                "00000000T", EnumSet.of(Rol.ADMINISTRADOR_SISTEMA));
        usuarioRepository.save(administrador);
        sso.registrarSesion(TOKEN_ADMIN, administrador);
        sesionesIntegracion.registrarIdentidad(TOKEN_ADMIN, administrador);

        this.medico = new Usuario("u-medico", "medico.demo", "Médico Demo",
                "00000002B", EnumSet.of(Rol.MEDICO));
        usuarioRepository.save(medico);
        sso.registrarSesion(TOKEN_MEDICO, medico);
        sesionesIntegracion.registrarIdentidad(TOKEN_MEDICO, medico);

        this.administrativo = new Usuario("u-admision", "admision.demo", "Admisión Demo",
                "00000003C", EnumSet.of(Rol.ADMINISTRATIVO));
        usuarioRepository.save(administrativo);
        sso.registrarSesion(TOKEN_ADMINISTRATIVO, administrativo);
        sesionesIntegracion.registrarIdentidad(TOKEN_ADMINISTRATIVO, administrativo);

        this.usuarioPaciente = new Usuario("u-paciente", "paciente.demo", "Paciente Demo",
                "00000001A", EnumSet.of(Rol.PACIENTE));
        usuarioRepository.save(usuarioPaciente);
        sso.registrarSesion(TOKEN_PACIENTE, usuarioPaciente);
        sesionesIntegracion.registrarIdentidad(TOKEN_PACIENTE, usuarioPaciente);

        this.servicioSesiones = new ServicioSesiones(
                Map.of("admin", administrador, "medico", medico,
                        "admision", administrativo, "paciente", usuarioPaciente),
                Map.of("admin", "admin", "medico", "medico",
                        "admision", "admision", "paciente", "paciente"),
                Map.of("admin", TOKEN_ADMIN, "medico", TOKEN_MEDICO,
                        "admision", TOKEN_ADMINISTRATIVO,
                        "paciente", TOKEN_PACIENTE));

        this.pacienteDemo = pacienteController.crearPaciente(administrativo, new Paciente(null,
                "Ana", "García Demo", "00000001A", LocalDate.of(1980, 1, 15), "600000001",
                "paciente.demo@example.invalid", "Calle Ficticia, 1", "HC-DEMO-0001"));
        this.medicoDemo = doctorController.crearDoctor(new Doctor(null, "Médico", "Demo",
                "00000002B", "COL-DEMO-001", "Radiología", "600000002",
                "medico.demo@example.invalid"));
        this.tipoPruebaDemo = parametrosController.crearTipoPrueba(administrador,
                new TipoPrueba(null, "Radiografía de tórax", Modalidad.RX, "Sala RX-1", 20,
                        "Sin preparación especial.", false, false, "Protección radiológica",
                        Prioridad.ORDINARIA, true));
        parametrosController.crearProtocolo(administrador, new Protocolo(null,
                tipoPruebaDemo.getId(), "Protocolo de tórax", "Protocolo ficticio de demostración",
                "1. Verificar identidad; 2. Realizar exploración.", true));
        parametrosController.crearHorario(administrador, new HorarioAtencion(null,
                LocalDate.now().plusDays(1).getDayOfWeek(), LocalTime.of(8, 0),
                LocalTime.of(14, 0), 15, true));
        parametrosController.crearPolitica(administrador, new PoliticaCitacion(null,
                "Política demo", "Política ficticia de demostración", 1, 30, 4, true));
        parametrosController.configurarParametroPrioridad(administrador,
                new ParametroPrioridad(null, Prioridad.URGENTE, "Atención inmediata ficticia",
                        1, true));

        LocalDate manana = LocalDate.now().plusDays(1);
        agendaMedicaController.crearAgenda(administrativo, new AgendaMedica(null,
                medicoDemo.getId(), manana, LocalTime.of(9, 0), LocalTime.of(12, 0), 6, true));

        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setPaciente(pacienteDemo);
        solicitud.setDoctor(medicoDemo);
        solicitud.setTipoPrueba(tipoPruebaDemo);
        solicitud.setPrioridad(Prioridad.ORDINARIA);
        solicitud.setIndicacionClinica("Control de demostración");
        solicitud.setJustificacion("Datos ficticios de demostración");
        solicitud.setConsentimientoInformadoAceptado(false);
        this.solicitudDemo = solicitudController.prescribir(medico, solicitud);

        SolicitudPrueba pendiente = new SolicitudPrueba();
        pendiente.setPaciente(pacienteDemo);
        pendiente.setDoctor(medicoDemo);
        pendiente.setTipoPrueba(tipoPruebaDemo);
        pendiente.setPrioridad(Prioridad.PREFERENTE);
        pendiente.setIndicacionClinica("Revisión pendiente de demostración");
        pendiente.setJustificacion("Datos ficticios de demostración");
        pendiente.setConsentimientoInformadoAceptado(false);
        this.solicitudPendienteDemo = solicitudController.prescribir(medico, pendiente);

        this.citaDemo = citaController.crearCita(new Cita(null, manana, LocalTime.of(10, 0),
                "PENDIENTE", pacienteDemo, medicoDemo));
        citaController.asignarCita(citaDemo.getId(), manana, LocalTime.of(10, 0), administrativo);

        this.informeDemo = informeController.crear(medico, new InformeClinico(null, Instant.now(),
                "Exploración ficticia de demostración", "Sin hallazgos ficticios",
                EstadoInforme.BORRADOR, solicitudDemo, pacienteDemo, medicoDemo));
        informeController.firmar(medico, informeDemo.getId());

        solicitudDemo.setEstado(EstadoSolicitud.INFORMADA);
        solicitudRepository.save(solicitudDemo);
    }

    /**
     * Devuelve las cuentas de demostración disponibles.
     *
     * @return lista de usuarios sembrados
     */
    public List<Usuario> usuariosDemo() {
        return List.of(administrador, medico, administrativo, usuarioPaciente);
    }
}
