package es.sescam.cliente;

import es.sescam.cliente.view.PanelFuncionalidad;
import es.sescam.cliente.view.PanelFuncionalidad.Accion;
import es.sescam.cliente.view.VistaTexto;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import es.sescam.cliente.controller.AgendaMedicaController;
import es.sescam.cliente.controller.AgendaMedicaControllerImpl;
import es.sescam.cliente.controller.AuditoriaController;
import es.sescam.cliente.controller.AuditoriaControllerImpl;
import es.sescam.cliente.controller.CitaController;
import es.sescam.cliente.controller.CitaControllerImpl;
import es.sescam.cliente.controller.DoctorController;
import es.sescam.cliente.controller.DoctorControllerImpl;
import es.sescam.cliente.controller.EstadisticaGlobalController;
import es.sescam.cliente.controller.EstadisticaGlobalControllerImpl;
import es.sescam.cliente.controller.EstadisticaMedicoController;
import es.sescam.cliente.controller.EstadisticaMedicoControllerImpl;
import es.sescam.cliente.controller.EstadoSolicitudesController;
import es.sescam.cliente.controller.EstadoSolicitudesControllerImpl;
import es.sescam.cliente.controller.HistorialPruebasController;
import es.sescam.cliente.controller.HistorialPruebasControllerImpl;
import es.sescam.cliente.controller.IncidenciaEncuestaController;
import es.sescam.cliente.controller.IncidenciaEncuestaControllerImpl;
import es.sescam.cliente.controller.InformacionSeguimientoController;
import es.sescam.cliente.controller.InformacionSeguimientoControllerImpl;
import es.sescam.cliente.controller.InformeClinicoController;
import es.sescam.cliente.controller.InformeClinicoControllerImpl;
import es.sescam.cliente.controller.InformeOperativoController;
import es.sescam.cliente.controller.InformeOperativoControllerImpl;
import es.sescam.cliente.controller.IntegracionHospitalariaController;
import es.sescam.cliente.controller.IntegracionHospitalariaControllerImpl;
import es.sescam.cliente.controller.ListaEsperaController;
import es.sescam.cliente.controller.ListaEsperaControllerImpl;
import es.sescam.cliente.controller.NotificacionController;
import es.sescam.cliente.controller.NotificacionControllerImpl;
import es.sescam.cliente.controller.PacienteController;
import es.sescam.cliente.controller.PacienteControllerImpl;
import es.sescam.cliente.controller.ParametrosMaestrosController;
import es.sescam.cliente.controller.ParametrosMaestrosControllerImpl;
import es.sescam.cliente.controller.RegistroRealizacionController;
import es.sescam.cliente.controller.RegistroRealizacionControllerImpl;
import es.sescam.cliente.controller.SeguimientoController;
import es.sescam.cliente.controller.SeguimientoControllerImpl;
import es.sescam.cliente.controller.SolicitudPruebaController;
import es.sescam.cliente.controller.SolicitudPruebaControllerImpl;
import es.sescam.cliente.controller.UsuarioController;
import es.sescam.cliente.controller.UsuarioControllerImpl;
import es.sescam.cliente.model.AuditoriaDTO;
import es.sescam.cliente.model.AgendaMedicaDTO;
import es.sescam.cliente.model.CitaDTO;
import es.sescam.cliente.model.ExcepcionAgendaDTO;
import es.sescam.cliente.model.FiltroAuditoriaDTO;
import es.sescam.cliente.model.DoctorDTO;
import es.sescam.cliente.model.EntradaHistorialPruebaDTO;
import es.sescam.cliente.model.EncuestaSatisfaccionDTO;
import es.sescam.cliente.model.IncidenciaPacienteDTO;
import es.sescam.cliente.model.EstadisticasGlobalesDTO;
import es.sescam.cliente.model.EstadisticasMedicoDTO;
import es.sescam.cliente.model.EstadoSolicitud;
import es.sescam.cliente.model.FilaEstadisticaDTO;
import es.sescam.cliente.model.RolEstadistica;
import es.sescam.cliente.model.HorarioAtencionDTO;
import es.sescam.cliente.model.HuecoAgendaDTO;
import es.sescam.cliente.model.SolicitudEstadoDTO;
import es.sescam.cliente.model.AntecedenteClinicoDTO;
import es.sescam.cliente.model.FalloIntegracionDTO;
import es.sescam.cliente.model.ImagenMedicaDTO;
import es.sescam.cliente.model.IncidenciaDTO;
import es.sescam.cliente.model.InformacionSeguimientoDTO;
import es.sescam.cliente.model.InformeClinicoDTO;
import es.sescam.cliente.model.InformeOperativoDTO;
import es.sescam.cliente.model.ListaEsperaDTO;
import es.sescam.cliente.model.MensajeIntegracionDTO;
import es.sescam.cliente.model.NotificacionDTO;
import es.sescam.cliente.model.OperacionAdmision;
import es.sescam.cliente.model.PacienteDTO;
import es.sescam.cliente.model.RegistroRealizacionDTO;
import es.sescam.cliente.model.ParametroPrioridadDTO;
import es.sescam.cliente.model.PeriodicidadDTO;
import es.sescam.cliente.model.PoliticaCitacionDTO;
import es.sescam.cliente.model.PrioridadSolicitud;
import es.sescam.cliente.model.ProtocoloDTO;
import es.sescam.cliente.model.ReglaSeguimientoDTO;
import es.sescam.cliente.model.SeguimientoDTO;
import es.sescam.cliente.model.SolicitudPruebaDTO;
import es.sescam.cliente.model.TipoMensajeIntegracion;
import es.sescam.cliente.model.TipoPruebaDTO;
import es.sescam.cliente.service.http.ApiClienteProxy;
import es.sescam.cliente.service.AuditoriaApiClient;
import es.sescam.cliente.service.AgendaMedicaApiClient;
import es.sescam.cliente.service.CitaApiClient;
import es.sescam.cliente.service.DoctorApiClient;
import es.sescam.cliente.service.EstadisticaGlobalApiClient;
import es.sescam.cliente.service.EstadisticaMedicoApiClient;
import es.sescam.cliente.service.EstadoSolicitudesApiClient;
import es.sescam.cliente.service.HistorialPruebasApiClient;
import es.sescam.cliente.service.IncidenciaEncuestaApiClient;
import es.sescam.cliente.service.InformeClinicoApiClient;
import es.sescam.cliente.service.InformeOperativoApiClient;
import es.sescam.cliente.service.InformacionSeguimientoApiClient;
import es.sescam.cliente.service.IntegracionHospitalariaApiClient;
import es.sescam.cliente.service.ListaEsperaApiClient;
import es.sescam.cliente.service.NotificacionApiClient;
import es.sescam.cliente.service.PacienteApiClient;
import es.sescam.cliente.service.ParametrosMaestrosApiClient;
import es.sescam.cliente.service.RegistroRealizacionApiClient;
import es.sescam.cliente.service.SeguimientoApiClient;
import es.sescam.cliente.service.SolicitudPruebaApiClient;
import es.sescam.cliente.service.UsuarioApiClient;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Sesion;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.view.AuditoriaView;
import es.sescam.cliente.view.AgendaMedicaView;
import es.sescam.cliente.view.CitaView;
import es.sescam.cliente.view.DoctorView;
import es.sescam.cliente.view.EstadisticaGlobalView;
import es.sescam.cliente.view.EstadisticaMedicoView;
import es.sescam.cliente.view.EstadoSolicitudesView;
import es.sescam.cliente.view.HistorialPruebasView;
import es.sescam.cliente.view.IncidenciaEncuestaView;
import es.sescam.cliente.view.InformeClinicoView;
import es.sescam.cliente.view.InformeOperativoView;
import es.sescam.cliente.view.InformacionSeguimientoView;
import es.sescam.cliente.view.IntegracionHospitalariaView;
import es.sescam.cliente.view.ListaEsperaView;
import es.sescam.cliente.view.LoginDialog;
import es.sescam.cliente.view.NotificacionView;
import es.sescam.cliente.view.PacienteView;
import es.sescam.cliente.view.ParametrosMaestrosView;
import es.sescam.cliente.view.RegistroRealizacionView;
import es.sescam.cliente.view.SeguimientoView;
import es.sescam.cliente.view.SolicitudPruebaView;

