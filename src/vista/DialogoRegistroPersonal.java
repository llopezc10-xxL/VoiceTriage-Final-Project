/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Formulario para registrar a un profesional de salud (médico, enfermero, auxiliar).
 * Entrega los datos como texto; ControladorSesion los valida y crea el PersonalSalud.
 */
public class DialogoRegistroPersonal extends JDialog {

    private final JTextField txtNombre = new JTextField(22);
    private final JTextField txtDocumento = new JTextField(22);
    private final JTextField txtEdad = new JTextField(5);
    private final JTextField txtEspecialidad = new JTextField(22);
    private final JComboBox<String> cmbCargo = new JComboBox<>(
            new String[]{"Médico(a)", "Enfermero(a)", "Auxiliar de enfermería"});
    private final JTextField txtRegistro = new JTextField(22);
    private final JTextField txtUsuario = new JTextField(22);
    private final JPasswordField txtPassword = new JPasswordField(22);
    private final JPasswordField txtConfirmar = new JPasswordField(22);
    private final JButton btnGuardar = new JButton("Registrar");
    private final JButton btnCancelar = new JButton("Cancelar");

    public DialogoRegistroPersonal(Window propietario) {
        super(propietario, "Registrar profesional de salud", ModalityType.APPLICATION_MODAL);
        cmbCargo.setEditable(true); // permite escribir otro cargo

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setBorder(BorderFactory.createEmptyBorder(14, 16, 6, 16));
        int fila = 0;
        fila = agregar(campos, fila, "Nombre completo *", txtNombre);
        fila = agregar(campos, fila, "Documento *", txtDocumento);
        fila = agregar(campos, fila, "Edad *", txtEdad);
        fila = agregar(campos, fila, "Cargo *", cmbCargo);
        fila = agregar(campos, fila, "Especialidad *", txtEspecialidad);
        fila = agregar(campos, fila, "Registro profesional *", txtRegistro);
        fila = agregar(campos, fila, "Usuario *", txtUsuario);
        fila = agregar(campos, fila, "Contraseña * (mín. 4)", txtPassword);
        agregar(campos, fila, "Confirmar contraseña *", txtConfirmar);
        txtEspecialidad.setToolTipText("Ejemplo: Medicina General, Urgencias, Pediatría");

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 10));
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        btnCancelar.addActionListener(e -> dispose());

        setLayout(new BorderLayout());
        add(campos, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnGuardar);
        pack();
        setResizable(false);
        setLocationRelativeTo(propietario);
    }

    private static int agregar(JPanel panel, int fila, String etiqueta, JComponent campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridy = fila;
        c.gridx = 0;
        panel.add(new JLabel(etiqueta), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        panel.add(campo, c);
        return fila + 1;
    }

    public String getNombre() { return txtNombre.getText().trim(); }
    public String getDocumento() { return txtDocumento.getText().trim(); }
    public String getEdad() { return txtEdad.getText().trim(); }
    public String getEspecialidad() { return txtEspecialidad.getText().trim(); }
    public String getCargo() { return String.valueOf(cmbCargo.getSelectedItem()).trim(); }
    public String getRegistro() { return txtRegistro.getText().trim(); }
    public String getUsuario() { return txtUsuario.getText().trim(); }
    public char[] getPassword() { return txtPassword.getPassword(); }
    public char[] getConfirmacion() { return txtConfirmar.getPassword(); }

    public JButton getBtnGuardar() { return btnGuardar; }
}
