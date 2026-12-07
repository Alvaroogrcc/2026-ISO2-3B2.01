package es.sescam.cliente.soporte;


import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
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

import es.sescam.cliente.controller.ListaEsperaController;
import es.sescam.cliente.controller.ListaEsperaControllerImpl;
import es.sescam.cliente.model.ListaEsperaDTO;
import es.sescam.cliente.model.PrioridadSolicitud;
import es.sescam.cliente.service.api.ListaEsperaApiClient;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.view.contratos.ListaEsperaView;

/**
 * Vista de escritorio (Swing) de las listas de espera (CU-15).
 * <p>
 * Permite añadir solicitudes a la lista, reordenarlas, retirarlas, buscar un
 * hueco en la agenda y asignar la siguiente entrada. La vista solo recoge los
 * datos del formulario, invoca al {@link ListaEsperaController} y presenta los
 * resultados; no accede a servicios ni repositorios del servidor.
 * </p>
 */
public class ListaEsperaViewSwing extends JFrame implements ListaEsperaView {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNAS = {
        "ID", "Paciente", "Prueba", "Prioridad", "Fecha de entrada", "Estado"
    };
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    private final ListaEsperaController controlador;
    private final Solicitante solicitante;

    private final JTextField campoSolicitudId = new JTextField(8);
    private final JTextField campoCitaId = new JTextField(8);
    private final JTextField campoDoctorId = new JTextField(8);
    private final JTextField campoFecha = new JTextField(10);
    private final JComboBox<PrioridadSolicitud> comboPrioridad =
            new JComboBox<>(PrioridadSolicitud.values());

    private final DefaultTableModel modeloTabla = new DefaultTableModel(COLUMNAS, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modeloTabla);
    private final JTextArea areaMensajes = new JTextArea(5, 60);
    private final List<ListaEsperaDTO> entradasActuales = new ArrayList<>();

    /**
     * Crea la ventana de gestión de listas de espera.
     *
     * @param controlador controlador de presentación de listas de espera
     * @param solicitante usuario autenticado que realiza las operaciones
     */
    public ListaEsperaViewSwing(ListaEsperaController controlador, Solicitante solicitante) {
        super("Listas de espera - SESCAM");
        this.controlador = Objects.requireNonNull(controlador, "controlador");
        this.solicitante = Objects.requireNonNull(solicitante, "solicitante");
        configurarInterfaz();
    }

    /**
     * Solicita al controlador la carga inicial de la lista de espera.
     */
    public void cargarLista() {
        controlador.listarPendientes(solicitante, null);
    }

    @Override
    public void mostrarListaEspera(List<ListaEsperaDTO> entradas) {
        enHiloDeEventos(() -> {
            entradasActuales.clear();
            modeloTabla.setRowCount(0);
            if (entradas != null) {
                for (ListaEsperaDTO entrada : entradas) {
                    if (entrada == null) {
                        continue;
                    }
                    entradasActuales.add(entrada);
                    modeloTabla.addRow(new Object[] {
                        entrada.getId(),
                        entrada.getPacienteId(),
                        entrada.getTipoPruebaNombre(),
                        entrada.getPrioridad(),
                        formatearFecha(entrada.getFechaEntrada()),
                        entrada.getEstado()
                    });
                }
            }
            areaMensajes.append("Entradas en espera: " + modeloTabla.getRowCount() + ".\n");
        });
    }

    @Override
    public void mostrarEntrada(ListaEsperaDTO entrada) {
        enHiloDeEventos(() -> {
            if (entrada == null) {
                areaMensajes.append("Sin entrada que mostrar.\n");
                return;
            }
            areaMensajes.append("Entrada #" + entrada.getId() + " paciente="
                    + entrada.getPacienteId() + " prueba=" + texto(entrada.getTipoPruebaNombre())
                    + " prioridad=" + entrada.getPrioridad() + " estado="
                    + texto(entrada.getEstado()) + ".\n");
        });
    }

