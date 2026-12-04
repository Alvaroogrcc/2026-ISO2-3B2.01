package es.sescam.cliente;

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
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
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
import javax.swing.JTextField;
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
import es.sescam.cliente.service.AuditoriaApiClientRest;
import es.sescam.cliente.service.AgendaMedicaApiClientRest;
import es.sescam.cliente.service.CitaApiClientRest;
import es.sescam.cliente.service.DoctorApiClientRest;
import es.sescam.cliente.service.EstadisticaGlobalApiClientRest;
import es.sescam.cliente.service.EstadisticaMedicoApiClientRest;
import es.sescam.cliente.service.EstadoSolicitudesApiClientRest;
import es.sescam.cliente.service.HistorialPruebasApiClientRest;
import es.sescam.cliente.service.IncidenciaEncuestaApiClientRest;
import es.sescam.cliente.service.InformeClinicoApiClientRest;
import es.sescam.cliente.service.InformeOperativoApiClientRest;
import es.sescam.cliente.service.InformacionSeguimientoApiClientRest;
import es.sescam.cliente.service.IntegracionHospitalariaApiClientRest;
import es.sescam.cliente.service.ListaEsperaApiClientRest;
import es.sescam.cliente.service.NotificacionApiClientRest;
import es.sescam.cliente.service.PacienteApiClientRest;
import es.sescam.cliente.service.ParametrosMaestrosApiClientRest;
import es.sescam.cliente.service.RegistroRealizacionApiClientRest;
import es.sescam.cliente.service.SeguimientoApiClientRest;
import es.sescam.cliente.service.SolicitudPruebaApiClientRest;
import es.sescam.cliente.service.auth.RolSolicitante;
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
 * sitio, un {@code *ApiClientRest}, una vista de texto y su controlador de
 * presentación. La vista solo muestra resultados; las reglas de negocio siguen
 * residiendo en el servidor y la validación de las peticiones en los contratos
 * de la API.
 * </p>
 * <p>
 * Los clientes REST de esta iteración son simulados (no realizan llamadas de
 * red), por lo que la aplicación puede ejecutarse sin un servidor HTTP.
 * </p>
 */
public final class ClienteMain {

    private static final String DNI_DEMO = "00000000T";

    private final String baseUrl;
    private final JTextField campoDni = new JTextField(DNI_DEMO, 12);
    private final JComboBox<RolSolicitante> comboRol =
            new JComboBox<>(RolSolicitante.values());
    private final JTabbedPane pestañas = new JTabbedPane();

    /**
     * Abre la aplicación de escritorio.
     *
     * @param args si se indica, el primer argumento es la URL base de la API
     */
    public static void main(String[] args) {
        String url = args.length > 0 ? args[0] : "http://localhost:8080";
        SwingUtilities.invokeLater(() -> new ClienteMain(url).mostrar());
    }

    private ClienteMain(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
    }

