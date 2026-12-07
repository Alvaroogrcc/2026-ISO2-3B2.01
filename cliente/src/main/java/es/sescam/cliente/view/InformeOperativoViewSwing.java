package es.sescam.cliente.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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

import es.sescam.cliente.controller.InformeOperativoController;
import es.sescam.cliente.controller.InformeOperativoControllerImpl;
import es.sescam.cliente.model.InformeOperativoDTO;
import es.sescam.cliente.service.InformeOperativoApiClient;
import es.sescam.cliente.service.InformeOperativoApiClientRest;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Vista de escritorio (Swing) de los informes operativos (CU-16).
 */
public class InformeOperativoViewSwing extends JFrame implements InformeOperativoView {

    private static final long serialVersionUID = 1L;

    private final InformeOperativoController controlador;
    private final Solicitante solicitante;

    private final JTextField campoDesde = new JTextField(10);
    private final JTextField campoHasta = new JTextField(10);
    private final DefaultTableModel modelo = new DefaultTableModel();
    private final JTable tabla = new JTable(modelo);
    private final JTextArea areaCsv = new JTextArea(12, 70);
    private final JTextArea areaMensajes = new JTextArea(4, 70);
    private InformeOperativoDTO ultimoInforme;

    /**
     * Crea la ventana de informes operativos.
     *
     * @param controlador controlador de presentación
     * @param solicitante usuario administrativo autenticado
     */
    public InformeOperativoViewSwing(InformeOperativoController controlador,
                                     Solicitante solicitante) {
        super("Informes operativos - SESCAM");
        this.controlador = Objects.requireNonNull(controlador, "controlador");
        this.solicitante = Objects.requireNonNull(solicitante, "solicitante");
        configurarInterfaz();
    }

    @Override
    public void mostrarInforme(InformeOperativoDTO informe) {
        enHiloDeEventos(() -> {
            ultimoInforme = informe;
            if (informe == null) {
                return;
            }
            modelo.setColumnCount(0);
            modelo.setRowCount(0);
            for (String columna : informe.getColumnas()) {
                modelo.addColumn(columna);
            }
            for (List<String> fila : informe.getFilas()) {
                modelo.addRow(fila.toArray());
            }
            areaMensajes.append("Informe " + informe.getTipo() + " generado con "
                    + informe.getFilas().size() + " filas.\n");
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
            InformeOperativoApiClient api = new InformeOperativoApiClientRest(
                    "http://localhost");
            VistaDiferida vistaDiferida = new VistaDiferida();
            InformeOperativoController controlador =
                    new InformeOperativoControllerImpl(api, vistaDiferida);
            Solicitante administrador = new Solicitante("00000001A",
                    RolSolicitante.ADMINISTRADOR);
            InformeOperativoViewSwing ventana =
                    new InformeOperativoViewSwing(controlador, administrador);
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
        split.setResizeWeight(0.5);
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
        panel.setBorder(BorderFactory.createTitledBorder("Periodo e informes"));
        panel.add(new JLabel("Desde:"));
        panel.add(campoDesde);
        panel.add(new JLabel("Hasta:"));
        panel.add(campoHasta);
        JButton botonOcupacion = new JButton("Ocupación");
        JButton botonEspera = new JButton("Tiempos de espera");
        JButton botonCancelaciones = new JButton("Cancelaciones");
        JButton botonExportar = new JButton("Exportar CSV");
        botonOcupacion.addActionListener(evento -> generarOcupacion());
        botonEspera.addActionListener(evento -> generarEspera());
        botonCancelaciones.addActionListener(evento -> generarCancelaciones());
        botonExportar.addActionListener(evento -> exportar());
        panel.add(botonOcupacion);
        panel.add(botonEspera);
        panel.add(botonCancelaciones);
        panel.add(botonExportar);
        return panel;
    }

    private void generarOcupacion() {
        LocalDate[] periodo = leerPeriodo();
        if (periodo != null) {
            controlador.generarOcupacion(solicitante, periodo[0], periodo[1]);
        }
    }

    private void generarEspera() {
        LocalDate[] periodo = leerPeriodo();
        if (periodo != null) {
            controlador.generarTiemposEspera(solicitante, periodo[0], periodo[1]);
        }
    }

    private void generarCancelaciones() {
        LocalDate[] periodo = leerPeriodo();
        if (periodo != null) {
            controlador.generarCancelaciones(solicitante, periodo[0], periodo[1]);
        }
    }

    private void exportar() {
        if (ultimoInforme == null) {
            mostrarError("Genere un informe antes de exportarlo");
            return;
        }
        controlador.exportar(solicitante, ultimoInforme);
    }

    private LocalDate[] leerPeriodo() {
        try {
            LocalDate desde = LocalDate.parse(campoDesde.getText().trim());
            LocalDate hasta = LocalDate.parse(campoHasta.getText().trim());
            return new LocalDate[] {desde, hasta};
        } catch (DateTimeParseException excepcion) {
            mostrarError("Las fechas deben tener formato yyyy-MM-dd");
            return null;
        }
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
    private static final class VistaDiferida implements InformeOperativoView {

        private InformeOperativoView destino;

        private void establecerDestino(InformeOperativoView destino) {
            this.destino = destino;
        }

        @Override
        public void mostrarInforme(InformeOperativoDTO informe) {
            if (destino != null) {
                destino.mostrarInforme(informe);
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