    @Override
    public void mostrarHueco(Optional<LocalTime> hueco) {
        enHiloDeEventos(() -> areaMensajes.append(hueco != null && hueco.isPresent()
                ? "Hueco disponible: " + hueco.orElseThrow() + ".\n"
                : "No hay hueco disponible.\n"));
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
     * Arranca la vista con un cliente de API local y un solicitante administrativo
     * de ejemplo.
     *
     * @param args argumentos de línea de comandos (no se utilizan)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ListaEsperaApiClient api = new ListaEsperaApiClientDemo("http://localhost");
            VistaDiferida vistaDiferida = new VistaDiferida();
            ListaEsperaController controlador = new ListaEsperaControllerImpl(api, vistaDiferida);
            Solicitante administrativo = new Solicitante("00000000T", RolSolicitante.ADMINISTRADOR);
            ListaEsperaViewSwing ventana = new ListaEsperaViewSwing(controlador, administrativo);
            vistaDiferida.establecerDestino(ventana);
            ventana.setVisible(true);
            ventana.cargarLista();
        });
    }

    private void configurarInterfaz() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(crearPanelFormulario(), BorderLayout.NORTH);
        add(crearPanelTabla(), BorderLayout.CENTER);
        add(crearPanelMensajes(), BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Entrada de lista de espera"));
        int fila = 0;
        agregarCampo(panel, "ID solicitud:", campoSolicitudId, fila++);
        agregarCampo(panel, "ID cita:", campoCitaId, fila++);
        agregarCampo(panel, "ID doctor:", campoDoctorId, fila++);
        agregarCampo(panel, "Fecha (yyyy-MM-dd):", campoFecha, fila++);
        agregarCampo(panel, "Prioridad:", comboPrioridad, fila++);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        JButton botonAgregar = new JButton("Añadir");
        botonAgregar.addActionListener(evento -> accionAgregar());
        botones.add(botonAgregar);

        JButton botonReordenar = new JButton("Reordenar");
        botonReordenar.addActionListener(evento -> accionReordenar());
        botones.add(botonReordenar);

        JButton botonRetirar = new JButton("Retirar");
        botonRetirar.addActionListener(evento -> accionRetirar());
        botones.add(botonRetirar);

        JButton botonBuscarHueco = new JButton("Buscar hueco");
        botonBuscarHueco.addActionListener(evento -> accionBuscarHueco());
        botones.add(botonBuscarHueco);

        JButton botonAsignar = new JButton("Asignar siguiente");
        botonAsignar.addActionListener(evento -> accionAsignarSiguiente());
        botones.add(botonAsignar);

        GridBagConstraints restriccionesBotones = new GridBagConstraints();
        restriccionesBotones.gridx = 0;
        restriccionesBotones.gridy = fila;
        restriccionesBotones.gridwidth = 2;
        restriccionesBotones.fill = GridBagConstraints.HORIZONTAL;
        restriccionesBotones.insets = new Insets(8, 4, 4, 4);
        panel.add(botones, restriccionesBotones);
        return panel;
    }

    private void agregarCampo(JPanel panel, String etiqueta, Component componente, int fila) {
        GridBagConstraints restriccionesEtiqueta = new GridBagConstraints();
        restriccionesEtiqueta.gridx = 0;
        restriccionesEtiqueta.gridy = fila;
        restriccionesEtiqueta.anchor = GridBagConstraints.LINE_END;
        restriccionesEtiqueta.insets = new Insets(2, 4, 2, 4);
        panel.add(new JLabel(etiqueta), restriccionesEtiqueta);

        GridBagConstraints restriccionesComponente = new GridBagConstraints();
        restriccionesComponente.gridx = 1;
        restriccionesComponente.gridy = fila;
        restriccionesComponente.weightx = 1.0;
        restriccionesComponente.fill = GridBagConstraints.HORIZONTAL;
        restriccionesComponente.insets = new Insets(2, 4, 2, 4);
        panel.add(componente, restriccionesComponente);
    }

    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Lista de espera"));
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    private JScrollPane crearPanelMensajes() {
        areaMensajes.setEditable(false);
        areaMensajes.setLineWrap(true);
        areaMensajes.setWrapStyleWord(true);
        JScrollPane desplazamiento = new JScrollPane(areaMensajes);
        desplazamiento.setBorder(BorderFactory.createTitledBorder("Mensajes"));
        return desplazamiento;
    }

    private void accionAgregar() {
        ejecutar(() -> {
            controlador.agregar(solicitante, leerIdentificador(campoSolicitudId,
                    "Introduzca un ID de solicitud válido"),
                    leerIdentificador(campoCitaId, "Introduzca un ID de cita válido"),
                    prioridadSeleccionada());
            cargarLista();
        });
    }

    private void accionReordenar() {
        ejecutar(() -> {
            ListaEsperaDTO entrada = entradaSeleccionada();
            controlador.reordenar(solicitante, entrada.getId(), prioridadSeleccionada());
            cargarLista();
        });
    }

    private void accionRetirar() {
        ejecutar(() -> {
            ListaEsperaDTO entrada = entradaSeleccionada();
            controlador.retirar(solicitante, entrada.getId());
            cargarLista();
        });
    }

    private void accionBuscarHueco() {
        ejecutar(() -> controlador.buscarHueco(solicitante,
                leerIdentificador(campoDoctorId, "Introduzca un ID de doctor válido"),
                leerFecha()));
    }

    private void accionAsignarSiguiente() {
        ejecutar(() -> {
            ListaEsperaDTO entrada = entradaSeleccionada();
            if (entrada.getTipoPruebaId() == null) {
                throw new IllegalArgumentException("La entrada no tiene tipo de prueba");
            }
            controlador.asignarSiguiente(solicitante, entrada.getTipoPruebaId(),
                    leerIdentificador(campoDoctorId, "Introduzca un ID de doctor válido"),
                    leerFecha());
            cargarLista();
        });
    }

    private void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (IllegalArgumentException excepcion) {
            mostrarError(excepcion.getMessage());
        }
    }

    private ListaEsperaDTO entradaSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            throw new IllegalArgumentException("Seleccione una entrada de la lista");
        }
        Object valor = modeloTabla.getValueAt(fila, 0);
        if (!(valor instanceof Number numero)) {
            throw new IllegalArgumentException("La entrada seleccionada no es válida");
        }
        Long id = numero.longValue();
        for (ListaEsperaDTO entrada : entradasActuales) {
            if (id.equals(entrada.getId())) {
                return entrada;
            }
        }
        throw new IllegalArgumentException("La entrada seleccionada no está disponible");
    }

    private PrioridadSolicitud prioridadSeleccionada() {
        PrioridadSolicitud prioridad = (PrioridadSolicitud) comboPrioridad.getSelectedItem();
        if (prioridad == null) {
            throw new IllegalArgumentException("Seleccione una prioridad");
        }
        return prioridad;
    }

    private Long leerIdentificador(JTextField campo, String mensaje) {
        try {
            return Long.valueOf(campo.getText().trim());
        } catch (NumberFormatException excepcion) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private LocalDate leerFecha() {
        try {
            return LocalDate.parse(campoFecha.getText().trim());
        } catch (DateTimeParseException excepcion) {
            throw new IllegalArgumentException("La fecha debe tener formato yyyy-MM-dd");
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
     * Vista intermedia que permite construir el controlador antes que la ventana,
     * evitando una dependencia circular en el arranque de la aplicación.
     */
    private static final class VistaDiferida implements ListaEsperaView {

        private ListaEsperaView destino;

        private void establecerDestino(ListaEsperaView destino) {
            this.destino = destino;
        }

        @Override
        public void mostrarListaEspera(List<ListaEsperaDTO> entradas) {
            if (destino != null) {
                destino.mostrarListaEspera(entradas);
            }
        }

        @Override
        public void mostrarEntrada(ListaEsperaDTO entrada) {
            if (destino != null) {
                destino.mostrarEntrada(entrada);
            }
        }

        @Override
        public void mostrarHueco(Optional<LocalTime> hueco) {
            if (destino != null) {
                destino.mostrarHueco(hueco);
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
