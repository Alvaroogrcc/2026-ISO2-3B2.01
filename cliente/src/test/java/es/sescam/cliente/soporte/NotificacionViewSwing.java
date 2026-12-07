package es.sescam.cliente.soporte;


import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import es.sescam.cliente.controller.NotificacionController;
import es.sescam.cliente.controller.NotificacionControllerImpl;
import es.sescam.cliente.model.NotificacionDTO;
import es.sescam.cliente.service.api.NotificacionApiClient;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.view.contratos.NotificacionView;

/**
 * Vista de escritorio (Swing) para las notificaciones y recordatorios (CU-02).
 * <p>
 * Permite procesar recordatorios de citas, enviar preparaciones previas,
 * notificar informes disponibles, consultar el histórico de un paciente y
 * reintentar envíos fallidos. La vista solo recoge los datos del formulario,
 * invoca al {@link NotificacionController} y presenta los resultados; no accede
 * a servicios ni repositorios del servidor.
 * </p>
 */
public class NotificacionViewSwing extends JFrame implements NotificacionView {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNAS = {
        "ID", "Paciente", "Tipo", "Canal", "Estado", "Intentos", "Fecha"
    };
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());
    private static final DateTimeFormatter FORMATO_ENTRADA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final NotificacionController controlador;
    private final Solicitante solicitante;

    private final JTextField campoPacienteId = new JTextField(8);
    private final JTextField campoSolicitudId = new JTextField(8);
    private final JTextField campoInformeId = new JTextField(8);
    private final JTextField campoFecha = new JTextField(12);
    private final JTextArea areaMensajes = new JTextArea(6, 80);

    private final DefaultTableModel modelo = new DefaultTableModel(COLUMNAS, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final List<NotificacionDTO> notificacionesMostradas = new ArrayList<>();

    /**
     * Crea la ventana de notificaciones.
     *
     * @param controlador controlador de presentación de notificaciones
     * @param solicitante usuario autenticado que realiza las operaciones
     */
    public NotificacionViewSwing(NotificacionController controlador, Solicitante solicitante) {
        super("Notificaciones y recordatorios - SESCAM");
        this.controlador = Objects.requireNonNull(controlador, "controlador");
        this.solicitante = Objects.requireNonNull(solicitante, "solicitante");
        configurarInterfaz();
    }

    @Override
    public void mostrarNotificaciones(List<NotificacionDTO> notificaciones) {
        enHiloDeEventos(() -> {
            modelo.setRowCount(0);
            notificacionesMostradas.clear();
            if (notificaciones != null) {
                for (NotificacionDTO notificacion : notificaciones) {
                    if (notificacion == null) {
                        continue;
                    }
                    notificacionesMostradas.add(notificacion);
                    modelo.addRow(new Object[] {
                        notificacion.getId(),
                        notificacion.getPacienteId(),
                        notificacion.getTipo(),
                        notificacion.getCanal(),
                        notificacion.getEstado(),
                        notificacion.getIntentos(),
                        formatearFecha(notificacion.getFechaEnvio() != null
                                ? notificacion.getFechaEnvio()
                                : notificacion.getFechaCreacion())
                    });
                }
            }
            if (!notificacionesMostradas.isEmpty()) {
                tabla.setRowSelectionInterval(0, 0);
            }
            areaMensajes.append("Notificaciones mostradas: " + modelo.getRowCount() + ".\n");
        });
    }

    @Override
    public void mostrarNotificacion(NotificacionDTO notificacion) {
        enHiloDeEventos(() -> {
            if (notificacion == null) {
                areaMensajes.append("No se ha encontrado la notificación solicitada.\n");
                return;
            }
            mostrarNotificaciones(List.of(notificacion));
            areaMensajes.append("Notificación #" + notificacion.getId() + ": "
                    + notificacion.getTipo() + " [" + notificacion.getEstado() + "].\n");
        });
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        enHiloDeEventos(() -> areaMensajes.append(texto(mensaje) + "\n"));
    }

    @Override
    public void mostrarConfirmacion(String mensaje) {
        enHiloDeEventos(() -> {
            String contenido = texto(mensaje);
            areaMensajes.append(contenido + "\n");
            JOptionPane.showMessageDialog(this, contenido, "Confirmación",
                    JOptionPane.INFORMATION_MESSAGE);
        });
    }

    @Override
    public void mostrarError(String mensaje) {
        enHiloDeEventos(() -> {
            String contenido = texto(mensaje);
            areaMensajes.append("Error: " + contenido + "\n");
            JOptionPane.showMessageDialog(this, contenido, "Error", JOptionPane.ERROR_MESSAGE);
        });
    }

    /**
     * Arranca la vista con un cliente de API local y un solicitante
     * administrador de ejemplo.
     *
     * @param args argumentos de línea de comandos (no se utilizan)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            NotificacionApiClient api = new NotificacionApiClientDemo("http://localhost");
            VistaDiferida vistaDiferida = new VistaDiferida();
            NotificacionController controlador = new NotificacionControllerImpl(api, vistaDiferida);
            Solicitante administrador = new Solicitante("00000000T", RolSolicitante.ADMINISTRADOR);
            NotificacionViewSwing ventana = new NotificacionViewSwing(controlador, administrador);
            vistaDiferida.establecerDestino(ventana);
            ventana.campoPacienteId.setText("101");
            ventana.campoSolicitudId.setText("1");
            ventana.campoInformeId.setText("1");
            ventana.campoFecha.setText(LocalDate.now().toString());
            ventana.setVisible(true);
        });
    }

    private void configurarInterfaz() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        areaMensajes.setEditable(false);
        areaMensajes.setLineWrap(true);
        areaMensajes.setWrapStyleWord(true);

        add(crearPanelFormulario(), BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        JScrollPane desplazamientoMensajes = new JScrollPane(areaMensajes);
        desplazamientoMensajes.setBorder(BorderFactory.createTitledBorder("Mensajes"));
        add(desplazamientoMensajes, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Notificaciones"));
        int fila = 0;
        agregarCampo(panel, "ID paciente:", campoPacienteId, fila++);
        agregarCampo(panel, "ID solicitud:", campoSolicitudId, fila++);
        agregarCampo(panel, "ID informe:", campoInformeId, fila++);
        agregarCampo(panel, "Fecha (yyyy-MM-dd):", campoFecha, fila++);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        JButton botonRecordatorios = new JButton("Procesar recordatorios");
        botonRecordatorios.addActionListener(evento -> ejecutarRecordatorios());
        JButton botonPreparacion = new JButton("Enviar preparación");
        botonPreparacion.addActionListener(evento -> ejecutarPreparacion());
        JButton botonInforme = new JButton("Notificar informe");
        botonInforme.addActionListener(evento -> ejecutarInforme());
        JButton botonListar = new JButton("Listar histórico");
        botonListar.addActionListener(evento -> ejecutarListado());
        JButton botonReintentar = new JButton("Reintentar");
        botonReintentar.addActionListener(evento -> ejecutarReintento());
        JButton botonPendientes = new JButton("Reintentar pendientes");
        botonPendientes.addActionListener(evento -> ejecutarReintentoPendientes());
        botones.add(botonRecordatorios);
        botones.add(botonPreparacion);
        botones.add(botonInforme);
        botones.add(botonListar);
        botones.add(botonReintentar);
        botones.add(botonPendientes);

        GridBagConstraints restriccionesBotones = new GridBagConstraints();
        restriccionesBotones.gridx = 0;
        restriccionesBotones.gridy = fila;
        restriccionesBotones.gridwidth = 2;
        restriccionesBotones.fill = GridBagConstraints.HORIZONTAL;
        restriccionesBotones.insets = new Insets(8, 4, 4, 4);
        panel.add(botones, restriccionesBotones);
        return panel;
    }

    private void agregarCampo(JPanel panel, String etiqueta, JTextField campo, int fila) {
        GridBagConstraints restriccionesEtiqueta = new GridBagConstraints();
        restriccionesEtiqueta.gridx = 0;
        restriccionesEtiqueta.gridy = fila;
        restriccionesEtiqueta.anchor = GridBagConstraints.LINE_END;
        restriccionesEtiqueta.insets = new Insets(2, 4, 2, 4);
        panel.add(new JLabel(etiqueta), restriccionesEtiqueta);

        GridBagConstraints restriccionesCampo = new GridBagConstraints();
        restriccionesCampo.gridx = 1;
        restriccionesCampo.gridy = fila;
        restriccionesCampo.weightx = 1.0;
        restriccionesCampo.fill = GridBagConstraints.HORIZONTAL;
        restriccionesCampo.insets = new Insets(2, 4, 2, 4);
        panel.add(campo, restriccionesCampo);
    }

    private void ejecutarRecordatorios() {
        try {
            controlador.procesarRecordatorios(solicitante, leerFecha());
        } catch (IllegalArgumentException excepcion) {
            mostrarError(excepcion.getMessage());
        }
    }

    private void ejecutarPreparacion() {
        try {
            controlador.enviarPreparacion(solicitante, leerIdentificador(campoSolicitudId.getText(),
                    "Introduzca un ID de solicitud válido"));
        } catch (IllegalArgumentException excepcion) {
            mostrarError(excepcion.getMessage());
        }
    }

    private void ejecutarInforme() {
        try {
            controlador.notificarInforme(solicitante, leerIdentificador(campoInformeId.getText(),
                    "Introduzca un ID de informe válido"));
        } catch (IllegalArgumentException excepcion) {
            mostrarError(excepcion.getMessage());
        }
    }

    private void ejecutarListado() {
        try {
            controlador.listarPorPaciente(solicitante, leerIdentificador(campoPacienteId.getText(),
                    "Introduzca un ID de paciente válido"));
        } catch (IllegalArgumentException excepcion) {
            mostrarError(excepcion.getMessage());
        }
    }

    private void ejecutarReintento() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= notificacionesMostradas.size()) {
            mostrarError("Seleccione una notificación de la tabla");
            return;
        }
        Long id = notificacionesMostradas.get(fila).getId();
        if (id == null) {
            mostrarError("La notificación seleccionada no tiene identificador");
            return;
        }
        controlador.reintentar(solicitante, id);
    }

    private void ejecutarReintentoPendientes() {
        controlador.reintentarPendientes(solicitante);
    }

    private LocalDate leerFecha() {
        try {
            return LocalDate.parse(texto(campoFecha.getText()).trim(), FORMATO_ENTRADA);
        } catch (DateTimeParseException excepcion) {
            throw new IllegalArgumentException("La fecha debe tener formato yyyy-MM-dd");
        }
    }

    private Long leerIdentificador(String valor, String mensaje) {
        try {
            return Long.valueOf(texto(valor).trim());
        } catch (NumberFormatException excepcion) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private String formatearFecha(Instant fecha) {
        return fecha == null ? "" : FORMATO_FECHA.format(fecha);
    }

    private String texto(Object valor) {
        return valor == null ? "" : valor.toString();
    }

    private void enHiloDeEventos(Runnable tarea) {
        if (SwingUtilities.isEventDispatchThread()) {
            tarea.run();
        } else {
            SwingUtilities.invokeLater(tarea);
        }
    }

    /**
     * Vista intermedia que permite construir el controlador antes que la ventana,
     * evitando una dependencia circular en el arranque de la aplicación.
     */
    private static final class VistaDiferida implements NotificacionView {

        private NotificacionView destino;

        private void establecerDestino(NotificacionView destino) {
            this.destino = destino;
        }

        @Override
        public void mostrarNotificaciones(List<NotificacionDTO> notificaciones) {
            if (destino != null) {
                destino.mostrarNotificaciones(notificaciones);
            }
        }

        @Override
        public void mostrarNotificacion(NotificacionDTO notificacion) {
            if (destino != null) {
                destino.mostrarNotificacion(notificacion);
            }
        }

        @Override
        public void mostrarMensaje(String mensaje) {
            if (destino != null) {
                destino.mostrarMensaje(mensaje);
            }
        }

        @Override
        public void mostrarConfirmacion(String mensaje) {
            if (destino != null) {
                destino.mostrarConfirmacion(mensaje);
            }
        }

        @Override
        public void mostrarError(String mensaje) {
            if (destino != null) {
                destino.mostrarError(mensaje);
            }
        }
    }
}
