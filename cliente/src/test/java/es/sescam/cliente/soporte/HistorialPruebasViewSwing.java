package es.sescam.cliente.soporte;


import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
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

import es.sescam.cliente.controller.HistorialPruebasController;
import es.sescam.cliente.controller.HistorialPruebasControllerImpl;
import es.sescam.cliente.model.EntradaHistorialPruebaDTO;
import es.sescam.cliente.service.api.HistorialPruebasApiClient;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.view.contratos.HistorialPruebasView;

/**
 * Vista de escritorio (Swing) del historial de pruebas diagnósticas (CU-03).
 * <p>
 * Muestra las pruebas realizadas o informadas del paciente, ordenadas por fecha,
 * y permite abrir el detalle con el informe asociado.
 * </p>
 */
public class HistorialPruebasViewSwing extends JFrame implements HistorialPruebasView {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNAS = {
        "Solicitud", "Fecha", "Prueba", "Modalidad", "Estado", "Informe"
    };
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    private final HistorialPruebasController controlador;
    private final Solicitante solicitante;

    private final JTextField campoSolicitud = new JTextField(8);
    private final DefaultTableModel modeloTabla = new DefaultTableModel(COLUMNAS, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modeloTabla);
    private final JTextArea areaInforme = new JTextArea(12, 70);
    private final JTextArea areaMensajes = new JTextArea(4, 70);

    /**
     * Crea la ventana del historial de pruebas.
     *
     * @param controlador controlador de presentación
     * @param solicitante paciente autenticado
     */
    public HistorialPruebasViewSwing(HistorialPruebasController controlador,
                                     Solicitante solicitante) {
        super("Historial de pruebas - SESCAM");
        this.controlador = Objects.requireNonNull(controlador, "controlador");
        this.solicitante = Objects.requireNonNull(solicitante, "solicitante");
        configurarInterfaz();
    }

    @Override
    public void mostrarHistorial(List<EntradaHistorialPruebaDTO> historial) {
        enHiloDeEventos(() -> {
            modeloTabla.setRowCount(0);
            if (historial == null) {
                return;
            }
            for (EntradaHistorialPruebaDTO entrada : historial) {
                if (entrada == null) {
                    continue;
                }
                modeloTabla.addRow(new Object[] {
                    entrada.getSolicitudId(),
                    formatearFecha(entrada.getFechaRealizacion() != null
                            ? entrada.getFechaRealizacion() : entrada.getFechaSolicitud()),
                    entrada.getTipoPruebaNombre(),
                    entrada.getModalidad(),
                    entrada.getEstado(),
                    entrada.getInformeId() == null ? "No" : "Sí"
                });
            }
            areaMensajes.append("Historial cargado con " + historial.size() + " pruebas.\n");
        });
    }

    @Override
    public void mostrarDetalle(EntradaHistorialPruebaDTO entrada) {
        enHiloDeEventos(() -> {
            if (entrada == null) {
                return;
            }
            campoSolicitud.setText(entrada.getSolicitudId() == null
                    ? "" : entrada.getSolicitudId().toString());
            String contenido = entrada.getInformeContenido();
            if (contenido == null || contenido.isBlank()) {
                contenido = entrada.getInformeResumen() == null
                        ? "Esta prueba no tiene informe asociado."
                        : entrada.getInformeResumen();
            }
            areaInforme.setText(contenido);
            areaMensajes.append("Detalle cargado de la solicitud "
                    + entrada.getSolicitudId() + ".\n");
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
            HistorialPruebasApiClient api = new HistorialPruebasApiClientDemo(
                    "http://localhost");
            VistaDiferida vistaDiferida = new VistaDiferida();
            HistorialPruebasController controlador =
                    new HistorialPruebasControllerImpl(api, vistaDiferida);
            Solicitante solicitante = new Solicitante("12345678Z", RolSolicitante.PACIENTE);
            HistorialPruebasViewSwing ventana =
                    new HistorialPruebasViewSwing(controlador, solicitante);
            vistaDiferida.establecerDestino(ventana);
            ventana.setVisible(true);
            ventana.consultarHistorial();
        });
    }

    private void configurarInterfaz() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        add(crearPanelSuperior(), BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(crearPanelInferior(), BorderLayout.SOUTH);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                seleccionarFila();
            }
        });
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Historial de pruebas"));
        panel.add(new JLabel("ID solicitud:"));
        panel.add(campoSolicitud);
        JButton botonHistorial = new JButton("Mis pruebas");
        JButton botonDetalle = new JButton("Detalle");
        botonHistorial.addActionListener(evento -> consultarHistorial());
        botonDetalle.addActionListener(evento -> consultarDetalle());
        panel.add(botonHistorial);
        panel.add(botonDetalle);
        return panel;
    }

    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        areaInforme.setEditable(false);
        areaInforme.setLineWrap(true);
        areaInforme.setWrapStyleWord(true);
        JScrollPane scrollInforme = new JScrollPane(areaInforme);
        scrollInforme.setBorder(BorderFactory.createTitledBorder("Informe"));
        areaMensajes.setEditable(false);
        areaMensajes.setLineWrap(true);
        areaMensajes.setWrapStyleWord(true);
        JScrollPane scrollMensajes = new JScrollPane(areaMensajes);
        scrollMensajes.setBorder(BorderFactory.createTitledBorder("Mensajes"));
        panel.add(scrollInforme, BorderLayout.CENTER);
        panel.add(scrollMensajes, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Consulta y muestra el historial del paciente.
     */
    public void consultarHistorial() {
        controlador.consultarMisPruebas(solicitante);
    }

    private void consultarDetalle() {
        String valor = campoSolicitud.getText().trim();
        if (valor.isEmpty()) {
            mostrarError("Introduzca el identificador de la solicitud");
            return;
        }
        try {
            controlador.consultarDetalle(solicitante, Long.valueOf(valor));
        } catch (NumberFormatException excepcion) {
            mostrarError("El identificador de la solicitud debe ser numérico");
        }
    }

    private void seleccionarFila() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Object valor = modeloTabla.getValueAt(fila, 0);
        campoSolicitud.setText(valor == null ? "" : valor.toString());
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
     * Vista intermedia que permite construir el controlador antes que la
     * ventana, evitando una dependencia circular en el arranque.
     */
    private static final class VistaDiferida implements HistorialPruebasView {

        private HistorialPruebasView destino;

        private void establecerDestino(HistorialPruebasView destino) {
            this.destino = destino;
        }

        @Override
        public void mostrarHistorial(List<EntradaHistorialPruebaDTO> historial) {
            if (destino != null) {
                destino.mostrarHistorial(historial);
            }
        }

        @Override
        public void mostrarDetalle(EntradaHistorialPruebaDTO entrada) {
            if (destino != null) {
                destino.mostrarDetalle(entrada);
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