    private void mostrar() {
        JFrame ventana = new JFrame("SESCAM - Gestión de radiodiagnóstico");
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        crearPestañas();
        ventana.setJMenuBar(crearMenu(ventana));
        ventana.add(crearPanelIdentidad(), BorderLayout.NORTH);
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
                        + "Los clientes REST son simulados en esta iteración.",
                "Acerca de", JOptionPane.INFORMATION_MESSAGE));
        menuAyuda.add(acercaDe);
        barra.add(menuAyuda);
        return barra;
    }

    private JPanel crearPanelIdentidad() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Solicitante"));
        panel.add(new JLabel("DNI:"));
        panel.add(campoDni);
        panel.add(new JLabel("Rol:"));
        panel.add(comboRol);
        return panel;
    }

    private Supplier<Solicitante> solicitanteActual() {
        return () -> new Solicitante(campoDni.getText().trim(),
                (RolSolicitante) comboRol.getSelectedItem());
    }

    private void crearPestañas() {
        pestañas.addTab("Pacientes", crearPanelPacientes());
        pestañas.addTab("Historial de pruebas", crearPanelHistorialPruebas());
        pestañas.addTab("Médicos", crearPanelDoctores());
        pestañas.addTab("Citas", crearPanelCitas());
        pestañas.addTab("Estado de solicitudes", crearPanelEstadoSolicitudes());
        pestañas.addTab("Realización de pruebas", crearPanelRealizacion());
        pestañas.addTab("Seguimientos", crearPanelSeguimientos());
        pestañas.addTab("Mi seguimiento", crearPanelInformacionSeguimiento());
        pestañas.addTab("Listas de espera", crearPanelListasEspera());
        pestañas.addTab("Solicitudes de prueba", crearPanelSolicitudes());
        pestañas.addTab("Informes clínicos", crearPanelInformes());
        pestañas.addTab("Informes operativos", crearPanelInformesOperativos());
        pestañas.addTab("Estadísticas globales", crearPanelEstadisticasGlobales());
        pestañas.addTab("Estadísticas médico", crearPanelEstadisticasMedico());
        pestañas.addTab("Notificaciones", crearPanelNotificaciones());
        pestañas.addTab("Parámetros maestros", crearPanelParametros());
        pestañas.addTab("Agendas médicas", crearPanelAgendas());
        pestañas.addTab("Auditoría", crearPanelAuditoria());
        pestañas.addTab("Integración hospitalaria", crearPanelIntegracionHospitalaria());
    }

    private JPanel crearPanelPacientes() {
        VistaTexto vista = new VistaTexto();
        PacienteController controlador = new PacienteControllerImpl(
                new PacienteApiClientRest(baseUrl), vista);

        return crearPanel("Gestión de pacientes (CU-12)",
                new String[] {"ID paciente", "DNI"}, vista,
                new Accion("Listar", (s, p) -> controlador.listarPacientes(s)),
                new Accion("Consultar por ID",
                        (s, p) -> controlador.consultarPaciente(s, p.numero(0))),
                new Accion("Buscar por DNI",
                        (s, p) -> controlador.buscarPorDni(s, p.texto(1))),
                new Accion("Alta de ejemplo",
                        (s, p) -> controlador.crearPaciente(s, pacienteEjemplo())),
                new Accion("Dar de baja",
                        (s, p) -> controlador.darDeBajaPaciente(s, p.numero(0))));
    }

    private JPanel crearPanelHistorialPruebas() {
        VistaTexto vista = new VistaTexto();
        HistorialPruebasController controlador = new HistorialPruebasControllerImpl(
                new HistorialPruebasApiClientRest(baseUrl), vista);

        return crearPanel("Historial de pruebas (CU-03)",
                new String[] {"ID solicitud"}, vista,
                new Accion("Mis pruebas", (s, p) -> controlador.consultarMisPruebas(s)),
                new Accion("Detalle",
                        (s, p) -> controlador.consultarDetalle(s, p.numero(0))));
    }

    private JPanel crearPanelIncidenciasEncuestas() {
        VistaTexto vista = new VistaTexto();
        IncidenciaEncuestaController controlador = new IncidenciaEncuestaControllerImpl(
                new IncidenciaEncuestaApiClientRest(baseUrl), vista);

        return crearPanel("Incidencias y encuestas (CU-04)",
                new String[] {"ID incidencia", "ID solicitud/prueba", "Categor?a", "Descripci?n",
                        "Nuevo estado", "Puntuaci?n (1-5)", "Comentario"}, vista,
                new Accion("Registrar incidencia", (s, p) -> controlador.registrarIncidencia(s,
                        incidenciaEjemplo(p))),
                new Accion("Consultar incidencia",
                        (s, p) -> controlador.consultarIncidencia(s, p.numero(0))),
                new Accion("Listar incidencias",
                        (s, p) -> controlador.listarIncidencias(s)),
                new Accion("Cambiar estado",
                        (s, p) -> controlador.cambiarEstadoIncidencia(s, p.numero(0), p.texto(4))),
                new Accion("Responder encuesta",
                        (s, p) -> controlador.responderEncuesta(s, encuestaEjemplo(p))));
    }

    private JPanel crearPanelDoctores() {
        VistaTexto vista = new VistaTexto();
        DoctorController controlador = new DoctorControllerImpl(
                new DoctorApiClientRest(baseUrl), vista);

        return crearPanel("Consulta de médicos (CU-01)",
                new String[] {"ID médico"}, vista,
                new Accion("Listar", (s, p) -> controlador.listarDoctores(s)),
                new Accion("Consultar por ID",
                        (s, p) -> controlador.consultarDoctor(s, p.numero(0))));
    }

    private JPanel crearPanelCitas() {
        VistaTexto vista = new VistaTexto();
        CitaController controlador = new CitaControllerImpl(
                new CitaApiClientRest(baseUrl), vista);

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
                new Accion("Cancelar",
                        (s, p) -> controlador.cancelarCita(s, p.numero(0))));
    }

    private JPanel crearPanelSeguimientos() {
        VistaTexto vista = new VistaTexto();
        SeguimientoController controlador = new SeguimientoControllerImpl(
                new SeguimientoApiClientRest(baseUrl), vista);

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
                new InformacionSeguimientoApiClientRest(baseUrl), vista);

        return crearPanel("Información de seguimiento y revisiones (CU-05)",
                new String[] {"ID seguimiento", "ID paciente"}, vista,
                new Accion("Mis seguimientos",
                        (s, p) -> controlador.consultarMisSeguimientos(s)),
                new Accion("Revisiones programadas",
                        (s, p) -> controlador.consultarRevisionesProgramadas(s)),
                new Accion("Detalle",
                        (s, p) -> controlador.consultarDetalle(s, p.numero(0))),
                new Accion("Listar por paciente",
                        (s, p) -> controlador.consultarPorPaciente(s, p.numero(1))));
    }

    private JPanel crearPanelEstadoSolicitudes() {
        VistaTexto vista = new VistaTexto();
        EstadoSolicitudesController controlador = new EstadoSolicitudesControllerImpl(
                new EstadoSolicitudesApiClientRest(baseUrl), vista);

        return crearPanel("Estado de solicitudes y agendas (CU-08)",
                new String[] {"ID solicitud", "Desde (yyyy-MM-dd)", "Hasta (yyyy-MM-dd)",
                    "Nuevo estado"}, vista,
                new Accion("Mis solicitudes", (s, p) -> controlador.consultarMisSolicitudes(s)),
                new Accion("Detalle",
                        (s, p) -> controlador.consultarDetalle(s, p.numero(0))),
                new Accion("Disponibilidad",
                        (s, p) -> controlador.consultarDisponibilidad(s, p.fecha(1), p.fecha(2))),
                new Accion("Cambiar estado",
                        (s, p) -> controlador.actualizarEstado(s, p.numero(0),
                                EstadoSolicitud.valueOf(p.texto(3).toUpperCase()))));
    }

    private JPanel crearPanelRealizacion() {
        VistaTexto vista = new VistaTexto();
        RegistroRealizacionController controlador = new RegistroRealizacionControllerImpl(
                new RegistroRealizacionApiClientRest(baseUrl), vista);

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
                new ListaEsperaApiClientRest(baseUrl), vista);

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
                new SolicitudPruebaApiClientRest(baseUrl), vista);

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
                new InformeClinicoApiClientRest(baseUrl), vista);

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
                new InformeOperativoApiClientRest(baseUrl), vista);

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
                new EstadisticaMedicoApiClientRest(baseUrl), vista);

        return crearPanel("Estadísticas del médico (CU-11)",
                new String[] {"Desde (yyyy-MM-dd)", "Hasta (yyyy-MM-dd)"}, vista,
                new Accion("Consultar mis estadísticas",
                        (s, p) -> controlador.consultarEstadisticas(s, p.fecha(0), p.fecha(1))));
    }

    private JPanel crearPanelEstadisticasGlobales() {
        VistaTexto vista = new VistaTexto();
        EstadisticaGlobalController controlador = new EstadisticaGlobalControllerImpl(
                new EstadisticaGlobalApiClientRest(baseUrl), vista);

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
                new NotificacionApiClientRest(baseUrl), vista);

        return crearPanel("Notificaciones y recordatorios (CU-02)",
                new String[] {"ID paciente", "ID solicitud", "ID informe",
                    "Fecha (yyyy-MM-dd)", "ID notificación"}, vista,
                new Accion("Procesar recordatorios",
                        (s, p) -> controlador.procesarRecordatorios(s, p.fecha(3))),
                new Accion("Enviar preparación",
                        (s, p) -> controlador.enviarPreparacion(s, p.numero(1))),
                new Accion("Notificar informe",
                        (s, p) -> controlador.notificarInforme(s, p.numero(2))),
                new Accion("Listar histórico",
                        (s, p) -> controlador.listarPorPaciente(s, p.numero(0))),
                new Accion("Reintentar",
                        (s, p) -> controlador.reintentar(s, p.numero(4))),
                new Accion("Reintentar pendientes",
                        (s, p) -> controlador.reintentarPendientes(s)));
    }

    private JPanel crearPanelParametros() {
        VistaTexto vista = new VistaTexto();
        ParametrosMaestrosController controlador = new ParametrosMaestrosControllerImpl(
                new ParametrosMaestrosApiClientRest(baseUrl), vista);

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

    private JPanel crearPanelAgendas() {
        VistaTexto vista = new VistaTexto();
        AgendaMedicaController controlador = new AgendaMedicaControllerImpl(
                new AgendaMedicaApiClientRest(baseUrl), vista);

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
                new AuditoriaApiClientRest(baseUrl), vista);

        return crearPanel("Auditoría de actividades y accesos (CU-19)",
                new String[] {"Usuario", "Recurso", "Acción", "Desde (ISO)", "Hasta (ISO)"}, vista,
                new Accion("Consultar pistas",
                        (s, p) -> controlador.consultarPistas(s, new FiltroAuditoriaDTO(
                                p.texto(0), p.texto(1), p.texto(2),
                                p.instantOpcional(3), p.instantOpcional(4)))),
                new Accion("Ver todas",
                        (s, p) -> controlador.consultarPistas(s, FiltroAuditoriaDTO.todo())));
    }

    private JPanel crearPanelIntegracionHospitalaria() {
        VistaTexto vista = new VistaTexto();
        IntegracionHospitalariaController controlador;
        controlador = new IntegracionHospitalariaControllerImpl(
                new IntegracionHospitalariaApiClientRest(baseUrl), vista);

        return crearPanel("Integración con sistemas hospitalarios (CU-20)",
                new String[] {"ID paciente", "ID médico", "ID solicitud",
                    "ID tipo de prueba", "ID informe", "ID fallo", "ID estudio DICOM"}, vista,
                new Accion("Antecedentes HCE",
                        (s, p) -> controlador.obtenerAntecedentes(s, p.numero(0))),
                new Accion("Imágenes RIS/PACS",
                        (s, p) -> controlador.listarImagenes(s,
                                mensajeDicomEjemplo(p.texto(6)))),
                new Accion("Enviar solicitud HL7",
                        (s, p) -> controlador.enviarSolicitud(s,
                                solicitudIntegracionEjemplo(p, s))),
                new Accion("Enviar informe FHIR",
                        (s, p) -> controlador.enviarInforme(s,
                                informeIntegracionEjemplo(p))),
                new Accion("Alta en Admisión",
                        (s, p) -> controlador.sincronizarPaciente(s,
                                pacienteIntegracionEjemplo(p), OperacionAdmision.ALTA)),
                new Accion("Modificar en Admisión",
                        (s, p) -> controlador.sincronizarPaciente(s,
                                pacienteIntegracionEjemplo(p), OperacionAdmision.MODIFICACION)),
                new Accion("Baja en Admisión",
                        (s, p) -> controlador.sincronizarPaciente(s,
                                pacienteIntegracionEjemplo(p), OperacionAdmision.BAJA)),
                new Accion("Consultar fallos",
                        (s, p) -> controlador.consultarFallos(s)),
                new Accion("Reintentar fallo",
                        (s, p) -> controlador.reintentar(s, p.numero(5))),
                new Accion("Reintentar pendientes",
                        (s, p) -> controlador.reintentarPendientes(s)));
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
    private record Accion(String etiqueta,
                          Operacion operacion) {
    }

    /**
     * Operación que recibe el solicitante activo y el panel que la ejecuta.
     */
    @FunctionalInterface
    private interface Operacion {
        void ejecutar(Solicitante solicitante, PanelFuncionalidad panel);
    }

    /**
     * Panel genérico con campos de entrada, botones de operación y área de
     * resultados. No contiene reglas de negocio: solo recoge entradas y delega.
     */
    private static final class PanelFuncionalidad extends JPanel {

        private static final long serialVersionUID = 1L;

        private final List<JTextField> campos = new ArrayList<>();
        private final JTextArea area = new JTextArea(12, 56);
        private final Supplier<Solicitante> solicitante;
        private final List<Accion> acciones;

        private PanelFuncionalidad(String descripcion, String[] etiquetas, VistaTexto vista,
                                   Supplier<Solicitante> solicitante, List<Accion> acciones) {
            Objects.requireNonNull(vista, "vista").establecerArea(area);
            this.solicitante = Objects.requireNonNull(solicitante, "solicitante");
            this.acciones = List.copyOf(acciones);

            setLayout(new BorderLayout(8, 8));
            add(crearPanelEntrada(descripcion, etiquetas), BorderLayout.NORTH);

            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            JScrollPane desplazamiento = new JScrollPane(area);
            desplazamiento.setBorder(BorderFactory.createTitledBorder("Resultados"));
            add(desplazamiento, BorderLayout.CENTER);
            add(crearPanelBotones(), BorderLayout.SOUTH);
        }

        private JPanel crearPanelEntrada(String descripcion, String[] etiquetas) {
            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(BorderFactory.createTitledBorder(descripcion));
            GridBagConstraints restricciones = new GridBagConstraints();
            restricciones.gridx = 0;
            restricciones.gridy = 0;
            restricciones.gridwidth = 2;
            restricciones.anchor = GridBagConstraints.LINE_START;
            restricciones.insets = new Insets(4, 4, 8, 4);
            panel.add(new JLabel("Introduzca los identificadores y pulse una operación:"),
                    restricciones);

            int fila = 1;
            for (String etiqueta : etiquetas) {
                JTextField campo = new JTextField(12);
                campos.add(campo);
                panel.add(new JLabel(etiqueta + ":"), restricciones(fila, 0, GridBagConstraints.LINE_END));
                panel.add(campo, restricciones(fila, 1, GridBagConstraints.LINE_START));
                fila++;
            }
            return panel;
        }

        private GridBagConstraints restricciones(int fila, int columna, int anclaje) {
            GridBagConstraints restricciones = new GridBagConstraints();
            restricciones.gridx = columna;
            restricciones.gridy = fila;
            restricciones.anchor = anclaje;
            restricciones.insets = new Insets(2, 4, 2, 4);
            return restricciones;
        }

        private JPanel crearPanelBotones() {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
            for (Accion accion : acciones) {
                JButton boton = new JButton(accion.etiqueta());
                boton.addActionListener(evento -> ejecutar(accion));
                panel.add(boton);
            }
            return panel;
        }

        private void ejecutar(Accion accion) {
            try {
                accion.operacion().ejecutar(solicitante.get(), this);
            } catch (RuntimeException excepcion) {
                area.append("Error: " + excepcion.getMessage() + "\n");
            }
        }

        private String texto(int indice) {
            return campos.get(indice).getText().trim();
        }

        private Long numero(int indice) {
            String valor = texto(indice);
            if (valor.isEmpty()) {
                throw new IllegalArgumentException("Introduzca un valor en el campo " + (indice + 1));
            }
            try {
                return Long.valueOf(valor);
            } catch (NumberFormatException excepcion) {
                throw new IllegalArgumentException(
                        "El campo " + (indice + 1) + " debe ser un número entero");
            }
        }

        private Long numeroOpcional(int indice) {
            return texto(indice).isEmpty() ? null : numero(indice);
        }

        private Instant instantOpcional(int indice) {
            if (texto(indice).isEmpty()) {
                return null;
            }
            try {
                return Instant.parse(texto(indice));
            } catch (DateTimeParseException excepcion) {
                throw new IllegalArgumentException(
                        "La fecha debe tener formato ISO, por ejemplo 2026-11-20T08:00:00Z");
            }
        }

        private PrioridadSolicitud prioridad(int indice) {
            String valor = texto(indice);
            if (valor.isEmpty()) {
                throw new IllegalArgumentException("Introduzca una prioridad en el campo "
                        + (indice + 1));
            }
            try {
                return PrioridadSolicitud.valueOf(valor.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException excepcion) {
                throw new IllegalArgumentException(
                        "La prioridad debe ser URGENTE, PREFERENTE u ORDINARIA");
            }
        }

        private LocalDate fecha(int indice) {
            try {
                return LocalDate.parse(texto(indice));
            } catch (DateTimeParseException excepcion) {
                throw new IllegalArgumentException("La fecha debe tener formato yyyy-MM-dd");
            }
        }

        private LocalTime hora(int indice) {
            try {
                return LocalTime.parse(texto(indice));
            } catch (DateTimeParseException excepcion) {
                throw new IllegalArgumentException("La hora debe tener formato HH:mm");
            }
        }
    }

    /**
     * Vista de texto compartida por los controladores de una pestaña.
     * <p>
     * Implementa todos los contratos de vista del cliente para poder mostrar
     * cualquier resultado sin añadir nuevas vistas ni lógica de presentación al
     * resto del código.
     * </p>
     */
    private static final class VistaTexto implements PacienteView, CitaView, DoctorView,
            EstadisticaGlobalView, EstadoSolicitudesView, HistorialPruebasView,
            EstadisticaMedicoView,
            IncidenciaEncuestaView,
            InformeClinicoView, InformeOperativoView, InformacionSeguimientoView,
            SolicitudPruebaView, ListaEsperaView,
            SeguimientoView, NotificacionView, ParametrosMaestrosView, AuditoriaView,
            AgendaMedicaView, IntegracionHospitalariaView, RegistroRealizacionView {

        private JTextArea area;

        private void establecerArea(JTextArea area) {
            this.area = Objects.requireNonNull(area, "area");
        }

        @Override
        public void mostrarPaciente(PacienteDTO paciente) {
            escribir(paciente);
        }

        @Override
        public void mostrarPacientes(List<PacienteDTO> pacientes) {
            mostrarLista(pacientes);
        }

        @Override
        public void mostrarHistorial(List<EntradaHistorialPruebaDTO> historial) {
            mostrarLista(historial);
        }

        @Override
        public void mostrarDetalle(EntradaHistorialPruebaDTO entrada) {
            escribir(entrada);
        }

        @Override
        public void mostrarInforme(InformeOperativoDTO informe) {
            escribir(informe);
        }

        @Override
        public void mostrarCsv(String csv) {
            escribir(csv);
        }

        @Override
        public void mostrarEstadisticas(EstadisticasMedicoDTO estadisticas) {
            escribir(estadisticas);
        }

        @Override
        public void mostrarEstadisticas(EstadisticasGlobalesDTO estadisticas) {
            mostrarLista(estadisticas == null ? null : estadisticas.getFilas());
        }

        @Override
        public void mostrarSolicitudes(List<SolicitudEstadoDTO> solicitudes) {
            mostrarLista(solicitudes);
        }

        @Override
        public void mostrarDetalle(SolicitudEstadoDTO solicitud) {
            escribir(solicitud);
        }

        @Override
        public void mostrarDisponibilidad(List<HuecoAgendaDTO> disponibilidad) {
            mostrarLista(disponibilidad);
        }

        @Override
        public void mostrarCita(CitaDTO cita) {
            escribir(cita);
        }

        @Override
        public void mostrarCitas(List<CitaDTO> citas) {
            mostrarLista(citas);
        }

        @Override
        public void mostrarDoctor(DoctorDTO doctor) {
            escribir(doctor);
        }

        @Override
        public void mostrarDoctores(List<DoctorDTO> doctores) {
            mostrarLista(doctores);
        }

        @Override
        public void mostrarInformes(List<InformeClinicoDTO> informes) {
            mostrarLista(informes);
        }

        @Override
        public void mostrarInforme(InformeClinicoDTO informe) {
            escribir(informe);
        }

        @Override
        public void mostrarIncidencia(IncidenciaPacienteDTO incidencia) {
            escribir(incidencia);
        }

        @Override
        public void mostrarIncidenciasPaciente(List<IncidenciaPacienteDTO> incidencias) {
            mostrarLista(incidencias);
        }

        @Override
        public void mostrarEncuesta(EncuestaSatisfaccionDTO encuesta) {
            escribir(encuesta);
        }

        @Override
        public void mostrarImagenes(List<ImagenMedicaDTO> imagenes) {
            mostrarLista(imagenes);
        }

        @Override
        public void mostrarTiposPrueba(List<TipoPruebaDTO> tiposPrueba) {
            mostrarLista(tiposPrueba);
        }

        @Override
        public void mostrarSolicitudesPendientes(List<SolicitudPruebaDTO> solicitudes) {
            mostrarLista(solicitudes);
        }

        @Override
        public void mostrarListaEspera(List<ListaEsperaDTO> entradas) {
            mostrarLista(entradas);
        }

        @Override
        public void mostrarEntrada(ListaEsperaDTO entrada) {
            escribir(entrada);
        }

        @Override
        public void mostrarHueco(Optional<LocalTime> hueco) {
            escribir(hueco != null && hueco.isPresent()
                    ? "Hueco disponible: " + hueco.orElseThrow()
                    : "No hay hueco disponible.");
        }

        @Override
        public void mostrarProtocolos(List<ProtocoloDTO> protocolos) {
            mostrarLista(protocolos);
        }

        @Override
        public void mostrarHorarios(List<HorarioAtencionDTO> horarios) {
            mostrarLista(horarios);
        }

        @Override
        public void mostrarPoliticas(List<PoliticaCitacionDTO> politicas) {
            mostrarLista(politicas);
        }

        @Override
        public void mostrarParametrosPrioridad(List<ParametroPrioridadDTO> parametros) {
            mostrarLista(parametros);
        }

        @Override
        public void mostrarNivelesPrioridad(List<String> niveles) {
            mostrarLista(niveles);
        }

        @Override
        public void mostrarPistas(List<AuditoriaDTO> pistas) {
            mostrarLista(pistas);
        }

        @Override
        public void mostrarAgendas(List<AgendaMedicaDTO> agendas) {
            mostrarLista(agendas);
        }

        @Override
        public void mostrarExcepciones(List<ExcepcionAgendaDTO> excepciones) {
            mostrarLista(excepciones);
        }

        @Override
        public void mostrarAntecedentes(List<AntecedenteClinicoDTO> antecedentes) {
            mostrarLista(antecedentes);
        }

        @Override
        public void mostrarFallo(FalloIntegracionDTO fallo) {
            escribir(fallo);
        }

        @Override
        public void mostrarFallos(List<FalloIntegracionDTO> fallos) {
            mostrarLista(fallos);
        }

        @Override
        public void mostrarNotificaciones(List<NotificacionDTO> notificaciones) {
            mostrarLista(notificaciones);
        }

        @Override
        public void mostrarNotificacion(NotificacionDTO notificacion) {
            escribir(notificacion);
        }

        @Override
        public void mostrarRegla(ReglaSeguimientoDTO regla) {
            escribir(regla);
        }

        @Override
        public void mostrarReglas(List<ReglaSeguimientoDTO> reglas) {
            mostrarLista(reglas);
        }

        @Override
        public void mostrarSeguimiento(SeguimientoDTO seguimiento) {
            escribir(seguimiento);
        }

        @Override
        public void mostrarSeguimientos(List<SeguimientoDTO> seguimientos) {
            mostrarLista(seguimientos);
        }

        @Override
        public void mostrarInformacionSeguimientos(
                List<InformacionSeguimientoDTO> seguimientos) {
            mostrarLista(seguimientos);
        }

        @Override
        public void mostrarInformacionSeguimiento(InformacionSeguimientoDTO seguimiento) {
            escribir(seguimiento);
        }

        @Override
        public void mostrarRegistro(RegistroRealizacionDTO registro) {
            escribir(registro);
        }

        @Override
        public void mostrarIncidencias(List<IncidenciaDTO> incidencias) {
            mostrarLista(incidencias);
        }

        @Override
        public void mostrarMensaje(String mensaje) {
            escribir(mensaje);
        }

        @Override
        public void mostrarConfirmacion(String mensaje) {
            escribir("OK: " + mensaje);
        }

        @Override
        public void mostrarError(String mensaje) {
            escribir("Error: " + mensaje);
        }

        private void mostrarLista(List<?> elementos) {
            if (elementos == null || elementos.isEmpty()) {
                escribir("No hay resultados.");
                return;
            }
            for (Object elemento : elementos) {
                escribir(elemento);
            }
        }

        private void escribir(Object valor) {
            String mensaje = valor == null ? "-" : formatear(valor);
            area.append(mensaje + "\n");
            area.setCaretPosition(area.getDocument().getLength());
        }

        private String formatear(Object valor) {
            if (valor instanceof EstadisticasMedicoDTO estadisticas) {
                return "Estadisticas medico " + estadisticas.getDoctorNombre()
                        + " [" + estadisticas.getDesde() + ".." + estadisticas.getHasta() + "]"
                        + " solicitudes=" + estadisticas.getTotalSolicitudes()
                        + ", conEspera=" + estadisticas.getSolicitudesConEspera()
                        + ", esperaMediaDias=" + estadisticas.getTiempoEsperaMedioDias()
                        + ", recursos=" + estadisticas.getUsoRecursos().size()
                        + ", adherencia=" + estadisticas.getPorcentajeAdherencia() + "% ("
                        + estadisticas.getSeguimientosAdheridos() + "/"
                        + estadisticas.getTotalSeguimientos() + ")";
            }
            if (valor instanceof FilaEstadisticaDTO fila) {
                return "Estadística " + fila.getModulo() + " / " + fila.getRol() + " / "
                        + fila.getTipoPrueba() + " / " + fila.getEstado() + ": "
                        + fila.getCantidad();
            }
            if (valor instanceof InformeOperativoDTO informe) {
                return "Informe " + informe.getTipo() + " (" + informe.getDesde() + " - "
                        + informe.getHasta() + "): " + informe.getFilas().size() + " filas";
            }
            if (valor instanceof SolicitudEstadoDTO solicitud) {
                return "Solicitud #" + solicitud.getSolicitudId() + ": "
                        + solicitud.getTipoPruebaNombre() + " [" + solicitud.getEstado()
                        + "] paciente=" + solicitud.getPacienteNombre()
                        + " cita=" + solicitud.getCitaId();
            }
            if (valor instanceof HuecoAgendaDTO hueco) {
                return "Agenda " + hueco.getFecha() + ": " + hueco.getSlotsLibres()
                        + " libres de " + hueco.getSlotsTotales()
                        + " (" + hueco.getHoraInicio() + "-" + hueco.getHoraFin() + ")";
            }
            if (valor instanceof EntradaHistorialPruebaDTO entrada) {
                return "Historial #" + entrada.getSolicitudId() + ": "
                        + entrada.getTipoPruebaNombre() + " (" + entrada.getModalidad() + ") ["
                        + entrada.getEstado() + "] fecha=" + entrada.getFechaRealizacion()
                        + " informe=" + (entrada.getInformeId() == null ? "No" : "Sí");
            }
            if (valor instanceof PacienteDTO paciente) {
                return "Paciente #" + paciente.getId() + ": " + paciente.getNombre() + " "
                        + paciente.getApellidos() + " (" + paciente.getDni() + ")";
            }
            if (valor instanceof CitaDTO cita) {
                return "Cita #" + cita.getId() + ": " + cita.getFecha() + " " + cita.getHora()
                        + " [" + cita.getEstado() + "] paciente=" + cita.getPacienteId();
            }
            if (valor instanceof DoctorDTO doctor) {
                return "Médico #" + doctor.getId() + ": " + doctor.getNombre() + " "
                        + doctor.getApellidos() + " (" + doctor.getEspecialidad() + ")";
            }
            if (valor instanceof InformeClinicoDTO informe) {
                return "Informe #" + informe.getId() + ": " + informe.getEstado()
                        + " solicitud=" + informe.getSolicitudId() + " - " + informe.getConclusion();
            }
            if (valor instanceof ImagenMedicaDTO imagen) {
                return "Imagen #" + imagen.getId() + ": estudio=" + imagen.getEstudioId()
                        + " serie=" + imagen.getSerie() + " (" + imagen.getFormato() + ")";
            }
            if (valor instanceof SolicitudPruebaDTO solicitud) {
                return "Solicitud #" + solicitud.getId() + ": " + solicitud.getEstado()
                        + " paciente=" + solicitud.getPacienteId()
                        + " prioridad=" + solicitud.getPrioridad();
            }
            if (valor instanceof ListaEsperaDTO entrada) {
                return "Lista de espera #" + entrada.getId() + ": paciente="
                        + entrada.getPacienteId() + " prueba=" + entrada.getTipoPruebaNombre()
                        + " prioridad=" + entrada.getPrioridad() + " estado=" + entrada.getEstado();
            }
            if (valor instanceof TipoPruebaDTO tipo) {
                return "Tipo de prueba #" + tipo.getId() + ": " + tipo.getNombre()
                        + " (" + tipo.getModalidad() + ")";
            }
            if (valor instanceof ProtocoloDTO protocolo) {
                return "Protocolo #" + protocolo.getId() + ": " + protocolo.getNombre();
            }
            if (valor instanceof HorarioAtencionDTO horario) {
                return "Horario #" + horario.getId() + ": " + horario.getDiaSemana()
                        + " " + horario.getHoraInicio() + "-" + horario.getHoraFin();
            }
            if (valor instanceof PoliticaCitacionDTO politica) {
                return "Política #" + politica.getId() + ": " + politica.getNombre();
            }
            if (valor instanceof ParametroPrioridadDTO parametro) {
                return "Prioridad #" + parametro.getId() + ": " + parametro.getPrioridad()
                        + " (" + parametro.getDiasMaximosEspera() + " días)";
            }
            if (valor instanceof AuditoriaDTO pista) {
                return "Pista #" + pista.getId() + ": " + pista.getTipo() + " usuario="
                        + pista.getUsuarioId() + " " + pista.getFechaHora() + " recurso="
                        + pista.getRecurso() + " acción=" + pista.getAccion();
            }
            if (valor instanceof AgendaMedicaDTO agenda) {
                return "Agenda #" + agenda.getId() + ": médico=" + agenda.getDoctorId()
                        + " " + agenda.getFecha() + " " + agenda.getHoraInicio() + "-"
                        + agenda.getHoraFin() + " capacidad=" + agenda.getCapacidad()
                        + " activa=" + agenda.getActiva();
            }
            if (valor instanceof ExcepcionAgendaDTO excepcion) {
                return "Excepción #" + excepcion.getId() + ": médico=" + excepcion.getDoctorId()
                        + " " + excepcion.getFechaInicio() + " a " + excepcion.getFechaFin()
                        + " motivo=" + excepcion.getMotivo();
            }
            if (valor instanceof NotificacionDTO notificacion) {
                return "Notificación #" + notificacion.getId() + ": " + notificacion.getTipo()
                        + " [" + notificacion.getEstado() + "] paciente="
                        + notificacion.getPacienteId() + " intentos=" + notificacion.getIntentos();
            }
            if (valor instanceof AntecedenteClinicoDTO antecedente) {
                return "Antecedente #" + antecedente.getId() + ": "
                        + antecedente.getDescripcion() + " (" + antecedente.getFecha() + ")";
            }
            if (valor instanceof FalloIntegracionDTO fallo) {
                return "Fallo #" + fallo.getId() + ": " + fallo.getSistema() + " / "
                        + fallo.getOperacion() + " [" + fallo.getEstado() + "] intentos="
                        + fallo.getIntentos() + " - " + fallo.getDetalle();
            }
            if (valor instanceof ReglaSeguimientoDTO regla) {
                return "Regla #" + regla.getId() + ": " + regla.getPeriodicidad()
                        + " x" + regla.getNumeroSeguimientos() + " desde " + regla.getFechaInicio()
                        + " [" + regla.getEstado() + "] paciente=" + regla.getPacienteId();
            }
            if (valor instanceof SeguimientoDTO seguimiento) {
                return "Seguimiento #" + seguimiento.getId() + ": " + seguimiento.getFechaPrevista()
                        + " [" + seguimiento.getEstado() + "] regla=" + seguimiento.getReglaId()
                        + " orden=" + seguimiento.getNumeroOrden();
            }
            if (valor instanceof InformacionSeguimientoDTO informacion) {
                return "Seguimiento #" + informacion.getSeguimientoId() + ": "
                        + informacion.getTipoPruebaNombre() + " ("
                        + informacion.getFechaPrevista() + ") [" + informacion.getEstado()
                        + "] - " + informacion.getRecomendaciones();
            }

            if (valor instanceof RegistroRealizacionDTO registro) {
                return "Realización #" + registro.getId() + ": cita=" + registro.getCitaId()
                        + " solicitud=" + registro.getSolicitudId()
                        + " estado=" + registro.getEstadoCita()
                        + " fecha=" + registro.getFechaHoraRealizacion()
                        + " incidencias=" + registro.getIncidencias().size();
            }
            if (valor instanceof IncidenciaDTO incidencia) {
                return "Incidencia #" + incidencia.getId() + ": cita=" + incidencia.getCitaId()
                        + " prueba=" + incidencia.getSolicitudId()
                        + " paciente=" + incidencia.getPacienteId()
                        + " - " + incidencia.getDescripcion();
            }
            if (valor instanceof IncidenciaPacienteDTO incidencia) {
                return "Incidencia paciente #" + incidencia.getId() + " [" + incidencia.getEstado()
                        + "]: solicitud=" + incidencia.getSolicitudId()
                        + " categor?a=" + incidencia.getCategoria()
                        + " - " + incidencia.getDescripcion();
            }
            if (valor instanceof EncuestaSatisfaccionDTO encuesta) {
                return "Encuesta #" + encuesta.getId() + ": solicitud=" + encuesta.getSolicitudId()
                        + " puntuaci?n=" + encuesta.getPuntuacion()
                        + " comentario=" + encuesta.getComentario();
            }
            return String.valueOf(valor);
        }
    }
}