/**
 * Punto de entrada de la aplicación de escritorio del SESCAM.
 * <p>
 * Presenta una ventana Swing con un menú principal y una pestaña por cada
 * funcionalidad implementada en el cliente. Cada pestaña cablea, en este único
 * sitio, un {@code *ApiClient}, una vista de texto y su controlador de
 * presentación. La vista solo muestra resultados; las reglas de negocio siguen
 * residiendo en el servidor y la validación de las peticiones en los contratos
 * de la API.
 * </p>
 * <p>
 * Los clientes API son proxies HTTP reales contra el servidor; el token SSO del
 * panel de identidad se envía en la cabecera {@code Authorization}.
 * </p>
 */
public final class ClienteMain {

    private final String baseUrl;
    private final ApiClienteProxy api;
    private final Sesion sesion;
    private final JTabbedPane pestañas = new JTabbedPane();

    /**
     * Abre la aplicación de escritorio.
     *
     * @param args si se indica, el primer argumento es la URL base de la API
     */
    public static void main(String[] args) {
        String url = args.length > 0 ? args[0] : "http://localhost:8080";
        SwingUtilities.invokeLater(() -> new LoginDialog(url).mostrar()
                .ifPresent(sesion -> new ClienteMain(url, sesion).mostrar()));
    }

