package es.sescam.servidor.demo;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;

import es.sescam.servidor.integracion.stubs.admision.ServicioAdmisionStub;
import es.sescam.servidor.seguridad.autorizacion.ServicioAutorizacionClinicaStub;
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
import es.sescam.servidor.controller.EstadisticaMedicoController;
import es.sescam.servidor.controller.EstadisticaMedicoControllerImpl;
import es.sescam.servidor.controller.EstadisticaGlobalControllerImpl;
import es.sescam.servidor.controller.EstadoSolicitudesController;
import es.sescam.servidor.controller.EstadoSolicitudesControllerImpl;
import es.sescam.servidor.controller.GestionUsuariosController;
import es.sescam.servidor.controller.GestionUsuariosControllerImpl;
import es.sescam.servidor.controller.HistorialPruebasController;
import es.sescam.servidor.controller.IncidenciaEncuestaController;
import es.sescam.servidor.controller.IncidenciaEncuestaControllerImpl;
import es.sescam.servidor.controller.HistorialPruebasControllerImpl;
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
import es.sescam.servidor.integracion.stubs.hce.ServicioHCEStub;
import es.sescam.servidor.integracion.stubs.imagenes.ServicioImagenesStub;
import es.sescam.servidor.integracion.AntecedenteClinico;
import es.sescam.servidor.integracion.ConstructorMensajesIntegracion;
import es.sescam.servidor.integracion.FalloIntegracionRepositoryMemoria;
import es.sescam.servidor.integracion.MensajeIntegracion;
import es.sescam.servidor.integracion.OperacionAdmision;
import es.sescam.servidor.integracion.PoliticaReintentos;
import es.sescam.servidor.integracion.ProveedorAntecedentesHCEStub;
import es.sescam.servidor.integracion.ServicioIntegracionHospitalariaImpl;
import es.sescam.servidor.integracion.ServicioSesionIntegracionSSO;
import es.sescam.servidor.integracion.ValidadorEsquemaIntegracionCompuesto;
import es.sescam.servidor.model.AgendaMedica;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.ExcepcionAgenda;
import es.sescam.servidor.model.EncuestaSatisfaccion;
import es.sescam.servidor.model.EntradaHistorialPrueba;
import es.sescam.servidor.model.EstadisticasGlobales;
import es.sescam.servidor.model.EstadisticasMedico;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.RegistroAuditoria;
import es.sescam.servidor.model.EstadoInforme;
import es.sescam.servidor.model.EstadoSeguimiento;
import es.sescam.servidor.model.IncidenciaPaciente;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.HuecoAgenda;
import es.sescam.servidor.model.Incidencia;
import es.sescam.servidor.model.InformacionSeguimiento;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.InformeOperativo;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Modalidad;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.ParametroPrioridad;
import es.sescam.servidor.model.PoliticaCitacion;
import es.sescam.servidor.model.Periodicidad;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.Protocolo;
import es.sescam.servidor.model.RegistroRealizacion;
import es.sescam.servidor.model.ReglaSeguimiento;
import es.sescam.servidor.model.Seguimiento;
import es.sescam.servidor.model.SolicitudEstado;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.integracion.stubs.notificaciones.ProveedorNotificacionesStub;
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
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.AgendaMedicaServiceImpl;
import es.sescam.servidor.service.AuditoriaServiceImpl;
import es.sescam.servidor.service.CitaService;
import es.sescam.servidor.service.CitaServiceImpl;
import es.sescam.servidor.service.DoctorServiceImpl;
import es.sescam.servidor.service.FiltroAuditoria;
import es.sescam.servidor.service.EstadisticaGlobalServiceImpl;
import es.sescam.servidor.service.EstadisticaMedicoServiceImpl;
import es.sescam.servidor.service.EstadoSolicitudesServiceImpl;
import es.sescam.servidor.service.GestionUsuariosServiceImpl;
import es.sescam.servidor.service.IncidenciaEncuestaServiceImpl;
import es.sescam.servidor.service.HistorialPruebasServiceImpl;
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
 * Punto de entrada del servidor de radiodiagnóstico.
 * <p>
 * Construye en un único lugar (regla de dependencia 5 de {@code AGENTS.md}) todas
 * las implementaciones concretas: repositorios en memoria, auditoría, control de
 * acceso, SSO simulado, integraciones {@code Stub}, servicios y controladores.
 * Después ejecuta una demostración por consola de los casos de uso disponibles
 * con datos ficticios y anonimizados.
 * </p>
 * <p>
 * Este main no inicia ningún servidor HTTP: la API REST se incorporará en el
 * borde cuando se ratifique la decisión pendiente D-002 de {@code DECISIONS.md}.
 * </p>
 */
public final class DemoConsola {

    private static final String SEPARADOR = "------------------------------------------------------------";
    private static final String TOKEN_ADMIN = "token-u-admin";
    private static final String TOKEN_MEDICO = "token-u-medico";
    private static final String TOKEN_ADMINISTRATIVO = "token-u-admision";

    private final AuditoriaServiceImpl auditoria = new AuditoriaServiceImpl(
            new AuditoriaRepositoryMemoria(Duration.ofDays(90)));
    private final ControlAcceso controlAcceso;
    private final ServicioAutenticacionSSOMemoria sso = new ServicioAutenticacionSSOMemoria();
    private final ServicioSesionIntegracionSSO sesionesIntegracion =
            new ServicioSesionIntegracionSSO(sso);
    private final CatalogoPruebas catalogo = new CatalogoPruebasStub();
    private final ServicioHCEStub servicioHCE = new ServicioHCEStub();
    private final ServicioAdmisionStub servicioAdmision = new ServicioAdmisionStub();
    private final ServicioImagenesStub servicioImagenes = new ServicioImagenesStub();
    private final ProveedorAntecedentesHCEStub proveedorAntecedentes =
            new ProveedorAntecedentesHCEStub();
    private final FalloIntegracionRepositoryMemoria fallosIntegracion =
            new FalloIntegracionRepositoryMemoria();

