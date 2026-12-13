/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package vista;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import modelo.EstadoAtencion;
import modelo.NivelTriaje;

/**
 * Pinta las celdas de la tabla del historial: el nivel de triaje con su color
 * (I Rojo ... V Azul) y el estado de atención (Pendiente en ámbar, Atendido en verde).
 * Aquí vive la traducción "nombre de color -> Color real", para no acoplar el modelo a Swing.
 */
public class RenderizadorTriaje extends DefaultTableCellRenderer {

    public static final Color ROJO = new Color(198, 40, 40);
    public static final Color NARANJA = new Color(239, 108, 0);
    public static final Color AMARILLO = new Color(251, 192, 45);
    public static final Color VERDE = new Color(46, 125, 50);
    public static final Color AZUL = new Color(21, 101, 192);

    private static final Color PENDIENTE = new Color(176, 96, 0);
    private static final Color ATENDIDO = new Color(46, 125, 50);

    /** Color de fondo de cada nivel de triaje. */
    public static Color colorDeNivel(NivelTriaje nivel) {
        if (nivel == null) {
            return Color.LIGHT_GRAY;
        }
        switch (nivel) {
            case I: return ROJO;
            case II: return NARANJA;
            case III: return AMARILLO;
            case IV: return VERDE;
            default: return AZUL;
        }
    }

    /** Texto legible sobre el color del nivel (negro sobre amarillo, blanco en los demás). */
    public static Color textoSobreNivel(NivelTriaje nivel) {
        return nivel == NivelTriaje.III ? Color.BLACK : Color.WHITE;
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
            boolean foco, int fila, int columna) {
        super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
        setHorizontalAlignment(SwingConstants.LEFT);
        setFont(tabla.getFont());
        if (!seleccionada) {
            setBackground(fila % 2 == 0 ? Color.WHITE : new Color(245, 247, 250));
            setForeground(Color.DARK_GRAY);
        }

        if (valor instanceof NivelTriaje) {
            NivelTriaje nivel = (NivelTriaje) valor;
            setText("  " + nivel);
            setFont(getFont().deriveFont(Font.BOLD));
            setBackground(colorDeNivel(nivel));
            setForeground(textoSobreNivel(nivel));
        } else if (valor instanceof EstadoAtencion) {
            EstadoAtencion estado = (EstadoAtencion) valor;
            setText((estado == EstadoAtencion.ATENDIDO ? "✔ " : "● ") + estado);
            setFont(getFont().deriveFont(Font.BOLD));
            if (!seleccionada) {
                setForeground(estado == EstadoAtencion.ATENDIDO ? ATENDIDO : PENDIENTE);
            }
        } else if (valor instanceof Integer) {
            setHorizontalAlignment(SwingConstants.CENTER);
        }
        return this;
    }
}
