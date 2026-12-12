package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.WindowConstants;

/**
 * Ventana principal de VoiceTriage: formulario de triaje a la izquierda e
 * historial de pacientes a la derecha.
 */
public class VentanaPrincipal extends JFrame {

    private final PanelFormulario panelFormulario = new PanelFormulario();
    private final PanelHistorial panelHistorial = new PanelHistorial();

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
        JLabel subtitulo = new JLabel("Formulario de triaje por reconocimiento de voz offline");
        subtitulo.setForeground(new Color(200, 220, 255));
        encabezado.add(titulo, BorderLayout.WEST);
        encabezado.add(subtitulo, BorderLayout.EAST);

        JScrollPane desplazamiento = new JScrollPane(panelFormulario);
        desplazamiento.setBorder(null);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(16);
        desplazamiento.setMinimumSize(new Dimension(520, 300));

        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, desplazamiento, panelHistorial);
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
}
