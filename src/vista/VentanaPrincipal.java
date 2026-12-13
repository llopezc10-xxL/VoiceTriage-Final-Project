/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;

/**
 * Ventana principal de VoiceTriage: formulario de triaje a la izquierda y, a la derecha,
 * las pestañas "Mis pacientes" y "Todos los pacientes (por doctor)".
 * En el encabezado se ve el profesional con la sesión abierta y el botón Cerrar sesión.
 */
public class VentanaPrincipal extends JFrame {

    private final PanelFormulario panelFormulario = new PanelFormulario();
    private final PanelHistorial panelHistorial = new PanelHistorial();
    private final PanelTodosPacientes panelTodos = new PanelTodosPacientes();
    private final JLabel lblSesion = new JLabel(" ");
    private final JButton btnCerrarSesion = new JButton("Cerrar sesión");

    public VentanaPrincipal() {
        super("VoiceTriage – Triaje por voz");
        // El cierre lo controla ControladorTriaje (detiene el micrófono y libera Vosk antes de salir)
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(new Color(13, 71, 161));
        encabezado.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel titulo = new JLabel("VoiceTriage");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        JLabel subtitulo = new JLabel("   Formulario de triaje por reconocimiento de voz offline");
        subtitulo.setForeground(new Color(200, 220, 255));
        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        izquierda.setOpaque(false);
        izquierda.add(titulo);
        izquierda.add(subtitulo);
        // Sesión abierta: quién está registrando + botón para cambiar de profesional
        lblSesion.setForeground(Color.WHITE);
        lblSesion.setFont(lblSesion.getFont().deriveFont(Font.BOLD));
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        derecha.setOpaque(false);
        derecha.add(lblSesion);
        derecha.add(btnCerrarSesion);
        encabezado.add(izquierda, BorderLayout.WEST);
        encabezado.add(derecha, BorderLayout.EAST);

        JScrollPane desplazamiento = new JScrollPane(panelFormulario);
        desplazamiento.setBorder(null);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(16);
        desplazamiento.setMinimumSize(new Dimension(520, 300));

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Mis pacientes", panelHistorial);
        pestanas.addTab("Todos los pacientes (por doctor)", panelTodos);

        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, desplazamiento, pestanas);
        division.setResizeWeight(0.42);
        division.setDividerLocation(560);
        division.setBorder(null);

        setLayout(new BorderLayout());
        add(encabezado, BorderLayout.NORTH);
        add(division, BorderLayout.CENTER);
        setSize(1360, 820);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
    }

    public PanelFormulario getPanelFormulario() {
        return panelFormulario;
    }

    public PanelHistorial getPanelHistorial() {
        return panelHistorial;
    }

    public PanelTodosPacientes getPanelTodos() {
        return panelTodos;
    }

    public JButton getBtnCerrarSesion() {
        return btnCerrarSesion;
    }

    /** Muestra en el encabezado quién tiene la sesión abierta. */
    public void mostrarSesion(String texto) {
        lblSesion.setText(texto);
    }
}