    private final AgendaMedicaRepositoryMemoria agendaMedicaRepository =
            new AgendaMedicaRepositoryMemoria();
    private final CitaRepositoryMemoria citaRepository = new CitaRepositoryMemoria();
    private final DoctorRepositoryMemoria doctorRepository = new DoctorRepositoryMemoria();
    private final InformeClinicoRepositoryMemoria informeRepository = new InformeClinicoRepositoryMemoria();
    private final IncidenciaRepositoryMemoria incidenciaRepository = new IncidenciaRepositoryMemoria();
    private final IncidenciaPacienteRepositoryMemoria incidenciaPacienteRepository =
            new IncidenciaPacienteRepositoryMemoria();
    private final EncuestaSatisfaccionRepositoryMemoria encuestaRepository =
            new EncuestaSatisfaccionRepositoryMemoria();
    private final ListaEsperaRepositoryMemoria listaEsperaRepository = new ListaEsperaRepositoryMemoria();
    private final NotificacionRepositoryMemoria notificacionRepository = new NotificacionRepositoryMemoria();
    private final PacienteRepositoryMemoria pacienteRepository = new PacienteRepositoryMemoria();
    private final RegistroRealizacionRepositoryMemoria registroRepository =
            new RegistroRealizacionRepositoryMemoria();
    private final ParametrosMaestrosRepositoryMemoria parametrosRepository =
            new ParametrosMaestrosRepositoryMemoria();
    private final PoliticaNotificacionStub politicaNotificacionRepository =
            new PoliticaNotificacionStub();
    private final ProveedorNotificacionesStub proveedorNotificaciones =
            new ProveedorNotificacionesStub();
    private final ReglaSeguimientoRepositoryMemoria reglaSeguimientoRepository =
            new ReglaSeguimientoRepositoryMemoria();
    private final SeguimientoRepositoryMemoria seguimientoRepository = new SeguimientoRepositoryMemoria();
    private final SolicitudPruebaRepositoryMemoria solicitudRepository =
            new SolicitudPruebaRepositoryMemoria();
    private final UsuarioRepositoryMemoria usuarioRepository = new UsuarioRepositoryMemoria();

    private final AgendaMedicaController agendaMedicaController;
    private final AuditoriaController auditoriaController;
    private final CitaController citaController;
    private final DoctorController doctorController;
    private final EstadisticaGlobalController estadisticaGlobalController;
    private final EstadisticaMedicoController estadisticaMedicoController;
    private final EstadoSolicitudesController estadoSolicitudesController;
    private final GestionUsuariosController gestionUsuariosController;
    private final HistorialPruebasController historialPruebasController;
    private final IncidenciaEncuestaController incidenciaEncuestaController;
    private final InformacionSeguimientoController informacionSeguimientoController;
    private final InformeClinicoController informeController;
    private final InformeOperativoController informeOperativoController;
    private final IntegracionHospitalariaController integracionController;
    private final ListaEsperaController listaEsperaController;
    private final NotificacionController notificacionController;
    private final PacienteController pacienteController;
    private final ParametrosMaestrosController parametrosController;
    private final RegistroRealizacionController registroController;
    private final SeguimientoController seguimientoController;
    private final SolicitudPruebaController solicitudController;

    private final Usuario administrador;
    private final Usuario medico;
    private final Usuario administrativo;
    private final Usuario usuarioPaciente;

    /**
     * Arranca el servidor de demostración.
     *
     * @param args argumentos de línea de comandos (no se utilizan)
     */
    public static void main(String[] args) {
        new DemoConsola().ejecutar();
    }

