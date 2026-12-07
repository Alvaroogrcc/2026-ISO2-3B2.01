package es.sescam.cliente.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import es.sescam.cliente.controller.EstadoSolicitudesController;
import es.sescam.cliente.controller.EstadoSolicitudesControllerImpl;
import es.sescam.cliente.model.EstadoSolicitud;
import es.sescam.cliente.model.HuecoAgendaDTO;
import es.sescam.cliente.model.SolicitudEstadoDTO;
import es.sescam.cliente.service.EstadoSolicitudesApiClient;
import es.sescam.cliente.service.EstadoSolicitudesApiClientRest;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Vista de escritorio (Swing) del estado de solicitudes y agendas (CU-08).
 */
public class EstadoSolicitudesViewSwing extends JFrame implements EstadoSolicitudesView {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNAS_SOLICITUDES = {
        "Solicitud", "Paciente", "Prueba", "Prioridad", "Estado", "Fecha"
    };
    private static final String[] COLUMNAS_AGENDA = {
        "Fecha", "Inicio", "Fin", "Slots", "Ocupados", "Libres"
    };
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    private final EstadoSolicitudesController controlador;
    private final Solicitante solicitante;

    private final JTextField campoSolicitud = new JTextField(8);
    private final JTextField campoDesde = new JTextField(10);
    private final JTextField campoHasta = new JTextField(10);
    private final JComboBox<EstadoSolicitud> comboEstado =
            new JComboBox<>(EstadoSolicitud.values());
    private final DefaultTableModel modeloSolicitudes =
            new DefaultTableModel(COLUMNAS_SOLICITUDES, 0) {
                private static final long serialVersionUID = 1L;

                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };
    private final DefaultTableModel modeloAgenda = new DefaultTableModel(COLUMNAS_AGENDA, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tablaSolicitudes = new JTable(modeloSolicitudes);
    private final JTable tablaAgenda = new JTable(modeloAgenda);
    private final JTextArea areaMensajes = new JTextArea(6, 70);

    /**
     * Crea la ventana de estado de solicitudes y agendas.
     *
     * @param controlador controlador de presentación
     * @param solicitante médico autenticado
     */
    public EstadoSolicitudesViewSwing(EstadoSolicitudesController controlador,
                                      Solicitante solicitante) {
        super("Estado de solicitudes y agendas - SESCAM");
        this.controlador = Objects.requireNonNull(controlador, "controlador");
        this.solicitante = Objects.requireNonNull(solicitante, "solicitante");
        configurarInterfaz();
    }

    @Override
    public void mostrarSolicitudes(List<SolicitudEstadoDTO> solicitudes) {
        enHiloDeEventos(() -> {
            modeloSolicitudes.setRowCount(0);
            if (solicitudes == null) {
                return;
            }
            for (SolicitudEstadoDTO solicitud : solicitudes) {
                if (solicitud == null) {
                    continue;
                }
                modeloSolicitudes.addRow(new Object[] {
                    solicitud.getSolicitudId(),
                    solicitud.getPacienteNombre(),
                    solicitud.getTipoPruebaNombre(),
                    solicitud.getPrioridad(),
                    solicitud.getEstado(),
                    formatearFecha(solicitud.getFechaSolicitud())
                });
            }
            areaMensajes.append("Solicitudes cargadas: " + solicitudes.size() + "\n");
        });
    }

    @Override
    public void mostrarDetalle(SolicitudEstadoDTO solicitud) {
        enHiloDeEventos(() -> {
            if (solicitud == null) {
                return;
            }
            campoSolicitud.setText(solicitud.getSolicitudId() == null
                    ? "" : solicitud.getSolicitudId().toString());
            areaMensajes.append("Solicitud " + solicitud.getSolicitudId() + ": "
                    + solicitud.getTipoPruebaNombre() + " para " + solicitud.getPacienteNombre()
                    + " [" + solicitud.getEstado() + "]"
                    + " cita=" + solicitud.getCitaId()
                    + " fechaCita=" + solicitud.getFechaCita()
                    + " " + solicitud.getHoraCita()
                    + " estadoCita=" + solicitud.getEstadoCita() + "\n");
        });
    }

    @Override
    public void mostrarDisponibilidad(List<HuecoAgendaDTO> disponibilidad) {
        enHiloDeEventos(() -> {
            modeloAgenda.setRowCount(0);
            if (disponibilidad == null) {
                return;
            }
            for (HuecoAgendaDTO hueco : disponibilidad) {
                if (hueco == null) {
                    continue;
                }
                modeloAgenda.addRow(new Object[] {
                    hueco.getFecha(),
                    hueco.getHoraInicio(),
                    hueco.getHoraFin(),
                    hueco.getSlotsTotales(),
                    hueco.getSlotsOcupados(),
                    hueco.getSlotsLibres()
                });
            }
            areaMensajes.append("Días de agenda cargados: " + disponibilidad.size() + "\n");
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
            JOptionPane.showMessageDialog(this, contenido, "Error",
                    JOptionPane.ERROR_MESSAGE);
        });
    }

    /**
     * Arranca la vista con datos de demostración.
     *
     * @param args argumentos de línea de comandos (no se utilizan)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            EstadoSolicitudesApiClient api = new EstadoSolicitudesApiClientRest(
                    "http://localhost");
            VistaDiferida vistaDiferida = new VistaDiferida();
            EstadoSolicitudesController controlador =
                    new EstadoSolicitudesControllerImpl(api, vistaDiferida);
            Solicitante medico = new Solicitante("00000002B", RolSolicitante.DOCTOR);
            EstadoSolicitudesViewSwing ventana =
                    new EstadoSolicitudesViewSwing(controlador, medico);
            vistaDiferida.establecerDestino(ventana);
            ventana.setVisible(true);
            ventana.consultarSolicitudes();
        });
    }

    private void configurarInterfaz() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        add(crearPanelSuperior(), BorderLayout.NORTH);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(tablaSolicitudes), new JScrollPane(tablaAgenda));
        split.setResizeWeight(0.6);
        add(split, BorderLayout.CENTER);
        areaMensajes.setEditable(false);
        areaMensajes.setLineWrap(true);
        areaMensajes.setWrapStyleWord(true);
        JScrollPane scrollMensajes = new JScrollPane(areaMensajes);
        scrollMensajes.setBorder(BorderFactory.createTitledBorder("Mensajes"));
        add(scrollMensajes, BorderLayout.SOUTH);
        tablaSolicitudes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaSolicitudes.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                seleccionarSolicitud();
            }
        });
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Consultas"));
        panel.add(new JLabel("ID solicitud:"));
        panel.add(campoSolicitud);
        panel.add(new JLabel("Desde:"));
        panel.add(campoDesde);
        panel.add(new JLabel("Hasta:"));
        panel.add(campoHasta);
        panel.add(new JLabel("Nuevo estado:"));
        panel.add(comboEstado);
        JButton botonSolicitudes = new JButton("Mis solicitudes");
        JButton botonDetalle = new JButton("Detalle");
        JButton botonAgenda = new JButton("Disponibilidad");
        JButton botonEstado = new JButton("Cambiar estado");
        botonSolicitudes.addActionListener(evento -> consultarSolicitudes());
        botonDetalle.addActionListener(evento -> consultarDetalle());
        botonAgenda.addActionListener(evento -> consultarAgenda());
        botonEstado.addActionListener(evento -> actualizarEstado());
        panel.add(botonSolicitudes);
        panel.add(botonDetalle);
        panel.add(botonAgenda);
        panel.add(botonEstado);
        return panel;
    }

    /**
     * Consulta las solicitudes del médico.
     */
    public void consultarSolicitudes() {
        controlador.consultarMisSolicitudes(solicitante);
    }

    private void consultarDetalle() {
        Long id = leerNumero(campoSolicitud.getText());
        if (id == null) {
            mostrarError("Introduzca un identificador de solicitud válido");
            return;
        }
        controlador.consultarDetalle(solicitante, id);
    }

    private void consultarAgenda() {
        try {
            LocalDate desde = LocalDate.parse(campoDesde.getText().trim());
            LocalDate hasta = LocalDate.parse(campoHasta.getText().trim());
            controlador.consultarDisponibilidad(solicitante, desde, hasta);
        } catch (DateTimeParseException excepcion) {
            mostrarError("Las fechas deben tener formato yyyy-MM-dd");
        }
    }

    private void actualizarEstado() {
        Long id = leerNumero(campoSolicitud.getText());
        if (id == null) {
            mostrarError("Introduzca un identificador de solicitud válido");
            return;
        }
        EstadoSolicitud estado = (EstadoSolicitud) comboEstado.getSelectedItem();
        controlador.actualizarEstado(solicitante, id, estado);
    }

    private void seleccionarSolicitud() {
        int fila = tablaSolicitudes.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Object valor = modeloSolicitudes.getValueAt(fila, 0);
        campoSolicitud.setText(valor == null ? "" : valor.toString());
    }

    private Long leerNumero(String valor) {
        try {
            return Long.valueOf(valor.trim());
        } catch (NumberFormatException excepcion) {
            return null;
        }
    }

    private String formatearFecha(Instant fecha) {
        return fecha == null ? "" : FORMATO_FECHA.format(fecha);
    }

    private String texto(String valor) {
        return valor == null ? "" : valor;
    }

    private void enHiloDeEventos(Runnable tarea) {
        if (SwingUtilities.isEventDispatchThread()) {
            tarea.run();
        } else {
            SwingUtilities.invokeLater(tarea);
        }
    }

    /**
     * Vista intermedia para construir el controlador antes que la ventana.
     */
    private static final class VistaDiferida implements EstadoSolicitudesView {

        private EstadoSolicitudesView destino;

        private void establecerDestino(EstadoSolicitudesView destino) {
            this.destino = destino;
        }

        @Override
        public void mostrarSolicitudes(List<SolicitudEstadoDTO> solicitudes) {
            if (destino != null) {
                destino.mostrarSolicitudes(solicitudes);
            }
        }

        @Override
        public void mostrarDetalle(SolicitudEstadoDTO solicitud) {
            if (destino != null) {
                destino.mostrarDetalle(solicitud);
            }
        }

        @Override
        public void mostrarDisponibilidad(List<HuecoAgendaDTO> disponibilidad) {
            if (destino != null) {
                destino.mostrarDisponibilidad(disponibilidad);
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
