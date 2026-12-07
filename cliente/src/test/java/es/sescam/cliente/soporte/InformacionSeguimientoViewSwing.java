package es.sescam.cliente.soporte;


import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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

import es.sescam.cliente.controller.InformacionSeguimientoController;
import es.sescam.cliente.controller.InformacionSeguimientoControllerImpl;
import es.sescam.cliente.model.InformacionSeguimientoDTO;
import es.sescam.cliente.service.api.InformacionSeguimientoApiClient;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.view.contratos.InformacionSeguimientoView;

/**
 * Vista de escritorio (Swing) de la información de seguimiento y revisiones
 * (CU-05).
 * <p>
 * Permite al paciente consultar sus seguimientos y revisiones programadas,
 * obtener el detalle de un seguimiento y, al personal autorizado, listar los
 * seguimientos de un paciente. La vista solo recoge los datos del formulario,
 * invoca al {@link InformacionSeguimientoController} y presenta los resultados;
 * no accede a servicios ni repositorios del servidor.
 * </p>
 */
public class InformacionSeguimientoViewSwing extends JFrame
        implements InformacionSeguimientoView {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNAS = {
        "ID", "Prueba", "Fecha prevista", "Estado", "Recomendaciones"
    };

    private final InformacionSeguimientoController controlador;
    private final Solicitante solicitante;

    private final JTextField campoSeguimientoId = new JTextField(8);
    private final JTextField campoPacienteId = new JTextField(8);
    private final JTextArea areaMensajes = new JTextArea(6, 80);
    private final List<InformacionSeguimientoDTO> seguimientosMostrados = new ArrayList<>();

    private final DefaultTableModel modelo = new DefaultTableModel(COLUMNAS, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    /**
     * Crea la ventana de información de seguimiento.
     *
     * @param controlador controlador de presentación de información de seguimiento
     * @param solicitante usuario autenticado que realiza las operaciones
     */
    public InformacionSeguimientoViewSwing(InformacionSeguimientoController controlador,
            Solicitante solicitante) {
        super("Mi seguimiento - SESCAM");
        this.controlador = Objects.requireNonNull(controlador, "controlador");
        this.solicitante = Objects.requireNonNull(solicitante, "solicitante");
        configurarInterfaz();
    }

    @Override
    public void mostrarInformacionSeguimientos(List<InformacionSeguimientoDTO> seguimientos) {
        enHiloDeEventos(() -> {
            cargarTabla(seguimientos);
            areaMensajes.append("Seguimientos mostrados: " + modelo.getRowCount() + ".\n");
        });
    }

    @Override
    public void mostrarInformacionSeguimiento(InformacionSeguimientoDTO seguimiento) {
        enHiloDeEventos(() -> {
            if (seguimiento == null) {
                areaMensajes.append("No se ha encontrado el seguimiento solicitado.\n");
                return;
            }
            cargarTabla(List.of(seguimiento));
            areaMensajes.append("Seguimiento #" + seguimiento.getSeguimientoId() + ": "
                    + texto(seguimiento.getTipoPruebaNombre()) + " ["
                    + texto(seguimiento.getEstado()) + "] "
                    + texto(seguimiento.getFechaPrevista()) + ". Recomendaciones: "
                    + texto(seguimiento.getRecomendaciones()) + "\n");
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
     * Arranca la vista con un cliente de API local y un paciente de ejemplo.
     *
     * @param args argumentos de línea de comandos (no se utilizan)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            InformacionSeguimientoApiClient api =
                    new InformacionSeguimientoApiClientDemo("http://localhost");
            VistaDiferida vistaDiferida = new VistaDiferida();
            InformacionSeguimientoController controlador =
                    new InformacionSeguimientoControllerImpl(api, vistaDiferida);
            Solicitante paciente = new Solicitante("00000001A", RolSolicitante.PACIENTE);
            InformacionSeguimientoViewSwing ventana =
                    new InformacionSeguimientoViewSwing(controlador, paciente);
            vistaDiferida.establecerDestino(ventana);
            ventana.campoSeguimientoId.setText("1");
            ventana.campoPacienteId.setText("101");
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
        panel.setBorder(BorderFactory.createTitledBorder("Información de seguimiento"));
        int fila = 0;
        agregarCampo(panel, "ID seguimiento:", campoSeguimientoId, fila++);
        agregarCampo(panel, "ID paciente:", campoPacienteId, fila++);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        JButton botonMisSeguimientos = new JButton("Mis seguimientos");
        botonMisSeguimientos.addActionListener(evento -> ejecutarMisSeguimientos());
        JButton botonRevisiones = new JButton("Revisiones programadas");
        botonRevisiones.addActionListener(evento -> ejecutarRevisiones());
        JButton botonDetalle = new JButton("Detalle");
        botonDetalle.addActionListener(evento -> ejecutarDetalle());
        JButton botonPorPaciente = new JButton("Listar por paciente");
        botonPorPaciente.addActionListener(evento -> ejecutarPorPaciente());
        botones.add(botonMisSeguimientos);
        botones.add(botonRevisiones);
        botones.add(botonDetalle);
        botones.add(botonPorPaciente);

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

    private void ejecutarMisSeguimientos() {
        controlador.consultarMisSeguimientos(solicitante);
    }

    private void ejecutarRevisiones() {
        controlador.consultarRevisionesProgramadas(solicitante);
    }

    private void ejecutarDetalle() {
        try {
            controlador.consultarDetalle(solicitante, leerIdentificador(
                    campoSeguimientoId.getText(), "Introduzca un ID de seguimiento válido"));
        } catch (IllegalArgumentException excepcion) {
            mostrarError(excepcion.getMessage());
        }
    }

    private void ejecutarPorPaciente() {
        try {
            controlador.consultarPorPaciente(solicitante, leerIdentificador(
                    campoPacienteId.getText(), "Introduzca un ID de paciente válido"));
        } catch (IllegalArgumentException excepcion) {
            mostrarError(excepcion.getMessage());
        }
    }

    private Long leerIdentificador(String valor, String mensaje) {
        try {
            return Long.valueOf(texto(valor).trim());
        } catch (NumberFormatException excepcion) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private void cargarTabla(List<InformacionSeguimientoDTO> seguimientos) {
        modelo.setRowCount(0);
        seguimientosMostrados.clear();
        if (seguimientos != null) {
            for (InformacionSeguimientoDTO seguimiento : seguimientos) {
                if (seguimiento == null) {
                    continue;
                }
                seguimientosMostrados.add(seguimiento);
                modelo.addRow(new Object[] {
                    seguimiento.getSeguimientoId(),
                    seguimiento.getTipoPruebaNombre(),
                    seguimiento.getFechaPrevista(),
                    seguimiento.getEstado(),
                    seguimiento.getRecomendaciones()
                });
            }
        }
        if (!seguimientosMostrados.isEmpty()) {
            tabla.setRowSelectionInterval(0, 0);
        }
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
    private static final class VistaDiferida implements InformacionSeguimientoView {

        private InformacionSeguimientoView destino;

        private void establecerDestino(InformacionSeguimientoView destino) {
            this.destino = destino;
        }

        @Override
        public void mostrarInformacionSeguimientos(List<InformacionSeguimientoDTO> seguimientos) {
            if (destino != null) {
                destino.mostrarInformacionSeguimientos(seguimientos);
            }
        }

        @Override
        public void mostrarInformacionSeguimiento(InformacionSeguimientoDTO seguimiento) {
            if (destino != null) {
                destino.mostrarInformacionSeguimiento(seguimiento);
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
