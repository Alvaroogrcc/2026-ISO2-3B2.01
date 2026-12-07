package es.sescam.cliente.view.componentes;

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
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import es.sescam.cliente.model.PrioridadSolicitud;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Panel genérico con campos de entrada, botones de operación y área de
 * resultados. No contiene reglas de negocio: solo recoge entradas y delega.
 */
public final class PanelFuncionalidad extends JPanel {

    /**
     * Acción disponible en una pestaña del menú principal.
     */
    public record Accion(String etiqueta, Operacion operacion) {
    }

    /**
     * Operación que recibe el solicitante activo y el panel que la ejecuta.
     */
    @FunctionalInterface
    public interface Operacion {
        void ejecutar(Solicitante solicitante, PanelFuncionalidad panel);
    }

    private static final long serialVersionUID = 1L;

    private final List<JTextField> campos = new ArrayList<>();
    private final JTextArea area = new JTextArea(12, 56);
    private final TablaResultados tabla = new TablaResultados();
    private final JTabbedPane resultados = new JTabbedPane();
    private final Supplier<Solicitante> solicitante;
    private final List<Accion> acciones;

    public PanelFuncionalidad(String descripcion, String[] etiquetas, VistaTexto vista,
                               Supplier<Solicitante> solicitante, List<Accion> acciones) {
        Objects.requireNonNull(vista, "vista").establecerResultados(tabla, area);
        this.solicitante = Objects.requireNonNull(solicitante, "solicitante");
        this.acciones = List.copyOf(acciones);

        setLayout(new BorderLayout(8, 8));
        add(crearPanelEntrada(descripcion, etiquetas), BorderLayout.NORTH);

        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JScrollPane detalle = new JScrollPane(area);
        detalle.setBorder(BorderFactory.createTitledBorder("Detalle"));
        resultados.addTab("Tabla", tabla);
        resultados.addTab("Detalle", detalle);
        add(resultados, BorderLayout.CENTER);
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
            campo.setText(valorPorDefecto(etiqueta));
            campos.add(campo);
            panel.add(new JLabel(etiqueta + ":"), restricciones(fila, 0, GridBagConstraints.LINE_END));
            panel.add(campo, restricciones(fila, 1, GridBagConstraints.LINE_START));
            fila++;
        }
        return panel;
    }

    private static String valorPorDefecto(String etiqueta) {
        String texto = etiqueta.toLowerCase(java.util.Locale.ROOT);
        if (texto.contains("dni")) {
            return "00000001A";
        }
        if (texto.contains("dicom")) {
            return "";
        }
        if (texto.contains("desde") || texto.contains("hasta")) {
            if (texto.contains("(iso)")) {
                return (texto.contains("hasta") ? Instant.now()
                        : Instant.now().minusSeconds(86_400)).toString();
            }
            return (texto.contains("hasta") ? LocalDate.now().plusDays(7)
                    : LocalDate.now().minusDays(7)).toString();
        }
        if (texto.contains("fecha")) {
            return LocalDate.now().plusDays(1).toString();
        }
        if (texto.contains("hora fin")) {
            return "12:00";
        }
        if (texto.contains("hora inicio")) {
            return "09:00";
        }
        if (texto.contains("hora")) {
            return "10:00";
        }
        if (texto.contains("periodicidad")) {
            return "SEMANAL";
        }
        if (texto.contains("prioridad")) {
            return "ORDINARIA";
        }
        if (texto.contains("nuevo estado")) {
            return "PENDIENTE";
        }
        if (texto.equals("rol") || texto.contains("rol ")) {
            return "MEDICO";
        }
        if (texto.contains("puntuación") || texto.contains("puntuacion")) {
            return "5";
        }
        if (texto.contains("número de seguimientos")
                || texto.contains("numero de seguimientos")) {
            return "2";
        }
        if (texto.contains("capacidad")) {
            return "6";
        }
        if (texto.contains("id")) {
            return "1";
        }
        if (texto.contains("categoría") || texto.contains("categoria")) {
            return "Atención";
        }
        if (texto.contains("descripción") || texto.contains("descripcion")) {
            return "Descripción de demostración";
        }
        if (texto.contains("comentario")) {
            return "Comentario de demostración";
        }
        if (texto.contains("motivo")) {
            return "Motivo de demostración";
        }
        return "";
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
        JButton limpiar = new JButton("Limpiar");
        limpiar.addActionListener(evento -> {
            tabla.limpiar();
            area.setText("");
        });
        panel.add(limpiar);
        return panel;
    }

    private void ejecutar(Accion accion) {
        try {
            accion.operacion().ejecutar(solicitante.get(), this);
        } catch (RuntimeException excepcion) {
            area.append("Error: " + excepcion.getMessage() + "\n");
        }
    }

    public String texto(int indice) {
        return campos.get(indice).getText().trim();
    }

    public Long numero(int indice) {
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

    public Long numeroOpcional(int indice) {
        return texto(indice).isEmpty() ? null : numero(indice);
    }

    public Instant instantOpcional(int indice) {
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

    public PrioridadSolicitud prioridad(int indice) {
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

    public LocalDate fecha(int indice) {
        try {
            return LocalDate.parse(texto(indice));
        } catch (DateTimeParseException excepcion) {
            throw new IllegalArgumentException("La fecha debe tener formato yyyy-MM-dd");
        }
    }

    public LocalTime hora(int indice) {
        try {
            return LocalTime.parse(texto(indice));
        } catch (DateTimeParseException excepcion) {
            throw new IllegalArgumentException("La hora debe tener formato HH:mm");
        }
    }
}
