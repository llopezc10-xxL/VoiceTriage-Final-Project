/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import controlador.ControladorSesion;
import controlador.ControladorTriaje;
import javax.swing.UnsupportedLookAndFeelException;
import logica.GestorArchivos;
import logica.Historial;
import logica.transcripcion.TranscripcionVoz;
import modelo.PersonalSalud;
import vista.VentanaPrincipal;

/**
 * Punto de entrada de VoiceTriage.
 *
 * Configuración en NetBeans (ver README.md):
 *  1. Libraries: agregar lib/vosk-0.3.45.jar y lib/jna-5.13.0.jar
 *  2. Modelo: descomprimir vosk-model-small-es-0.42 en models/
 *  3. Run → Set Main Class: Main
 * Las rutas "models/..." y "data/..." son relativas a la carpeta del proyecto,
 * que es el directorio de trabajo por defecto de NetBeans.
 */
public class Main {

    public static void main(String[] args) {
        // Vosk devuelve el texto en UTF-8; sin esto, en Windows las tildes y la ñ salen mal ("pÃ©rez")
        System.setProperty("jna.encoding", "UTF-8");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException e) {
            // Si falla se usa el aspecto por defecto de Java; no impide ejecutar
        }

        // Toda la interfaz se crea en el hilo de eventos de Swing (EDT)
        SwingUtilities.invokeLater(() -> {
            GestorArchivos gestorArchivos = new GestorArchivos(GestorArchivos.RUTA_HISTORIAL_POR_DEFECTO);
            // 1. Inicio de sesión: sin un profesional válido no se abre el sistema
            ControladorSesion sesion = new ControladorSesion(gestorArchivos);
            PersonalSalud profesional = sesion.iniciarSesion(null);
            if (profesional == null) {
                System.exit(0);
                return;
            }
            // 2. Ventana principal con la sesión de ese profesional
            Historial historial = new Historial(gestorArchivos);
            TranscripcionVoz transcripcion = new TranscripcionVoz(TranscripcionVoz.RUTA_MODELO_POR_DEFECTO);
            VentanaPrincipal ventana = new VentanaPrincipal();
            new ControladorTriaje(ventana, historial, transcripcion, sesion, profesional).iniciar();
        });
    }
}