    /**
     * Crea el grafo de dependencias y los usuarios de demostración.
     */
    private DemoConsola() {
        this.controlAcceso = new ControlAccesoBasico(auditoria);
        this.auditoriaController = new AuditoriaControllerImpl(auditoria);

        CitaService citaService = new CitaServiceImpl(citaRepository, auditoria);
        this.citaController = new CitaControllerImpl(citaService);
        this.doctorController = new DoctorControllerImpl(
                new DoctorServiceImpl(doctorRepository));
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
                        fallosIntegracion, PoliticaReintentos.porDefecto(), Clock.systemUTC()));

        this.administrador = new Usuario("u-admin", "admin.demo", "Administrador Demo",
                EnumSet.of(Rol.ADMINISTRADOR_SISTEMA));
        usuarioRepository.save(administrador);
        sso.registrarSesion(TOKEN_ADMIN, administrador);
        sesionesIntegracion.registrarIdentidad(TOKEN_ADMIN, administrador);

        this.medico = new Usuario("u-medico", "medico.demo", "Médico Demo",
                "00000002B", EnumSet.of(Rol.MEDICO));
        usuarioRepository.save(medico);
        sso.registrarSesion(TOKEN_MEDICO, medico);
        sesionesIntegracion.registrarIdentidad(TOKEN_MEDICO, medico);
        this.administrativo = registrarUsuario("u-admision", "admision.demo", "Admisión Demo",
                Rol.ADMINISTRATIVO);
        this.usuarioPaciente = new Usuario("u-paciente", "paciente.demo", "Paciente Demo",
                "00000001A", EnumSet.of(Rol.PACIENTE));
        usuarioRepository.save(usuarioPaciente);
        sso.registrarSesion("token-u-paciente", usuarioPaciente);
        sesionesIntegracion.registrarIdentidad("token-u-paciente", usuarioPaciente);
    }

    /**
     * Ejecuta la demostración de los casos de uso implementados.
     */
    private void ejecutar() {
        System.out.println("SESCAM - Servidor de radiodiagnóstico (demostración)");
        System.out.println("Repositorios en memoria / SSO simulado / integraciones Stub");
        System.out.println(SEPARADOR);

        ejecutarEtapa("Autenticación SSO simulada", this::demoAutenticacion);
        ejecutarEtapa("CU-18 Gestión de usuarios, roles y permisos", this::demoUsuarios);
        ejecutarEtapa("CU-12 Gestión de pacientes", this::demoPacientes);
        ejecutarEtapa("CU-01/CU-02 Gestión de médicos", this::demoDoctores);
        ejecutarEtapa("CU-17 Parámetros maestros", this::demoParametros);
        ejecutarEtapa("CU-14 Configuración de agendas médicas", this::demoAgendasMedicas);
        ejecutarEtapa("CU-06 Prescripción de pruebas", this::demoSolicitudes);
        ejecutarEtapa("CU-01/CU-13 Gestión de citas", this::demoCitas);
        ejecutarEtapa("CU-08 Estado de solicitudes y agendas", this::demoEstadoSolicitudes);
        ejecutarEtapa("CU-10 Registrar realización de la prueba", this::demoRealizacion);
        ejecutarEtapa("CU-15 Listas de espera", this::demoListasEspera);
        ejecutarEtapa("CU-16 Informes operativos", this::demoInformesOperativos);
        ejecutarEtapa("CU-21 Estadísticas globales y reportes", this::demoEstadisticasGlobales);
        ejecutarEtapa("CU-11 Estadísticas del médico", this::demoEstadisticasMedico);
        ejecutarEtapa("CU-07 Programación de seguimientos", this::demoSeguimientos);
        ejecutarEtapa("CU-05 Información de seguimiento", this::demoInformacionSeguimiento);
        ejecutarEtapa("CU-09 Informes clínicos e imágenes", this::demoInformes);
        ejecutarEtapa("CU-03 Historial de pruebas diagnósticas", this::demoHistorialPruebas);
        ejecutarEtapa("CU-02 Notificaciones y recordatorios", this::demoNotificaciones);
        ejecutarEtapa("CU-04 Incidencias y encuestas", this::demoIncidenciasEncuestas);
        ejecutarEtapa("CU-19 Auditoría de actividades y accesos", this::demoAuditoria);
        ejecutarEtapa("CU-20 Integración con sistemas hospitalarios",
                this::demoIntegracionHospitalaria);

        System.out.println(SEPARADOR);
        System.out.println("Pistas de auditoría registradas: "
                + auditoriaController.consultarPistas(administrador, FiltroAuditoria.todo()).size());
        System.out.println("Fin de la demostración.");
    }

    private void demoAutenticacion() {
        System.out.println("  Usuarios registrados: " + usuarioRepository.findAll().size());
        System.out.println("  Token SSO de demostración autenticado: "
                + sso.autenticar(TOKEN_ADMIN).isPresent());
        System.out.println("  Permisos del rol MEDICO: " + controlAcceso.permisosDeRol(Rol.MEDICO));
    }

    private void demoUsuarios() {
        Usuario creado = gestionUsuariosController.crearUsuario(administrador, "u-demo-extra",
                "usuario.demo", "Usuario Extra Demo", EnumSet.of(Rol.ADMINISTRATIVO));
        System.out.println("  Usuario creado: " + creado.getNombreUsuario() + " (" + creado.getRoles() + ")");
        System.out.println("  Usuarios en el repositorio: "
                + gestionUsuariosController.listarUsuarios(administrador).size());
        System.out.println("  Permisos consultados para ADMINISTRATIVO: "
                + gestionUsuariosController.consultarPermisosRol(administrador, Rol.ADMINISTRATIVO));
    }

    private void demoPacientes() {
        Paciente paciente = new Paciente(null, "Paciente", "Anonimo Demo", "00000001A",
                LocalDate.of(1980, 1, 15), "600000001", "paciente.demo@example.invalid",
                "Calle Ficticia, 1", "HC-DEMO-0001");
        Paciente guardado = Objects.requireNonNull(
                pacienteController.crearPaciente(administrativo, paciente), "paciente guardado");
        System.out.println("  Alta de paciente con id: " + guardado.getId());
        System.out.println("  Pacientes listados: " + pacienteController.listarPacientes(medico).size());
        System.out.println("  Búsqueda por DNI: "
                + pacienteController.buscarPacientePorDni(medico, "00000001A").isPresent());
    }

    private void demoDoctores() {
        Doctor doctor = doctorController.crearDoctor(new Doctor(null, "Medico", "Demo", "00000002B",
                "COL-DEMO-001", "Radiología", "600000002", "medico.demo@example.invalid"));
        System.out.println("  Alta de médico con id: " + doctor.getId());
        System.out.println("  Médicos listados: " + doctorController.listarDoctores().size());
    }

    private void demoParametros() {
        TipoPrueba tipo = parametrosController.crearTipoPrueba(administrador, new TipoPrueba(null,
                "Ecografía abdominal demo", Modalidad.ECOGRAFIA, "Sala ECO-DEMO", 20,
                "Acudir con vejiga llena.", false, false, "Sin requisitos especiales",
                Prioridad.ORDINARIA, false));
        System.out.println("  Tipo de prueba creado con id: " + tipo.getId());

        Protocolo protocolo = parametrosController.crearProtocolo(administrador, new Protocolo(null,
                tipo.getId(), "Protocolo ecografía demo", "Protocolo ficticio de demostración",
                "1. Verificar identidad; 2. Realizar exploración.", true));
        System.out.println("  Protocolo creado con id: " + protocolo.getId());

        HorarioAtencion horario = parametrosController.crearHorario(administrador,
                new HorarioAtencion(null, DayOfWeek.MONDAY, LocalTime.of(8, 0),
                        LocalTime.of(14, 0), 15, true));
        System.out.println("  Horario creado con id: " + horario.getId());

        PoliticaCitacion politica = parametrosController.crearPolitica(administrador,
                new PoliticaCitacion(null, "Política demo", "Política ficticia de demostración",
                        1, 30, 4, true));
        System.out.println("  Política de citación creada con id: " + politica.getId());

        ParametroPrioridad parametro = parametrosController.configurarParametroPrioridad(
                administrador, new ParametroPrioridad(null, Prioridad.URGENTE,
                        "Atención inmediata ficticia", 1, true));
        System.out.println("  Parámetro de prioridad configurado con id: " + parametro.getId());
        System.out.println("  Niveles de prioridad disponibles: "
                + parametrosController.listarNivelesPrioridad(administrador));
    }

    private void demoAgendasMedicas() {
        Doctor doctor = Objects.requireNonNull(doctorController.listarDoctores().stream().findFirst()
                .orElse(null), "médico de demostración");
        LocalDate fecha = LocalDate.now().plusDays(14);

        AgendaMedica agenda = agendaMedicaController.crearAgenda(administrativo,
                new AgendaMedica(null, doctor.getId(), fecha, LocalTime.of(9, 0),
                        LocalTime.of(12, 0), 6, true));
        System.out.println("  Agenda creada con id: " + agenda.getId() + " (" + agenda.getFecha()
                + " de " + agenda.getHoraInicio() + " a " + agenda.getHoraFin()
                + ", capacidad " + agenda.getCapacidad() + ")");

        ExcepcionAgenda excepcion = agendaMedicaController.bloquearExcepcion(administrativo,
                new ExcepcionAgenda(null, doctor.getId(), fecha, fecha, "Vacaciones demo"));
        System.out.println("  Bloqueo por vacaciones con id: " + excepcion.getId());

        System.out.println("  Agendas del médico: "
                + agendaMedicaController.listarAgendas(administrativo, doctor.getId()).size());
        System.out.println("  Excepciones del médico: "
                + agendaMedicaController.listarExcepciones(administrativo, doctor.getId()).size());
        System.out.println("  Franjas disponibles en el día bloqueado: "
                + agendaMedicaController.consultarDisponibilidad(administrativo, doctor.getId(),
                        fecha, fecha).size());

        agendaMedicaController.eliminarExcepcion(administrativo, excepcion.getId());
        List<HuecoAgenda> disponibilidad = agendaMedicaController.consultarDisponibilidad(
                administrativo, doctor.getId(), fecha, fecha);
        if (!disponibilidad.isEmpty()) {
            HuecoAgenda hueco = disponibilidad.get(0);
            System.out.println("  Tras retirar el bloqueo: " + hueco.getSlotsLibres()
                    + " huecos libres de " + hueco.getSlotsTotales());
        }
    }

    private void demoSolicitudes() {
        System.out.println("  Catálogo de pruebas (stub): "
                + solicitudController.listarTiposPrueba(medico).size() + " tipos");

        Paciente paciente = Objects.requireNonNull(
                pacienteController.buscarPacientePorDni(medico, "00000001A").orElse(null),
                "paciente de demostración");
        Doctor doctor = Objects.requireNonNull(doctorController.listarDoctores().stream().findFirst()
                .orElse(null), "médico de demostración");
        TipoPrueba tipo = Objects.requireNonNull(catalogo.obtenerPorId(1L).orElse(null),
                "tipo de prueba de demostración");

        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setPaciente(paciente);
        solicitud.setDoctor(doctor);
        solicitud.setTipoPrueba(tipo);
        solicitud.setPrioridad(Prioridad.ORDINARIA);
        solicitud.setIndicacionClinica("Control de demostración");
        solicitud.setJustificacion("Datos ficticios de demostración");
        solicitud.setConsentimientoInformadoAceptado(false);

        SolicitudPrueba guardada = solicitudController.prescribir(medico, solicitud);
        System.out.println("  Solicitud prescrita con id: " + guardada.getId()
                + " (catálogo " + guardada.getVersionCatalogo() + ")");
        System.out.println("  Solicitudes pendientes: "
                + solicitudController.listarPendientes(administrativo).size());
        System.out.println("  Solicitudes enviadas a HCE (stub): "
                + servicioHCE.getSolicitudesEnviadas().size());
    }

    private void demoSeguimientos() {
        SolicitudPrueba solicitud = solicitudRepository.findAll().stream().findFirst().orElse(null);
        if (solicitud == null || solicitud.getPaciente() == null) {
            System.out.println("  No hay solicitudes de demostración para programar seguimientos.");
            return;
        }

        LocalDate inicio = LocalDate.now().plusDays(7);
        ReglaSeguimiento regla = seguimientoController.programar(medico, solicitud.getId(),
                Periodicidad.SEMANAL, 2, inicio);
        System.out.println("  Regla aplicada con id: " + regla.getId() + " ("
                + regla.getNumeroSeguimientos() + " seguimientos)");

        List<Seguimiento> seguimientos = seguimientoController.listarPorPaciente(
                usuarioPaciente, solicitud.getPaciente().getId());
        System.out.println("  Seguimientos visibles para el paciente: " + seguimientos.size());

        if (seguimientos.size() >= 2) {
            Seguimiento cancelado = seguimientoController.cancelar(medico, seguimientos.get(0).getId());
            Seguimiento reprogramado = seguimientoController.reprogramar(administrativo,
                    seguimientos.get(1).getId(), inicio.plusDays(60));
            System.out.println("  Seguimiento cancelado: " + cancelado.getEstado());
            System.out.println("  Seguimiento reprogramado: " + reprogramado.getEstado());
        }
    }

    private void demoInformacionSeguimiento() {
        List<InformacionSeguimiento> propios =
                informacionSeguimientoController.listarMisSeguimientos(usuarioPaciente);
        System.out.println("  Seguimientos visibles para el paciente: " + propios.size());
        for (InformacionSeguimiento informacion : propios) {
            System.out.println("    Seguimiento #" + informacion.getSeguimientoId() + ": "
                    + informacion.getTipoPruebaNombre() + " ("
                    + informacion.getFechaPrevista() + ") [" + informacion.getEstado() + "]");
            System.out.println("      Recomendaciones: " + informacion.getRecomendaciones());
        }

        List<InformacionSeguimiento> revisiones =
                informacionSeguimientoController.listarRevisionesProgramadas(usuarioPaciente);
        System.out.println("  Revisiones programadas: " + revisiones.size());

        InformacionSeguimiento candidato = propios.stream()
                .filter(informacion -> informacion.getEstado() != EstadoSeguimiento.REPROGRAMADO)
                .findFirst()
                .orElse(null);
        if (candidato == null) {
            System.out.println("  No hay seguimientos pendientes de reprogramar.");
            return;
        }

        LocalDate nuevaFecha = LocalDate.now().plusDays(120);
        seguimientoController.reprogramar(administrativo, candidato.getSeguimientoId(),
                nuevaFecha);
        InformacionSeguimiento actualizado = informacionSeguimientoController.obtenerDetalle(
                usuarioPaciente, candidato.getSeguimientoId());
        System.out.println("  Tras reprogramar el seguimiento #" + actualizado.getSeguimientoId()
                + ": " + actualizado.getFechaPrevista() + " [" + actualizado.getEstado() + "]");
    }

    private void demoCitas() {
        Paciente paciente = Objects.requireNonNull(
                pacienteController.buscarPacientePorDni(administrativo, "00000001A").orElse(null),
                "paciente de demostración");
        Doctor doctor = Objects.requireNonNull(doctorController.listarDoctores().stream().findFirst()
                .orElse(null), "médico de demostración");
        LocalDate fecha = LocalDate.now().plusDays(7);
        LocalTime hora = LocalTime.of(10, 30);

        Cita creada = citaController.crearCita(new Cita(null, fecha, hora, "PENDIENTE",
                paciente, doctor));
        System.out.println("  Cita creada con id: " + creada.getId() + " (" + creada.getEstado() + ")");

        Cita asignada = citaController.asignarCita(creada.getId(), fecha, hora, administrativo);
        System.out.println("  Cita asignada: " + asignada.getEstado());

        Cita reprogramada = citaController.reprogramarCita(asignada.getId(), fecha,
                LocalTime.of(11, 0), administrativo);
        System.out.println("  Cita reprogramada a las " + reprogramada.getHora());

        Cita cancelada = citaController.cancelarCita(reprogramada.getId(), administrativo);
        System.out.println("  Cita cancelada: " + cancelada.getEstado());
    }

    private void demoEstadoSolicitudes() {
        List<SolicitudEstado> solicitudes = estadoSolicitudesController
                .listarMisSolicitudes(medico);
        System.out.println("  Solicitudes del médico: " + solicitudes.size());
        solicitudes.stream()
                .filter(solicitud -> solicitud.getEstado() == EstadoSolicitud.PENDIENTE)
                .findFirst()
                .ifPresent(solicitud -> {
                    SolicitudEstado actualizada = estadoSolicitudesController.actualizarEstado(
                            administrativo, solicitud.getSolicitudId(), EstadoSolicitud.CITADA);
                    System.out.println("  Estado actualizado: solicitud "
                            + solicitud.getSolicitudId() + " -> " + actualizada.getEstado());
                });
        List<SolicitudEstado> actualizadas = estadoSolicitudesController
                .listarMisSolicitudes(medico);
        if (!actualizadas.isEmpty()) {
            System.out.println("  Primera solicitud: "
                    + actualizadas.get(0).getSolicitudId() + " ["
                    + actualizadas.get(0).getEstado() + "]");
        }
        LocalDate lunes = LocalDate.of(2026, 11, 30);
        List<HuecoAgenda> agenda = estadoSolicitudesController
                .listarDisponibilidadAgenda(medico, lunes, lunes);
        if (agenda.isEmpty()) {
            System.out.println("  Sin agenda configurada para el periodo.");
        } else {
            HuecoAgenda hueco = agenda.get(0);
            System.out.println("  Agenda " + hueco.getFecha() + ": " + hueco.getSlotsLibres()
                    + " huecos libres de " + hueco.getSlotsTotales());
        }
    }

    private void demoInformesOperativos() {
        LocalDate hoy = LocalDate.now();
        LocalDate desde = hoy.minusDays(7);
        LocalDate hasta = hoy.plusDays(7);
        InformeOperativo ocupacion = informeOperativoController.generarOcupacion(
                administrativo, desde, hasta);
        System.out.println("  Ocupación: " + ocupacion.getFilas().size() + " filas");
        InformeOperativo espera = informeOperativoController.generarTiemposEspera(
                administrativo, desde, hasta);
        System.out.println("  Tiempos de espera: " + espera.getFilas().size() + " filas");
        InformeOperativo cancelaciones = informeOperativoController.generarCancelaciones(
                administrativo, desde, hasta);
        System.out.println("  Cancelaciones: " + cancelaciones.getFilas().size() + " filas");
        String csv = informeOperativoController.exportar(administrativo, ocupacion);
        System.out.println("  Exportación CSV: " + (csv.isBlank() ? "vacía" : "generada"));
    }

    private void demoEstadisticasMedico() {
        LocalDate hoy = LocalDate.now();
        EstadisticasMedico estadisticas = estadisticaMedicoController.obtenerEstadisticas(
                medico, hoy.minusDays(30), hoy.plusDays(30));
        System.out.println("  Médico: " + estadisticas.getDoctorNombre());
        System.out.println("  Solicitudes: " + estadisticas.getTotalSolicitudes()
                + " (espera media días: " + estadisticas.getTiempoEsperaMedioDias() + ")");
        System.out.println("  Recursos analizados: " + estadisticas.getUsoRecursos().size());
        System.out.println("  Adherencia seguimiento: " + estadisticas.getPorcentajeAdherencia()
                + "% (" + estadisticas.getSeguimientosAdheridos() + "/"
                + estadisticas.getTotalSeguimientos() + ")");
    }

    private void demoEstadisticasGlobales() {
        LocalDate hoy = LocalDate.now();
        EstadisticasGlobales globales = estadisticaGlobalController.obtenerEstadisticas(
                administrador, hoy.minusDays(7), hoy.plusDays(7), null, null, null);
        System.out.println("  Filas del reporte: " + globales.getFilas().size());
        EstadisticasGlobales citas = estadisticaGlobalController.obtenerEstadisticas(
                administrador, hoy.minusDays(7), hoy.plusDays(7), "CITAS", null, null);
        System.out.println("  Filas de citas: " + citas.getFilas().size());
        String csv = estadisticaGlobalController.exportar(administrador, globales);
        System.out.println("  Exportación CSV: " + (csv.isBlank() ? "vacía" : "generada"));
    }

    private void demoRealizacion() {
        SolicitudPrueba solicitud = Objects.requireNonNull(
                solicitudController.listarPendientes(medico).stream().findFirst().orElse(null),
                "solicitud de demostración");
        Cita cita = citaController.crearCita(new Cita(null, LocalDate.now(), LocalTime.of(12, 0),
                "PENDIENTE", solicitud.getPaciente(), solicitud.getDoctor()));
        citaController.asignarCita(cita.getId(), cita.getFecha(), cita.getHora(), administrativo);

        Incidencia incidencia = new Incidencia();
        incidencia.setDescripcion("Incidencia ficticia sin afectación clínica");
        RegistroRealizacion realizacion = new RegistroRealizacion();
        realizacion.setCitaId(cita.getId());
        realizacion.setSolicitudId(solicitud.getId());
        realizacion.setIncidencias(List.of(incidencia));

        RegistroRealizacion guardado = registroController.registrar(medico, realizacion);
        System.out.println("  Cita tras la realización: " + guardado.getEstadoCita());
        System.out.println("  Fecha y hora de realización: " + guardado.getFechaHoraRealizacion());
        System.out.println("  Incidencias vinculadas a la prueba: "
                + registroController.listarIncidenciasPorSolicitud(medico, solicitud.getId()).size());
        System.out.println("  Incidencias vinculadas al paciente: " + registroController
                .listarIncidenciasPorPaciente(medico, solicitud.getPaciente().getId()).size());
    }

    private void demoListasEspera() {
        Paciente paciente = Objects.requireNonNull(
                pacienteController.buscarPacientePorDni(administrativo, "00000001A").orElse(null),
                "paciente de demostración");
        Doctor doctor = Objects.requireNonNull(doctorController.listarDoctores().stream().findFirst()
                .orElse(null), "médico de demostración");
        TipoPrueba tipo = Objects.requireNonNull(catalogo.obtenerPorId(1L).orElse(null),
                "tipo de prueba de demostración");

        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setPaciente(paciente);
        solicitud.setDoctor(doctor);
        solicitud.setTipoPrueba(tipo);
        solicitud.setPrioridad(Prioridad.ORDINARIA);
        solicitud.setIndicacionClinica("Seguimiento de lista de espera");
        solicitud.setJustificacion("Datos ficticios de demostración");
        solicitud.setConsentimientoInformadoAceptado(false);
        SolicitudPrueba guardada = solicitudController.prescribir(medico, solicitud);

        LocalDate fecha = LocalDate.of(2026, 11, 30);
        Cita cita = citaController.crearCita(new Cita(null, null, null, "PENDIENTE",
                paciente, doctor));
        ListaEspera entrada = listaEsperaController.agregar(administrativo, guardada.getId(),
                cita.getId(), Prioridad.URGENTE);
        System.out.println("  Entrada de lista de espera con id: " + entrada.getId()
                + " (" + entrada.getEstado() + ", prioridad " + entrada.getPrioridad() + ")");
        System.out.println("  Entradas pendientes: "
                + listaEsperaController.listarPendientes(administrativo, null).size());
        System.out.println("  Primer hueco del doctor: "
                + listaEsperaController.buscarHueco(administrativo, doctor.getId(), fecha)
                        .map(LocalTime::toString).orElse("sin hueco"));
        ListaEspera asignada = listaEsperaController.asignarSiguiente(administrativo,
                tipo.getId(), doctor.getId(), fecha);
        System.out.println("  Entrada asignada: " + asignada.getEstado());
        System.out.println("  Cita confirmada: "
                + citaController.obtenerCita(asignada.getCitaId()).orElseThrow().getEstado());
    }

    private void demoInformes() {
        SolicitudPrueba solicitud = Objects.requireNonNull(
                solicitudController.listarPendientes(medico).stream().findFirst().orElse(null),
                "solicitud de demostración");

        InformeClinico borrador = informeController.crear(medico, new InformeClinico(null,
                Instant.now(), "Exploración ficticia de demostración", "Sin hallazgos ficticios",
                EstadoInforme.BORRADOR, solicitud, solicitud.getPaciente(), solicitud.getDoctor()));
        System.out.println("  Informe creado con id: " + borrador.getId() + " (" + borrador.getEstado() + ")");

        InformeClinico firmado = informeController.firmar(medico, borrador.getId());
        System.out.println("  Informe firmado: " + firmado.getEstado());
        System.out.println("  Informes del paciente: "
                + informeController.listarPorPaciente(medico, solicitud.getPaciente().getId()).size());
        System.out.println("  Imágenes del estudio (stub): "
                + informeController.listarImagenes(medico, solicitud.getId()).size());
        System.out.println("  Informes enviados a HCE (stub): "
                + servicioHCE.getInformesEnviados().size());
    }

    private void demoHistorialPruebas() {
        Paciente paciente = Objects.requireNonNull(
                pacienteController.buscarPacientePorDni(administrativo, "00000001A").orElse(null),
                "paciente de demostración");
        SolicitudPrueba solicitud = solicitudRepository.findAll().stream()
                .filter(actual -> !informeRepository.findBySolicitudId(actual.getId()).isEmpty())
                .findFirst()
                .orElseGet(() -> solicitudRepository.findAll().stream().findFirst().orElse(null));
        if (solicitud == null) {
            System.out.println("  No hay solicitudes de demostración para el historial.");
            return;
        }
        solicitud.setEstado(EstadoSolicitud.INFORMADA);
        solicitudRepository.save(solicitud);
        if (registroRepository.findBySolicitudId(solicitud.getId()).isEmpty()) {
            registroRepository.save(new RegistroRealizacion(null, null, solicitud.getId(),
                    paciente.getId(), "REALIZADA", Instant.now(), null));
        }
        List<EntradaHistorialPrueba> historial =
                historialPruebasController.listarMisPruebas(usuarioPaciente);
        System.out.println("  Pruebas en el historial: " + historial.size());
        if (!historial.isEmpty()) {
            EntradaHistorialPrueba primera = historial.get(0);
            System.out.println("  Primera prueba: " + primera.getTipoPruebaNombre()
                    + " (" + primera.getEstado() + ")");
            EntradaHistorialPrueba detalle = historialPruebasController.obtenerDetalle(
                    usuarioPaciente, primera.getSolicitudId());
            System.out.println("  Informe disponible: "
                    + (detalle.getInformeContenido() != null));
        }
    }

    private void demoIncidenciasEncuestas() {
        SolicitudPrueba solicitud = solicitudRepository.findAll().stream().findFirst().orElse(null);
        IncidenciaPaciente incidencia = new IncidenciaPaciente();
        incidencia.setSolicitudId(solicitud == null ? null : solicitud.getId());
        incidencia.setCategoria("Atenci?n");
        incidencia.setDescripcion("Incidencia de demostraci?n registrada por el paciente");
        IncidenciaPaciente registrada = incidenciaEncuestaController.registrarIncidencia(
                usuarioPaciente, incidencia);
        System.out.println("  Incidencia registrada con seguimiento: " + registrada.getId()
                + " (" + registrada.getEstado() + ")");
        System.out.println("  Incidencias visibles para administraci?n: "
                + incidenciaEncuestaController.listarIncidencias(administrativo).size());
        IncidenciaPaciente actualizada = incidenciaEncuestaController.cambiarEstadoIncidencia(
                administrativo, registrada.getId(), es.sescam.servidor.model.EstadoIncidencia.EN_REVISION);
        System.out.println("  Estado actualizado: " + actualizada.getEstado());

        if (solicitud != null) {
            EncuestaSatisfaccion encuesta = new EncuestaSatisfaccion();
            encuesta.setSolicitudId(solicitud.getId());
            encuesta.setPuntuacion(5);
            encuesta.setComentario("Atenci?n correcta en la prueba de demostraci?n");
            EncuestaSatisfaccion guardada = incidenciaEncuestaController.responderEncuesta(
                    usuarioPaciente, encuesta);
            System.out.println("  Encuesta registrada para solicitud " + guardada.getSolicitudId());
        }
    }

    private void demoNotificaciones() {
        Paciente paciente = Objects.requireNonNull(
                pacienteController.buscarPacientePorDni(administrativo, "00000001A").orElse(null),
                "paciente de demostración");
        Doctor doctor = Objects.requireNonNull(doctorController.listarDoctores().stream().findFirst()
                .orElse(null), "médico de demostración");
        LocalDate hoy = LocalDate.now();
        LocalDate fechaCita = hoy.plusDays(1);

        Cita cita = citaRepository.findAll().stream()
                .filter(actual -> fechaCita.equals(actual.getFecha())
                        && !"CANCELADA".equals(actual.getEstado()))
                .findFirst()
                .orElseGet(() -> citaController.crearCita(new Cita(null, fechaCita,
                        LocalTime.of(9, 30), "CONFIRMADA", paciente, doctor)));
        System.out.println("  Cita para el recordatorio: " + cita.getId()
                + " (" + cita.getFecha() + ")");

        List<Notificacion> recordatorios =
                notificacionController.procesarRecordatorios(administrativo, hoy);
        System.out.println("  Recordatorios procesados: " + recordatorios.size());
        for (Notificacion notificacion : recordatorios) {
            System.out.println("    " + notificacion.getTipo() + " -> "
                    + notificacion.getEstado() + " (" + notificacion.getDestinatario() + ")");
        }

        System.out.println("  Histórico del paciente (consulta propia): "
                + notificacionController.listarPorPaciente(usuarioPaciente, paciente.getId()).size());

        InformeClinico informe = informeRepository.findAll().stream().findFirst().orElse(null);
        if (informe != null) {
            Notificacion aviso = notificacionController.notificarInformeDisponible(medico,
                    informe.getId());
            System.out.println("  Aviso de informe disponible: " + aviso.getEstado());
        }

        SolicitudPrueba solicitud = solicitudRepository.findAll().stream()
                .filter(actual -> actual.getPreparacionPrevia() != null
                        && !actual.getPreparacionPrevia().isBlank())
                .findFirst()
                .orElseGet(() -> prescribirSolicitudConPreparacion(paciente, doctor));

        proveedorNotificaciones.marcarDestinoFallido(paciente.getEmail());
        Notificacion preparacion = notificacionController.enviarPreparacion(medico,
                solicitud.getId());
        System.out.println("  Preparación con destino fallido: " + preparacion.getEstado()
                + " (intentos " + preparacion.getIntentos() + ")");

        proveedorNotificaciones.limpiarDestinosFallidos();
        Notificacion reintentada = notificacionController.reintentar(administrativo,
                preparacion.getId());
        System.out.println("  Preparación tras reintento: " + reintentada.getEstado()
                + " (intentos " + reintentada.getIntentos() + ")");
        System.out.println("  Notificaciones fallidas reenviadas en bloque: "
                + notificacionController.reintentarPendientes(administrativo));
    }

    private SolicitudPrueba prescribirSolicitudConPreparacion(Paciente paciente, Doctor doctor) {
        TipoPrueba tipo = Objects.requireNonNull(catalogo.obtenerPorId(3L).orElse(null),
                "tipo de prueba con preparación");
        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setPaciente(paciente);
        solicitud.setDoctor(doctor);
        solicitud.setTipoPrueba(tipo);
        solicitud.setPrioridad(Prioridad.ORDINARIA);
        solicitud.setIndicacionClinica("Preparación de demostración");
        solicitud.setJustificacion("Datos ficticios de demostración");
        solicitud.setConsentimientoInformadoAceptado(false);
        return solicitudController.prescribir(medico, solicitud);
    }

    private void demoAuditoria() {
        List<RegistroAuditoria> pistas = auditoriaController.consultarPistas(administrador,
                new FiltroAuditoria(null, "cita", null, null, null));
        System.out.println("  Pistas relativas a citas consultadas por el administrador: "
                + pistas.size());
        System.out.println("  Política de retención aplicada: 90 días (configurada en el arranque)");
    }

    private void demoIntegracionHospitalaria() {
        List<AntecedenteClinico> antecedentes = integracionController.obtenerAntecedentes(medico,
                TOKEN_MEDICO, 1L);
        System.out.println("  Antecedentes recuperados de la HCE (stub): " + antecedentes.size());

        SolicitudPrueba solicitud = solicitudRepository.findAll().stream().findFirst().orElse(null);
        if (solicitud != null) {
            integracionController.enviarSolicitud(medico, TOKEN_MEDICO, solicitud);
            System.out.println("  Solicitud " + solicitud.getId()
                    + " enviada a la HCE como mensaje HL7 2.5.1");
        }

        InformeClinico informe = informeRepository.findAll().stream().findFirst().orElse(null);
        if (informe != null) {
            integracionController.enviarInforme(medico, TOKEN_MEDICO, informe);
            System.out.println("  Informe " + informe.getId()
                    + " enviado a la HCE como recurso FHIR R4");
        }

        Paciente paciente = pacienteController.buscarPacientePorDni(administrativo, "00000001A")
                .orElse(null);
        if (paciente != null) {
            integracionController.sincronizarPaciente(administrativo, TOKEN_ADMINISTRATIVO,
                    paciente, OperacionAdmision.MODIFICACION);
            System.out.println("  Datos demográficos del paciente " + paciente.getId()
                    + " sincronizados con Admisión");
            MensajeIntegracion mensajeDicom = ConstructorMensajesIntegracion.estudioDICOM(
                    "1.2.840.113619.2.55.3.604688.1", "1.2.840.113619.2.55.3.604688.1.1",
                    "1.2.840.113619.2.55.3.604688.1.1.1", "RX");
            System.out.println("  Imágenes del estudio en el RIS/PACS (stub): "
                    + integracionController.listarImagenes(medico, TOKEN_MEDICO, mensajeDicom)
                            .size());
        }

        System.out.println("  Fallos de integración registrados: "
                + integracionController.consultarFallos(administrador, TOKEN_ADMIN).size());
    }

    private Usuario registrarUsuario(String id, String nombreUsuario, String nombreCompleto, Rol rol) {
        Usuario usuario = Objects.requireNonNull(gestionUsuariosController.crearUsuario(
                administrador, id, nombreUsuario, nombreCompleto, EnumSet.of(rol)),
                "usuario de demostración");
        sso.registrarSesion("token-" + id, usuario);
        sesionesIntegracion.registrarIdentidad("token-" + id, usuario);
        return usuario;
    }

    private void ejecutarEtapa(String titulo, Runnable accion) {
        System.out.println("[" + titulo + "]");
        try {
            accion.run();
        } catch (RuntimeException excepcion) {
            System.out.println("  No se pudo completar la etapa: " + excepcion.getMessage());
        }
    }
}