    private ClienteMain(String baseUrl, Sesion sesion) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
        this.sesion = Objects.requireNonNull(sesion, "sesion");
        this.api = new ApiClienteProxy(baseUrl);
    }

    private void mostrar() {
        JFrame ventana = new JFrame("SESCAM - Gestión de radiodiagnóstico");
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        crearPestañas();
        ventana.setJMenuBar(crearMenu(ventana));
        ventana.add(crearPanelIdentidad(ventana), BorderLayout.NORTH);
        ventana.add(pestañas, BorderLayout.CENTER);
        ventana.pack();
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    private JMenuBar crearMenu(JFrame ventana) {
        JMenuBar barra = new JMenuBar();

        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem salir = new JMenuItem("Salir");
        salir.addActionListener(evento -> ventana.dispose());
        menuArchivo.add(salir);
        barra.add(menuArchivo);

        JMenu menuFuncionalidades = new JMenu("Funcionalidades");
        for (int indice = 0; indice < pestañas.getTabCount(); indice++) {
            final int seleccion = indice;
            JMenuItem item = new JMenuItem(pestañas.getTitleAt(indice));
            item.addActionListener(evento -> pestañas.setSelectedIndex(seleccion));
            menuFuncionalidades.add(item);
        }
        barra.add(menuFuncionalidades);

        JMenu menuAyuda = new JMenu("Ayuda");
        JMenuItem acercaDe = new JMenuItem("Acerca de");
        acercaDe.addActionListener(evento -> JOptionPane.showMessageDialog(ventana,
                "SESCAM - Cliente de demostración\n"
                        + "URL base de la API: " + baseUrl + "\n"
                        + "Sesión: " + sesion.nombre() + " (" + sesion.rol() + ")",
                "Acerca de", JOptionPane.INFORMATION_MESSAGE));
        menuAyuda.add(acercaDe);
        barra.add(menuAyuda);
        return barra;
    }

    private JPanel crearPanelIdentidad(JFrame ventana) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Sesión"));
        panel.add(new JLabel("Usuario: " + sesion.nombre()));
        panel.add(new JLabel("DNI: " + sesion.dni()));
        panel.add(new JLabel("Rol: " + sesion.rol()));
        JButton cerrar = new JButton("Cerrar sesión");
        cerrar.addActionListener(evento -> {
            ventana.dispose();
            main(new String[] {baseUrl});
        });
        panel.add(cerrar);
        return panel;
    }

    private Supplier<Solicitante> solicitanteActual() {
        return () -> new Solicitante(sesion.dni(), sesion.rol(), sesion.token());
    }

    private void crearPestañas() {
        if (visible("Pacientes")) {
            pestañas.addTab("Pacientes", crearPanelPacientes());
        }
        if (visible("Historial de pruebas")) {
            pestañas.addTab("Historial de pruebas", crearPanelHistorialPruebas());
        }
        if (visible("Médicos")) {
            pestañas.addTab("Médicos", crearPanelDoctores());
        }
        if (visible("Citas")) {
            pestañas.addTab("Citas", crearPanelCitas());
        }
        if (visible("Estado de solicitudes")) {
            pestañas.addTab("Estado de solicitudes", crearPanelEstadoSolicitudes());
        }
        if (visible("Realización de pruebas")) {
            pestañas.addTab("Realización de pruebas", crearPanelRealizacion());
        }
        if (visible("Seguimientos")) {
            pestañas.addTab("Seguimientos", crearPanelSeguimientos());
        }
        if (visible("Mi seguimiento")) {
            pestañas.addTab("Mi seguimiento", crearPanelInformacionSeguimiento());
        }
        if (visible("Listas de espera")) {
            pestañas.addTab("Listas de espera", crearPanelListasEspera());
        }
        if (visible("Solicitudes de prueba")) {
            pestañas.addTab("Solicitudes de prueba", crearPanelSolicitudes());
        }
        if (visible("Informes clínicos")) {
            pestañas.addTab("Informes clínicos", crearPanelInformes());
        }
        if (visible("Informes operativos")) {
            pestañas.addTab("Informes operativos", crearPanelInformesOperativos());
        }
        if (visible("Estadísticas globales")) {
            pestañas.addTab("Estadísticas globales", crearPanelEstadisticasGlobales());
        }
        if (visible("Estadísticas médico")) {
            pestañas.addTab("Estadísticas médico", crearPanelEstadisticasMedico());
        }
        if (visible("Notificaciones")) {
            pestañas.addTab("Notificaciones", crearPanelNotificaciones());
        }
        if (visible("Parámetros maestros")) {
            pestañas.addTab("Parámetros maestros", crearPanelParametros());
        }
        if (visible("Agendas médicas")) {
            pestañas.addTab("Agendas médicas", crearPanelAgendas());
        }
        if (visible("Auditoría")) {
            pestañas.addTab("Auditoría", crearPanelAuditoria());
        }
        if (visible("Usuarios y roles")) {
            pestañas.addTab("Usuarios y roles", crearPanelUsuarios());
        }
        if (visible("Integración hospitalaria")) {
            pestañas.addTab("Integración hospitalaria", crearPanelIntegracionHospitalaria());
        }
        if (visible("Incidencias y encuestas")) {
            pestañas.addTab("Incidencias y encuestas", crearPanelIncidenciasEncuestas());
        }
    }

    private boolean visible(String titulo) {
        return switch (sesion.rol()) {
            case ADMINISTRADOR -> true;
            case DOCTOR -> Set.of("Pacientes", "Historial de pruebas", "Médicos", "Citas",
                    "Estado de solicitudes", "Realización de pruebas", "Seguimientos",
                    "Solicitudes de prueba", "Informes clínicos", "Estadísticas médico",
                    "Notificaciones", "Integración hospitalaria").contains(titulo);
            case PACIENTE -> Set.of("Citas", "Historial de pruebas", "Mi seguimiento",
                    "Notificaciones", "Incidencias y encuestas").contains(titulo);
        };
    }

    private JPanel crearPanelPacientes() {
        VistaTexto vista = new VistaTexto();
        PacienteController controlador = new PacienteControllerImpl(
                api.crear(PacienteApiClient.class, "pacientes"), vista);

        List<Accion> acciones = new ArrayList<>();
        acciones.add(new Accion("Listar", (s, p) -> controlador.listarPacientes(s)));
        acciones.add(new Accion("Consultar por ID",
                (s, p) -> controlador.consultarPaciente(s, p.numero(0))));
        acciones.add(new Accion("Buscar por DNI",
                (s, p) -> controlador.buscarPorDni(s, p.texto(1))));
        if (esAdministrador()) {
            acciones.add(new Accion("Alta de ejemplo",
                    (s, p) -> controlador.crearPaciente(s, pacienteEjemplo())));
            acciones.add(new Accion("Dar de baja",
                    (s, p) -> controlador.darDeBajaPaciente(s, p.numero(0))));
        }
        String titulo = esAdministrador() ? "Gestión de pacientes (CU-12)"
                : "Consulta de pacientes (CU-12)";
        return crearPanel(titulo, new String[] {"ID paciente", "DNI"}, vista, acciones);
    }

    private JPanel crearPanelHistorialPruebas() {
        VistaTexto vista = new VistaTexto();
        HistorialPruebasController controlador = new HistorialPruebasControllerImpl(
                api.crear(HistorialPruebasApiClient.class, "historial"), vista);

        return crearPanel("Historial de pruebas (CU-03)",
                new String[] {"ID solicitud"}, vista,
                new Accion("Mis pruebas", (s, p) -> controlador.consultarMisPruebas(s)),
                new Accion("Detalle",
                        (s, p) -> controlador.consultarDetalle(s, p.numero(0))));
    }

    private JPanel crearPanelIncidenciasEncuestas() {
        VistaTexto vista = new VistaTexto();
        IncidenciaEncuestaController controlador = new IncidenciaEncuestaControllerImpl(
                api.crear(IncidenciaEncuestaApiClient.class, "incidencias"), vista);

        List<Accion> acciones = new ArrayList<>();
        acciones.add(new Accion("Registrar incidencia",
                (s, p) -> controlador.registrarIncidencia(s, incidenciaEjemplo(p))));
        acciones.add(new Accion("Consultar incidencia",
                (s, p) -> controlador.consultarIncidencia(s, p.numero(0))));
        if (!esPaciente()) {
            acciones.add(new Accion("Listar incidencias",
                    (s, p) -> controlador.listarIncidencias(s)));
        }
        if (esAdministrador()) {
            acciones.add(new Accion("Cambiar estado",
                    (s, p) -> controlador.cambiarEstadoIncidencia(s, p.numero(0), p.texto(4))));
        }
        acciones.add(new Accion("Responder encuesta",
                (s, p) -> controlador.responderEncuesta(s, encuestaEjemplo(p))));

        return crearPanel("Incidencias y encuestas (CU-04)",
                new String[] {"ID incidencia", "ID solicitud/prueba", "Categoría", "Descripción",
                        "Nuevo estado", "Puntuación (1-5)", "Comentario"}, vista, acciones);
    }

    private JPanel crearPanelDoctores() {
        VistaTexto vista = new VistaTexto();
        DoctorController controlador = new DoctorControllerImpl(
                api.crear(DoctorApiClient.class, "medicos"), vista);

        return crearPanel("Consulta de médicos (CU-01)",
                new String[] {"ID médico"}, vista,
                new Accion("Listar", (s, p) -> controlador.listarDoctores(s)),
                new Accion("Consultar por ID",
                        (s, p) -> controlador.consultarDoctor(s, p.numero(0))));
    }

    private JPanel crearPanelCitas() {
        VistaTexto vista = new VistaTexto();
        CitaController controlador = new CitaControllerImpl(
                api.crear(CitaApiClient.class, "citas"), vista);

        if (sesion.rol() == RolSolicitante.PACIENTE) {
            Long pacienteId = sesion.pacienteId();
            return crearPanel("Mis citas (CU-01)",
                    new String[] {"ID cita", "Fecha (yyyy-MM-dd)", "Hora (HH:mm)", "Motivo"},
                    vista,
                    new Accion("Mis citas", (s, p) -> {
                        if (pacienteId == null) {
                            vista.mostrarError("No hay paciente asociado a la sesión.");
                            return;
                        }
                        controlador.consultarMisCitas(s, pacienteId);
                    }),
                    new Accion("Detalle",
                            (s, p) -> controlador.consultarDetalleCita(s, p.numero(0))),
                    new Accion("Confirmar",
                            (s, p) -> controlador.confirmarCita(s, p.numero(0))),
                    new Accion("Solicitar cambio",
                            (s, p) -> controlador.solicitarCambioCita(s, p.numero(0),
                                    p.fecha(1), p.hora(2), p.texto(3))),
                    new Accion("Cancelar",
                            (s, p) -> controlador.cancelarCita(s, p.numero(0))));
        }

        return crearPanel("Gestión de citas (CU-01/CU-13)",
                new String[] {"ID cita", "ID paciente", "Fecha (yyyy-MM-dd)", "Hora (HH:mm)"}, vista,
                new Accion("Mis citas",
                        (s, p) -> controlador.consultarMisCitas(s, p.numero(1))),
                new Accion("Detalle",
                        (s, p) -> controlador.consultarDetalleCita(s, p.numero(0))),
                new Accion("Asignar",
                        (s, p) -> controlador.asignarCita(s, p.numero(0), p.fecha(2), p.hora(3))),
                new Accion("Reprogramar",
                        (s, p) -> controlador.reprogramarCita(s, p.numero(0), p.fecha(2), p.hora(3))),
                new Accion("Aceptar cambio",
                        (s, p) -> controlador.aceptarCambioCita(s, p.numero(0))),
                new Accion("Rechazar cambio",
                        (s, p) -> controlador.rechazarCambioCita(s, p.numero(0))),
                new Accion("Cancelar",
                        (s, p) -> controlador.cancelarCita(s, p.numero(0))));
    }

    private JPanel crearPanelSeguimientos() {
        VistaTexto vista = new VistaTexto();
        SeguimientoController controlador = new SeguimientoControllerImpl(
                api.crear(SeguimientoApiClient.class, "seguimientos"), vista);

        return crearPanel("Pruebas de seguimiento (CU-07)",
                new String[] {"ID solicitud", "ID paciente", "ID seguimiento",
                        "Periodicidad", "Número de seguimientos", "Fecha (yyyy-MM-dd)"},
                vista,
                new Accion("Mis seguimientos",
                        (s, p) -> controlador.consultarMisSeguimientos(s, p.numero(1))),
                new Accion("Reglas aplicadas",
                        (s, p) -> controlador.consultarReglas(s, p.numero(1))),
                new Accion("Programar", (s, p) -> controlador.programar(s, p.numero(0),
                        PeriodicidadDTO.valueOf(p.texto(3).toUpperCase()),
                        p.numero(4).intValue(), p.fecha(5))),
                new Accion("Cancelar",
                        (s, p) -> controlador.cancelar(s, p.numero(2))),
                new Accion("Reprogramar",
                        (s, p) -> controlador.reprogramar(s, p.numero(2), p.fecha(5))));
    }

    private JPanel crearPanelInformacionSeguimiento() {
        VistaTexto vista = new VistaTexto();
        InformacionSeguimientoController controlador = new InformacionSeguimientoControllerImpl(
                api.crear(InformacionSeguimientoApiClient.class, "informacion-seguimiento"), vista);

        List<Accion> acciones = new ArrayList<>();
        acciones.add(new Accion("Mis seguimientos",
                (s, p) -> controlador.consultarMisSeguimientos(s)));
        acciones.add(new Accion("Revisiones programadas",
                (s, p) -> controlador.consultarRevisionesProgramadas(s)));
        acciones.add(new Accion("Detalle",
                (s, p) -> controlador.consultarDetalle(s, p.numero(0))));
        if (!esPaciente()) {
            acciones.add(new Accion("Listar por paciente",
                    (s, p) -> controlador.consultarPorPaciente(s, p.numero(1))));
        }
        return crearPanel("Información de seguimiento y revisiones (CU-05)",
                new String[] {"ID seguimiento", "ID paciente"}, vista, acciones);
    }

    private JPanel crearPanelEstadoSolicitudes() {
        VistaTexto vista = new VistaTexto();
        EstadoSolicitudesController controlador = new EstadoSolicitudesControllerImpl(
                api.crear(EstadoSolicitudesApiClient.class, "estado-solicitudes"), vista);

        List<Accion> acciones = new ArrayList<>();
        acciones.add(new Accion("Mis solicitudes",
                (s, p) -> controlador.consultarMisSolicitudes(s)));
        acciones.add(new Accion("Detalle",
                (s, p) -> controlador.consultarDetalle(s, p.numero(0))));
        acciones.add(new Accion("Disponibilidad",
                (s, p) -> controlador.consultarDisponibilidad(s, p.fecha(1), p.fecha(2))));
        if (esAdministrador()) {
            acciones.add(new Accion("Cambiar estado",
                    (s, p) -> controlador.actualizarEstado(s, p.numero(0),
                            EstadoSolicitud.valueOf(p.texto(3).toUpperCase()))));
        }
        return crearPanel("Estado de solicitudes y agendas (CU-08)",
                new String[] {"ID solicitud", "Desde (yyyy-MM-dd)", "Hasta (yyyy-MM-dd)",
                    "Nuevo estado"}, vista, acciones);
    }

    private JPanel crearPanelRealizacion() {
        VistaTexto vista = new VistaTexto();
        RegistroRealizacionController controlador = new RegistroRealizacionControllerImpl(
                api.crear(RegistroRealizacionApiClient.class, "realizaciones"), vista);

        return crearPanel("Registro de realización de pruebas (CU-10)",
                new String[] {"ID cita", "ID solicitud", "ID paciente",
                              "Descripción incidencia (opcional)"}, vista,
                new Accion("Registrar realización",
                        (s, p) -> controlador.registrar(s, realizacionEjemplo(p))),
                new Accion("Consultar por cita",
                        (s, p) -> controlador.consultarPorCita(s, p.numero(0))),
                new Accion("Incidencias por solicitud",
                        (s, p) -> controlador.consultarIncidenciasPorSolicitud(s, p.numero(1))),
                new Accion("Incidencias por paciente",
                        (s, p) -> controlador.consultarIncidenciasPorPaciente(s, p.numero(2))));
    }

    private JPanel crearPanelListasEspera() {
        VistaTexto vista = new VistaTexto();
        ListaEsperaController controlador = new ListaEsperaControllerImpl(
                api.crear(ListaEsperaApiClient.class, "listas-espera"), vista);

        return crearPanel("Listas de espera (CU-15)",
                new String[] {"ID entrada", "ID solicitud", "ID cita", "ID tipo de prueba",
                    "ID doctor", "Fecha (yyyy-MM-dd)", "Prioridad"}, vista,
                new Accion("Listar pendientes",
                        (s, p) -> controlador.listarPendientes(s, p.numeroOpcional(3))),
                new Accion("Añadir",
                        (s, p) -> controlador.agregar(s, p.numero(1), p.numero(2), p.prioridad(6))),
                new Accion("Reordenar",
                        (s, p) -> controlador.reordenar(s, p.numero(0), p.prioridad(6))),
                new Accion("Retirar", (s, p) -> controlador.retirar(s, p.numero(0))),
                new Accion("Buscar hueco",
                        (s, p) -> controlador.buscarHueco(s, p.numero(4), p.fecha(5))),
                new Accion("Asignar siguiente",
                        (s, p) -> controlador.asignarSiguiente(s, p.numero(3), p.numero(4),
                                p.fecha(5))));
    }

    private JPanel crearPanelSolicitudes() {
        VistaTexto vista = new VistaTexto();
        SolicitudPruebaController controlador = new SolicitudPruebaControllerImpl(
                api.crear(SolicitudPruebaApiClient.class, "solicitudes"), vista);

        return crearPanel("Prescripción de pruebas (CU-06)",
                new String[] {"ID paciente", "ID médico", "ID tipo de prueba"}, vista,
                new Accion("Cargar catálogo", (s, p) -> controlador.cargarTiposPrueba(s)),
                new Accion("Listar pendientes", (s, p) -> controlador.listarPendientes(s)),
                new Accion("Prescribir de ejemplo",
                        (s, p) -> controlador.prescribir(s, solicitudEjemplo(p, s))));
    }

    private JPanel crearPanelInformes() {
        VistaTexto vista = new VistaTexto();
        InformeClinicoController controlador = new InformeClinicoControllerImpl(
                api.crear(InformeClinicoApiClient.class, "informes"), vista);

        return crearPanel("Informes clínicos e imágenes (CU-09)",
                new String[] {"ID informe", "ID paciente", "ID solicitud", "ID médico"}, vista,
                new Accion("Listar por paciente",
                        (s, p) -> controlador.listarPorPaciente(s, p.numero(1))),
                new Accion("Consultar por ID",
                        (s, p) -> controlador.consultar(s, p.numero(0))),
                new Accion("Crear de ejemplo",
                        (s, p) -> controlador.crear(s, informeEjemplo(p))),
                new Accion("Firmar", (s, p) -> controlador.firmar(s, p.numero(0))),
                new Accion("Cargar imágenes",
                        (s, p) -> controlador.cargarImagenes(s, p.numero(2))));
    }

    private JPanel crearPanelInformesOperativos() {
        VistaTexto vista = new VistaTexto();
        InformeOperativoController controlador = new InformeOperativoControllerImpl(
                api.crear(InformeOperativoApiClient.class, "informes-operativos"), vista);

        return crearPanel("Informes operativos (CU-16)",
                new String[] {"Desde (yyyy-MM-dd)", "Hasta (yyyy-MM-dd)"}, vista,
                new Accion("Ocupación",
                        (s, p) -> controlador.generarOcupacion(s, p.fecha(0), p.fecha(1))),
                new Accion("Tiempos de espera",
                        (s, p) -> controlador.generarTiemposEspera(s, p.fecha(0), p.fecha(1))),
                new Accion("Cancelaciones",
                        (s, p) -> controlador.generarCancelaciones(s, p.fecha(0), p.fecha(1))));
    }

    private JPanel crearPanelEstadisticasMedico() {
        VistaTexto vista = new VistaTexto();
        EstadisticaMedicoController controlador = new EstadisticaMedicoControllerImpl(
                api.crear(EstadisticaMedicoApiClient.class, "estadisticas-medico"), vista);

        return crearPanel("Estadísticas del médico (CU-11)",
                new String[] {"Desde (yyyy-MM-dd)", "Hasta (yyyy-MM-dd)"}, vista,
                new Accion("Consultar mis estadísticas",
                        (s, p) -> controlador.consultarEstadisticas(s, p.fecha(0), p.fecha(1))));
    }

    private JPanel crearPanelEstadisticasGlobales() {
        VistaTexto vista = new VistaTexto();
        EstadisticaGlobalController controlador = new EstadisticaGlobalControllerImpl(
                api.crear(EstadisticaGlobalApiClient.class, "estadisticas-globales"), vista);

        return crearPanel("Estadísticas globales (CU-21)",
                new String[] {"Desde (yyyy-MM-dd)", "Hasta (yyyy-MM-dd)", "Módulo", "Rol",
                    "ID tipo prueba"}, vista,
                new Accion("Consultar", (s, p) -> {
                    String modulo = p.texto(2);
                    String rol = p.texto(3);
                    String tipo = p.texto(4);
                    controlador.consultarEstadisticas(s, p.fecha(0), p.fecha(1),
                            modulo == null || modulo.isBlank() ? null : modulo,
                            rol == null || rol.isBlank() ? null
                                    : RolEstadistica.valueOf(rol.trim().toUpperCase()),
                            tipo == null || tipo.isBlank() ? null
                                    : Long.valueOf(tipo.trim()));
                }));
    }

    private JPanel crearPanelNotificaciones() {
        VistaTexto vista = new VistaTexto();
        NotificacionController controlador = new NotificacionControllerImpl(
                api.crear(NotificacionApiClient.class, "notificaciones"), vista);

        if (esPaciente()) {
            Long pacienteId = sesion.pacienteId();
            return crearPanel("Mis notificaciones (CU-02)", new String[] {}, vista,
                    new Accion("Listar histórico", (s, p) -> {
                        if (pacienteId == null) {
                            vista.mostrarError("No hay paciente asociado a la sesión.");
                            return;
                        }
                        controlador.listarPorPaciente(s, pacienteId);
                    }));
        }

        List<Accion> acciones = new ArrayList<>();
        if (esAdministrador()) {
            acciones.add(new Accion("Procesar recordatorios",
                    (s, p) -> controlador.procesarRecordatorios(s, p.fecha(3))));
            acciones.add(new Accion("Enviar preparación",
                    (s, p) -> controlador.enviarPreparacion(s, p.numero(1))));
        }
        acciones.add(new Accion("Notificar informe",
                (s, p) -> controlador.notificarInforme(s, p.numero(2))));
        acciones.add(new Accion("Listar histórico",
                (s, p) -> controlador.listarPorPaciente(s, p.numero(0))));
        if (esAdministrador()) {
            acciones.add(new Accion("Reintentar",
                    (s, p) -> controlador.reintentar(s, p.numero(4))));
            acciones.add(new Accion("Reintentar pendientes",
                    (s, p) -> controlador.reintentarPendientes(s)));
        }
        return crearPanel("Notificaciones y recordatorios (CU-02)",
                new String[] {"ID paciente", "ID solicitud", "ID informe",
                    "Fecha (yyyy-MM-dd)", "ID notificación"}, vista, acciones);
    }

    private JPanel crearPanelParametros() {
        VistaTexto vista = new VistaTexto();
        ParametrosMaestrosController controlador = new ParametrosMaestrosControllerImpl(
                api.crear(ParametrosMaestrosApiClient.class, "parametros"), vista);

        return crearPanel("Parámetros maestros (CU-17)",
                new String[] {"ID tipo de prueba", "ID protocolo", "ID horario", "ID política"}, vista,
                new Accion("Listar tipos de prueba", (s, p) -> controlador.listarTiposPrueba(s)),
                new Accion("Listar protocolos", (s, p) -> controlador.listarProtocolos(s)),
                new Accion("Listar horarios", (s, p) -> controlador.listarHorarios(s)),
                new Accion("Listar políticas", (s, p) -> controlador.listarPoliticas(s)),
                new Accion("Listar prioridades",
                        (s, p) -> controlador.listarParametrosPrioridad(s)),
                new Accion("Niveles de prioridad", (s, p) -> controlador.listarNivelesPrioridad(s)));
    }

    private JPanel crearPanel(String descripcion, String[] etiquetas, VistaTexto vista,
                              Accion... acciones) {
        return new PanelFuncionalidad(descripcion, etiquetas, vista, solicitanteActual(),
                Arrays.asList(acciones));
    }

    private JPanel crearPanel(String descripcion, String[] etiquetas, VistaTexto vista,
                              java.util.List<Accion> acciones) {
        return crearPanel(descripcion, etiquetas, vista, acciones.toArray(new Accion[0]));
    }

    private boolean esAdministrador() {
        return sesion.rol() == RolSolicitante.ADMINISTRADOR;
    }

    private boolean esMedico() {
        return sesion.rol() == RolSolicitante.DOCTOR;
    }

    private boolean esPaciente() {
        return sesion.rol() == RolSolicitante.PACIENTE;
    }

    private JPanel crearPanelAgendas() {
        VistaTexto vista = new VistaTexto();
        AgendaMedicaController controlador = new AgendaMedicaControllerImpl(
                api.crear(AgendaMedicaApiClient.class, "agendas"), vista);

        return crearPanel("Configuración de agendas médicas (CU-14)",
                new String[] {"ID médico", "Fecha (ISO)", "Hora inicio", "Hora fin",
                        "Capacidad", "ID agenda/excepción", "Motivo"}, vista,
                new Accion("Listar agendas",
                        (s, p) -> controlador.listarAgendas(s, p.numeroOpcional(0))),
                new Accion("Crear agenda", (s, p) -> controlador.crearAgenda(s,
                        new AgendaMedicaDTO(null, p.numero(0), p.fecha(1), p.hora(2), p.hora(3),
                                p.numero(4).intValue(), Boolean.TRUE))),
                new Accion("Listar excepciones",
                        (s, p) -> controlador.listarExcepciones(s, p.numeroOpcional(0))),
                new Accion("Bloquear vacaciones/ausencia", (s, p) -> controlador.bloquearExcepcion(
                        s, new ExcepcionAgendaDTO(null, p.numero(0), p.fecha(1), p.fecha(1),
                                p.texto(6)))),
                new Accion("Consultar disponibilidad",
                        (s, p) -> controlador.consultarDisponibilidad(s, p.numero(0),
                                p.fecha(1), p.fecha(1))));
    }

    private JPanel crearPanelAuditoria() {
        VistaTexto vista = new VistaTexto();
        AuditoriaController controlador = new AuditoriaControllerImpl(
                api.crear(AuditoriaApiClient.class, "auditoria"), vista);

        return crearPanel("Auditoría de actividades y accesos (CU-19)",
                new String[] {"Usuario", "Recurso", "Acción", "Desde (ISO)", "Hasta (ISO)"}, vista,
                new Accion("Consultar pistas",
                        (s, p) -> controlador.consultarPistas(s, new FiltroAuditoriaDTO(
                                p.texto(0), p.texto(1), p.texto(2),
                                p.instantOpcional(3), p.instantOpcional(4)))),
                new Accion("Ver todas",
                        (s, p) -> controlador.consultarPistas(s, FiltroAuditoriaDTO.todo())));
    }

    private JPanel crearPanelUsuarios() {
        VistaTexto vista = new VistaTexto();
        UsuarioController controlador = new UsuarioControllerImpl(
                api.crear(UsuarioApiClient.class, "usuarios"), vista);

        return crearPanel("Usuarios, roles y permisos (CU-18)",
                new String[] {"ID usuario", "Nombre de usuario", "Nombre completo",
                    "Roles/permisos (coma)", "Rol"}, vista,
                new Accion("Listar", (s, p) -> controlador.listar(s)),
                new Accion("Consultar", (s, p) -> controlador.consultar(s, p.texto(0))),
                new Accion("Crear", (s, p) -> controlador.crear(s, p.texto(0), p.texto(1),
                        p.texto(2), roles(p.texto(3)))),
                new Accion("Asignar roles", (s, p) -> controlador.asignarRoles(s, p.texto(0),
                        roles(p.texto(3)))),
                new Accion("Desactivar", (s, p) -> controlador.desactivar(s, p.texto(0))),
                new Accion("Consultar permisos", (s, p) -> controlador.consultarPermisos(s,
                        p.texto(4).toUpperCase())),
                new Accion("Definir permisos", (s, p) -> controlador.definirPermisos(s,
                        p.texto(4).toUpperCase(), permisos(p.texto(3)))));
    }

    private static List<String> roles(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of("MEDICO");
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(valor -> !valor.isEmpty())
                .map(valor -> valor.toUpperCase())
                .toList();
    }

    private static List<String> permisos(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(valor -> !valor.isEmpty())
                .map(valor -> valor.toUpperCase())
                .toList();
    }

    private JPanel crearPanelIntegracionHospitalaria() {
        VistaTexto vista = new VistaTexto();
        IntegracionHospitalariaController controlador;
        controlador = new IntegracionHospitalariaControllerImpl(
                api.crear(IntegracionHospitalariaApiClient.class, "integracion"), vista);

        List<Accion> acciones = new ArrayList<>();
        acciones.add(new Accion("Antecedentes HCE",
                (s, p) -> controlador.obtenerAntecedentes(s, p.numero(0))));
        acciones.add(new Accion("Imágenes RIS/PACS",
                (s, p) -> controlador.listarImagenes(s, mensajeDicomEjemplo(p.texto(6)))));
        acciones.add(new Accion("Enviar solicitud HL7",
                (s, p) -> controlador.enviarSolicitud(s, solicitudIntegracionEjemplo(p, s))));
        acciones.add(new Accion("Enviar informe FHIR",
                (s, p) -> controlador.enviarInforme(s, informeIntegracionEjemplo(p))));
        if (esAdministrador()) {
            acciones.add(new Accion("Alta en Admisión",
                    (s, p) -> controlador.sincronizarPaciente(s,
                            pacienteIntegracionEjemplo(p), OperacionAdmision.ALTA)));
            acciones.add(new Accion("Modificar en Admisión",
                    (s, p) -> controlador.sincronizarPaciente(s,
                            pacienteIntegracionEjemplo(p), OperacionAdmision.MODIFICACION)));
            acciones.add(new Accion("Baja en Admisión",
                    (s, p) -> controlador.sincronizarPaciente(s,
                            pacienteIntegracionEjemplo(p), OperacionAdmision.BAJA)));
            acciones.add(new Accion("Consultar fallos",
                    (s, p) -> controlador.consultarFallos(s)));
            acciones.add(new Accion("Reintentar fallo",
                    (s, p) -> controlador.reintentar(s, p.numero(5))));
            acciones.add(new Accion("Reintentar pendientes",
                    (s, p) -> controlador.reintentarPendientes(s)));
        }
        return crearPanel("Integración con sistemas hospitalarios (CU-20)",
                new String[] {"ID paciente", "ID médico", "ID solicitud",
                    "ID tipo de prueba", "ID informe", "ID fallo", "ID estudio DICOM"}, vista,
                acciones);
    }

    private static MensajeIntegracionDTO mensajeDicomEjemplo(String estudio) {
        String contenido = estudio == null || estudio.isBlank()
                ? "1.2.840.113619.2.55.3.604688.1"
                : estudio;
        return new MensajeIntegracionDTO(TipoMensajeIntegracion.DICOM, "DICOM PS3.3", contenido);
    }

    private static SolicitudPruebaDTO solicitudIntegracionEjemplo(PanelFuncionalidad panel,
                                                                  Solicitante solicitante) {
        TipoPruebaDTO tipo = new TipoPruebaDTO();
        Long tipoId = panel.numeroOpcional(3);
        tipo.setId(tipoId == null ? 1L : tipoId);

        SolicitudPruebaDTO solicitud = new SolicitudPruebaDTO();
        solicitud.setPacienteId(panel.numero(0));
        solicitud.setDoctorId(panel.numeroOpcional(1));
        solicitud.setTipoPrueba(tipo);
        solicitud.setPrioridad(PrioridadSolicitud.ORDINARIA);
        solicitud.setIndicacionClinica("Control de demostración");
        solicitud.setJustificacion("Datos ficticios de demostración");
        solicitud.setConsentimientoInformadoAceptado(false);
        solicitud.setUsuarioValidador(solicitante.getDni());
        return solicitud;
    }

    private static InformeClinicoDTO informeIntegracionEjemplo(PanelFuncionalidad panel) {
        InformeClinicoDTO informe = new InformeClinicoDTO();
        informe.setId(panel.numeroOpcional(4));
        informe.setSolicitudId(panel.numero(2));
        informe.setPacienteId(panel.numero(0));
        informe.setDoctorId(panel.numeroOpcional(1));
        informe.setContenido("Exploración ficticia de demostración");
        informe.setConclusion("Sin hallazgos ficticios");
        return informe;
    }

    private static PacienteDTO pacienteIntegracionEjemplo(PanelFuncionalidad panel) {
        PacienteDTO paciente = pacienteEjemplo();
        paciente.setId(panel.numero(0));
        return paciente;
    }

    private static PacienteDTO pacienteEjemplo() {
        PacienteDTO paciente = new PacienteDTO();
        paciente.setNombre("Paciente");
        paciente.setApellidos("Anonimo Demo");
        paciente.setDni("00000001A");
        paciente.setFechaNacimiento(LocalDate.of(1980, 1, 15));
        paciente.setTelefono("600000001");
        paciente.setEmail("paciente.demo@example.invalid");
        paciente.setDireccion("Calle Ficticia, 1");
        paciente.setNumeroHistoriaClinica("HC-DEMO-0001");
        return paciente;
    }

    private static RegistroRealizacionDTO realizacionEjemplo(PanelFuncionalidad panel) {
        RegistroRealizacionDTO realizacion = new RegistroRealizacionDTO();
        realizacion.setCitaId(panel.numero(0));
        realizacion.setSolicitudId(panel.numero(1));
        String descripcion = panel.texto(3);
        if (!descripcion.isEmpty()) {
            IncidenciaDTO incidencia = new IncidenciaDTO();
            incidencia.setDescripcion(descripcion);
            realizacion.getIncidencias().add(incidencia);
        }
        return realizacion;
    }

    private static SolicitudPruebaDTO solicitudEjemplo(PanelFuncionalidad panel,
                                                       Solicitante solicitante) {
        TipoPruebaDTO tipo = new TipoPruebaDTO();
        tipo.setId(panel.numero(2));

        SolicitudPruebaDTO solicitud = new SolicitudPruebaDTO();
        solicitud.setPacienteId(panel.numero(0));
        solicitud.setDoctorId(panel.numero(1));
        solicitud.setTipoPrueba(tipo);
        solicitud.setPrioridad(PrioridadSolicitud.ORDINARIA);
        solicitud.setIndicacionClinica("Control de demostración");
        solicitud.setJustificacion("Datos ficticios de demostración");
        solicitud.setConsentimientoInformadoAceptado(false);
        solicitud.setUsuarioValidador(solicitante.getDni());
        return solicitud;
    }

    private static IncidenciaPacienteDTO incidenciaEjemplo(PanelFuncionalidad panel) {
        IncidenciaPacienteDTO incidencia = new IncidenciaPacienteDTO();
        Long solicitudId = panel.numeroOpcional(1);
        incidencia.setSolicitudId(solicitudId);
        incidencia.setCategoria(panel.texto(2));
        incidencia.setDescripcion(panel.texto(3));
        return incidencia;
    }

    private static EncuestaSatisfaccionDTO encuestaEjemplo(PanelFuncionalidad panel) {
        EncuestaSatisfaccionDTO encuesta = new EncuestaSatisfaccionDTO();
        encuesta.setSolicitudId(panel.numero(1));
        encuesta.setPuntuacion(Integer.parseInt(panel.texto(5)));
        encuesta.setComentario(panel.texto(6));
        return encuesta;
    }

    private static InformeClinicoDTO informeEjemplo(PanelFuncionalidad panel) {
        InformeClinicoDTO informe = new InformeClinicoDTO();
        informe.setSolicitudId(panel.numero(2));
        informe.setPacienteId(panel.numero(1));
        informe.setDoctorId(panel.numero(3));
        informe.setContenido("Exploración ficticia de demostración");
        informe.setConclusion("Sin hallazgos ficticios");
        return informe;
    }

    /**
     * Acción disponible en una pestaña del menú principal.
     */
}

