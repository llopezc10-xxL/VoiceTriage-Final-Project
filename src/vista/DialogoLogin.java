/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

/**
 * Ventana de inicio de sesión del personal de salud.
 * Solo muestra los campos y botones; ControladorSesion decide qué hacer con ellos.
 */
public class DialogoLogin extends JDialog {

    private final JTextField txtUsuario = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JLabel lblMensaje = new JLabel(" ");
    private final JButton btnIngresar = new JButton("Iniciar sesión");
    private final JButton btnRegistrar = new JButton("Registrar nuevo profesional");
    private final JButton btnSalir = new JButton("Salir");

    public DialogoLogin(Window propietario) {
        super(propietario, "VoiceTriage – Iniciar sesión", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE); // el controlador decide (cerrar = salir)

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(new Color(13, 71, 161));
        encabezado.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JLabel titulo = new JLabel("VoiceTriage");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        JLabel subtitulo = new JLabel("Ingreso del personal de salud");
        subtitulo.setForeground(new Color(200, 220, 255));
        encabezado.add(titulo, BorderLayout.NORTH);
        encabezado.add(subtitulo, BorderLayout.SOUTH);

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setBorder(BorderFactory.createEmptyBorder(16, 18, 6, 18));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 4, 5, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0;
        campos.add(new JLabel("Usuario"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        campos.add(txtUsuario, c);
        c.gridx = 0; c.gridy = 1; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        campos.add(new JLabel("Contraseña"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        campos.add(txtPassword, c);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        lblMensaje.setForeground(new Color(198, 40, 40));
        campos.add(lblMensaje, c);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 10));
        botones.add(btnRegistrar);
        botones.add(btnSalir);
        botones.add(btnIngresar);
        btnIngresar.setFont(btnIngresar.getFont().deriveFont(Font.BOLD));

        setLayout(new BorderLayout());
        add(encabezado, BorderLayout.NORTH);
        add(campos, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnIngresar); // Enter = Iniciar sesión
        pack();
        setResizable(false);
        setLocationRelativeTo(propietario);
    }

    public String getUsuario() { return txtUsuario.getText().trim(); }
    public char[] getPassword() { return txtPassword.getPassword(); }
    public void setUsuario(String usuario) { txtUsuario.setText(usuario); }

    public void mostrarMensaje(String mensaje, boolean esError) {
        lblMensaje.setForeground(esError ? new Color(198, 40, 40) : new Color(46, 125, 50));
        lblMensaje.setText(mensaje);
        pack();
    }

    public void limpiarPassword() {
        txtPassword.setText("");
        txtPassword.requestFocusInWindow();
    }

    public JButton getBtnIngresar() { return btnIngresar; }
    public JButton getBtnRegistrar() { return btnRegistrar; }
    public JButton getBtnSalir() { return btnSalir; }
}
