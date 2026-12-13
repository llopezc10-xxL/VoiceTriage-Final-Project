/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package logica.transcripcion;

import java.io.File;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import logica.entradavoz.EntradaVoz;
import org.vosk.LibVosk;
import org.vosk.LogLevel;
import org.vosk.Model;
import org.vosk.Recognizer;

/**
 * Transcripción de voz: convierte el audio recibido de la entrada de voz en
 texto.

 * Es la segunda parte del proceso de reconocimiento de voz. Se separó de la
 entrada de voz (clase EntradaVoz) para que cada una trabaje de forma
 independiente, de modo que ante errores o mejoras en alguna de las dos no
 sea necesario modificar la otra.

 * Responsabilidad: recibir el audio y devolver el texto dictado. Ese texto
 es el que después se usa para llenar el formulario de triaje, que el
 médico revisa antes de confirmar.

 * Tecnología: Vosk offline (vosk-0.3.45.jar + jna-5.13.0.jar en Libraries de NetBeans).
 */
public class TranscripcionVoz {

    /*
     * ======================== RUTA DEL MODELO VOSK ========================
     * Ruta RELATIVA a la carpeta raíz del proyecto (NetBeans ejecuta el programa
     * desde ahí). Debe apuntar a la carpeta descomprimida del modelo, la que
     * contiene las subcarpetas "am", "conf", "graph", etc.:
     *
     *     VoiceTriage-Final-Project/
     *       ├── models/
     *       │     └── vosk-model-small-es-0.42/   <-- aquí
     *       ├── lib/  (vosk-0.3.45.jar, jna-5.13.0.jar)
     *       └── src/
     *
     * Descarga: https://alphacephei.com/vosk/models  (vosk-model-small-es-0.42.zip)
     * Si prefieres otra ubicación, cambia esta constante o usa el constructor
     * TranscripcionVoz(String rutaModelo) con una ruta absoluta, por ejemplo
     * "C:/VoiceTriage/models/vosk-model-small-es-0.42".
     * La carpeta del modelo NO se sube a GitHub (pesa ~40 MB; ver .gitignore).
     * =======================================================================
     */
    public static final String RUTA_MODELO_POR_DEFECTO = "models/vosk-model-small-es-0.42";

    // Vosk responde en JSON, por ejemplo {"text" : "paciente juan perez"} o {"partial" : "paciente"}
    private static final Pattern PATRON_TEXTO = Pattern.compile("\"text\"\\s*:\\s*\"(.*?)\"");
    private static final Pattern PATRON_PARCIAL = Pattern.compile("\"partial\"\\s*:\\s*\"(.*?)\"");

    private final String rutaModelo;
    private Model modelo;            // Pesado: se carga UNA vez y se reutiliza en todos los dictados
    private Recognizer reconocedor;  // Liviano: uno nuevo por cada sesión de dictado

    public TranscripcionVoz() {
        this(RUTA_MODELO_POR_DEFECTO);
    }

    public TranscripcionVoz(String rutaModelo) {
        this.rutaModelo = rutaModelo;
    }

    public boolean isModeloCargado() {
        return modelo != null;
    }

    /**
     * Carga el modelo de Vosk en memoria (tarda unos segundos; llamar desde un hilo secundario).
     * @throws IOException si la carpeta no existe o no es un modelo válido.
     */
    public synchronized void cargarModelo() throws IOException {
        if (modelo != null) {
            return;
        }
        File carpeta = new File(rutaModelo);
        if (!carpeta.isDirectory()) {
            throw new IOException("No se encontró el modelo de Vosk en: " + carpeta.getAbsolutePath()
                    + "\nDescarga vosk-model-small-es-0.42 y descomprímelo en la carpeta models/ del proyecto.");
        }
        try {
            // Reduce los mensajes internos de Vosk en la consola de NetBeans
            LibVosk.setLogLevel(LogLevel.WARNINGS);
            modelo = new Model(carpeta.getAbsolutePath());
        } catch (UnsatisfiedLinkError e) {
            // Pasa cuando falta jna-5.13.0.jar o la librería nativa no corresponde al sistema (32/64 bits)
            throw new IOException("No se pudo cargar la librería nativa de Vosk. Verifica que vosk-0.3.45.jar y "
                    + "jna-5.13.0.jar estén en Libraries y que uses una JDK de 64 bits.", e);
        }
    }

    /** Prepara un reconocedor nuevo para empezar un dictado. */
    public void iniciarSesion() throws IOException {
        if (modelo == null) {
            cargarModelo();
        }
        cerrarReconocedor();
        // La frecuencia DEBE coincidir con la del micrófono (16000 Hz, ver EntradaVoz)
        reconocedor = new Recognizer(modelo, EntradaVoz.FRECUENCIA_MUESTREO);
    }

    /**
     * Envía un bloque de audio a Vosk.
     * @return true si Vosk detectó el final de una frase (hay un segmento listo en obtenerSegmento()).
     */
    public boolean procesarAudio(byte[] audio, int bytesLeidos) {
        return reconocedor != null && reconocedor.acceptWaveForm(audio, bytesLeidos);
    }

    /** Texto definitivo de la última frase completa reconocida. */
    public String obtenerSegmento() {
        return reconocedor == null ? "" : extraer(PATRON_TEXTO, reconocedor.getResult());
    }

    /** Texto provisional de la frase que se está dictando (cambia mientras la persona habla). */
    public String obtenerParcial() {
        return reconocedor == null ? "" : extraer(PATRON_PARCIAL, reconocedor.getPartialResult());
    }

    /** Termina la sesión y devuelve lo que quedaba pendiente por reconocer. */
    public String finalizarSesion() {
        if (reconocedor == null) {
            return "";
        }
        String resto = extraer(PATRON_TEXTO, reconocedor.getFinalResult());
        cerrarReconocedor();
        return resto;
    }

    /** Libera el modelo al cerrar la aplicación. */
    public void cerrar() {
        cerrarReconocedor();
        if (modelo != null) {
            modelo.close();
            modelo = null;
        }
    }

    private void cerrarReconocedor() {
        if (reconocedor != null) {
            reconocedor.close();
            reconocedor = null;
        }
    }

    private static String extraer(Pattern patron, String json) {
        if (json == null) {
            return "";
        }
        Matcher m = patron.matcher(json);
        return m.find() ? m.group(1).trim() : "";
    }
}
