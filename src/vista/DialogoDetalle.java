/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import modelo.FormularioTriaje;

/**
 * Ficha completa del paciente seleccionado, incluida la transcripción original del dictado.
 * Reutiliza FormularioTriaje.generarResumenFormulario() para no duplicar el formato.
 */
public class DialogoDetalle extends JDialog {

    public DialogoDetalle(Frame propietario, FormularioTriaje formulario) {
        super(propietario, "Detalle del registro #" + formulario.getIdRegistro(), true);

        JTextArea texto = new JTextArea(formulario.generarResumenFormulario());
        texto.setEditable(false);
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        texto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        texto.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        texto.setCaretPosition(0);

        JButton cerrar = new JButton("Cerrar");
        cerrar.addActionListener(e -> dispose());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.add(cerrar);

        setLayout(new BorderLayout());
        add(new JScrollPane(texto), BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(cerrar);
        setSize(560, 640);
        setLocationRelativeTo(propietario);
    }
}
