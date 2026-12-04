package es.sescam.cliente.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import es.sescam.cliente.controller.EstadisticaGlobalController;
import es.sescam.cliente.controller.EstadisticaGlobalControllerImpl;
import es.sescam.cliente.model.EstadisticasGlobalesDTO;
import es.sescam.cliente.model.FilaEstadisticaDTO;
import es.sescam.cliente.model.RolEstadistica;
import es.sescam.cliente.service.EstadisticaGlobalApiClient;
import es.sescam.cliente.service.EstadisticaGlobalApiClientRest;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Vista de escritorio (Swing) de las estadísticas globales (CU-21).
 */
public class EstadisticaGlobalViewSwing extends JFrame implements EstadisticaGlobalView {

    private static final long serialVersionUID = 1L;

    private static final String TODOS = "TODOS";
    private static final String[] COLUMNAS = {
        "Módulo", "Rol", "Tipo de prueba", "Estado", "Cantidad"
    };

    private final EstadisticaGlobalController controlador;
    private final Solicitante solicitante;

    private final JTextField campoDesde = new JTextField(10);
    private final JTextField campoHasta = new JTextField(10);
    private final JTextField campoModulo = new JTextField(12);
    private final JComboBox<String> comboRol = new JComboBox<>(new String[] {
        TODOS, "PACIENTE", "MEDICO", "ADMINISTRATIVO", "ADMINISTRADOR_SISTEMA"
    });
    private final JTextField campoTipoPrueba = new JTextField(6);
    private final DefaultTableModel modelo = new DefaultTableModel(COLUMNAS, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final JTextArea areaCsv = new JTextArea(10, 70);
    private final JTextArea areaMensajes = new JTextArea(4, 70);
    private EstadisticasGlobalesDTO ultimasEstadisticas;

    /**
     * Crea la ventana de estadísticas globales.
     *
     * @param controlador controlador de presentación
     * @param solicitante administrador autenticado
     */
    public EstadisticaGlobalViewSwing(EstadisticaGlobalController controlador,
                                      Solicitante solicitante) {
        super("Estadísticas globales - SESCAM");
        this.controlador = Objects.requireNonNull(controlador, "controlador");
        this.solicitante = Objects.requireNonNull(solicitante, "solicitante");
        configurarInterfaz();
    }

    @Override
    public void mostrarEstadisticas(EstadisticasGlobalesDTO estadisticas) {
        enHiloDeEventos(() -> {
            ultimasEstadisticas = estadisticas;
            modelo.setRowCount(0);
            if (estadisticas == null) {
                return;
            }
            for (FilaEstadisticaDTO fila : estadisticas.getFilas()) {
                modelo.addRow(new Object[] {
                    fila.getModulo(), fila.getRol(), fila.getTipoPrueba(),
                    fila.getEstado(), fila.getCantidad()
                });
            }
            areaMensajes.append("Estadísticas cargadas: "
                    + estadisticas.getFilas().size() + " filas.\n");
        });
    }

    @Override
    public void mostrarCsv(String csv) {
        enHiloDeEventos(() -> areaCsv.setText(csv == null ? "" : csv));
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
            EstadisticaGlobalApiClient api = new EstadisticaGlobalApiClientRest(
                    "http://localhost");
            VistaDiferida vistaDiferida = new VistaDiferida();
            EstadisticaGlobalController controlador =
                    new EstadisticaGlobalControllerImpl(api, vistaDiferida);
            Solicitante administrador = new Solicitante("00000001A",
                    RolSolicitante.ADMINISTRADOR);
            EstadisticaGlobalViewSwing ventana =
                    new EstadisticaGlobalViewSwing(controlador, administrador);
            vistaDiferida.establecerDestino(ventana);
            ventana.setVisible(true);
        });
    }

    private void configurarInterfaz() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        add(crearPanelSuperior(), BorderLayout.NORTH);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(tabla), new JScrollPane(areaCsv));
        split.setResizeWeight(0.55);
        add(split, BorderLayout.CENTER);
        areaMensajes.setEditable(false);
        areaMensajes.setLineWrap(true);
        areaMensajes.setWrapStyleWord(true);
        JScrollPane scrollMensajes = new JScrollPane(areaMensajes);
        scrollMensajes.setBorder(BorderFactory.createTitledBorder("Mensajes"));
        add(scrollMensajes, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Filtros"));
        panel.add(new JLabel("Desde:"));
        panel.add(campoDesde);
        panel.add(new JLabel("Hasta:"));
        panel.add(campoHasta);
        panel.add(new JLabel("Módulo:"));
        panel.add(campoModulo);
        panel.add(new JLabel("Rol:"));
        panel.add(comboRol);
        panel.add(new JLabel("ID tipo prueba:"));
        panel.add(campoTipoPrueba);
        JButton botonConsultar = new JButton("Consultar");
        JButton botonExportar = new JButton("Exportar CSV");
        botonConsultar.addActionListener(evento -> consultar());
        botonExportar.addActionListener(evento -> exportar());
        panel.add(botonConsultar);
        panel.add(botonExportar);
        return panel;
    }

    private void consultar() {
        try {
            LocalDate desde = LocalDate.parse(campoDesde.getText().trim());
            LocalDate hasta = LocalDate.parse(campoHasta.getText().trim());
            String modulo = campoModulo.getText().trim();
            String rolSeleccionado = (String) comboRol.getSelectedItem();
            RolEstadistica rol = TODOS.equals(rolSeleccionado) ? null
                    : RolEstadistica.valueOf(rolSeleccionado);
            Long tipoPruebaId = campoTipoPrueba.getText().isBlank() ? null
                    : Long.valueOf(campoTipoPrueba.getText().trim());
            controlador.consultarEstadisticas(solicitante, desde, hasta,
                    modulo.isBlank() ? null : modulo, rol, tipoPruebaId);
        } catch (DateTimeParseException | IllegalArgumentException excepcion) {
            mostrarError("Revise las fechas y los filtros introducidos");
        }
    }

    private void exportar() {
        if (ultimasEstadisticas == null) {
            mostrarError("Consulte las estadísticas antes de exportarlas");
            return;
        }
        controlador.exportar(solicitante, ultimasEstadisticas);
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
    private static final class VistaDiferida implements EstadisticaGlobalView {

        private EstadisticaGlobalView destino;

        private void establecerDestino(EstadisticaGlobalView destino) {
            this.destino = destino;
        }

        @Override
        public void mostrarEstadisticas(EstadisticasGlobalesDTO estadisticas) {
            if (destino != null) {
                destino.mostrarEstadisticas(estadisticas);
            }
        }

        @Override
        public void mostrarCsv(String csv) {
            if (destino != null) {
                destino.mostrarCsv(csv);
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
