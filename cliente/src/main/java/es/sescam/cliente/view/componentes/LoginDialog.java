package es.sescam.cliente.view.componentes;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import es.sescam.cliente.service.auth.Sesion;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.service.http.SesionCliente;

/**
 * Diálogo de acceso previo a la ventana principal.
 * <p>
 * Muestra los tres usuarios de prueba agrupados por rol y valida las
 * credenciales contra el servidor.
 * </p>
 */
public final class LoginDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final String baseUrl;
    private final JTextField campoUsuario = new JTextField(16);
    private final JPasswordField campoPassword = new JPasswordField(16);
    private final JLabel error = new JLabel(" ");
    private Optional<Sesion> sesion = Optional.empty();

    /**
     * Crea el diálogo.
     *
     * @param baseUrl URL base del servidor
     */
    public LoginDialog(String baseUrl) {
        super((java.awt.Frame) null, "SESCAM - Acceso", true);
        this.baseUrl = baseUrl;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        add(contenido(), BorderLayout.CENTER);
        add(botones(), BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    /**
     * Muestra el diálogo y espera a que el usuario entre o salga.
     *
     * @return sesión iniciada, o vacío si se cancela
     */
    public Optional<Sesion> mostrar() {
        setVisible(true);
        return sesion;
    }

    private JPanel contenido() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
        panel.add(formulario());
        panel.add(Box.createVerticalStrut(8));
        panel.add(usuariosDemo());
        return panel;
    }

    private JPanel formulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Credenciales"));
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(3, 4, 3, 4);
        restricciones.anchor = GridBagConstraints.LINE_END;
        restricciones.gridx = 0;
        restricciones.gridy = 0;
        panel.add(new JLabel("Usuario:"), restricciones);
        restricciones.gridy = 1;
        panel.add(new JLabel("Contraseña:"), restricciones);

        restricciones.gridx = 1;
        restricciones.gridy = 0;
        restricciones.anchor = GridBagConstraints.LINE_START;
        panel.add(campoUsuario, restricciones);
        restricciones.gridy = 1;
        panel.add(campoPassword, restricciones);

        error.setForeground(java.awt.Color.RED);
        restricciones.gridx = 0;
        restricciones.gridy = 2;
        restricciones.gridwidth = 2;
        panel.add(error, restricciones);
        return panel;
    }

    private JPanel usuariosDemo() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Usuarios de prueba"));
        panel.add(grupo("Administrador", "admin"));
        panel.add(grupo("Médico", "medico"));
        panel.add(grupo("Paciente", "paciente"));
        return panel;
    }

    private JPanel grupo(String rol, String usuario) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        panel.setBorder(BorderFactory.createTitledBorder(rol));
        JButton boton = new JButton(usuario + " / " + usuario);
        boton.addActionListener(evento -> {
            campoUsuario.setText(usuario);
            campoPassword.setText(usuario);
            error.setText(" ");
        });
        panel.add(boton);
        return panel;
    }

    private JPanel botones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        JButton entrar = new JButton("Entrar");
        entrar.addActionListener(evento -> entrar());
        JButton salir = new JButton("Salir");
        salir.addActionListener(evento -> dispose());
        panel.add(entrar);
        panel.add(salir);
        getRootPane().setDefaultButton(entrar);
        return panel;
    }

    private void entrar() {
        String usuario = campoUsuario.getText().trim();
        String password = new String(campoPassword.getPassword());
        if (usuario.isEmpty() || password.isEmpty()) {
            error.setText("Introduzca usuario y contraseña.");
            return;
        }
        try {
            Optional<Sesion> resultado = new SesionCliente(baseUrl).iniciarSesion(usuario, password);
            if (resultado.isEmpty()) {
                error.setText("Credenciales incorrectas.");
                return;
            }
            this.sesion = resultado;
            dispose();
        } catch (ApiException excepcion) {
            error.setText(excepcion.getMessage());
        }
    }
}
