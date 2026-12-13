/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package logica.entradavoz;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.TargetDataLine;

/**
 * Entrada de voz: captura el audio que dicta el personal de salud.

 * Con base en investigaciones y consultas previas sobre programas de entrada
 de voz, se encontró que la mayoría se desarrollan en Python, Java o
 JavaScript, por ser los lenguajes con mejor rendimiento y más soporte para
 esta tarea. Por eso se planteó realizar el reconocimiento de voz en dos
 partes independientes: la entrada de voz (esta clase) y la transcripción de
 voz (clase TranscripcionVoz).

 * Responsabilidad: obtener el audio del micrófono y entregarlo, sin interpretar
 su contenido. No sabe nada de pacientes ni de triaje.

 * Separar ambas partes permite que cada una trabaje de forma independiente: si
 hay errores o mejoras en la captura del audio, se corrige o se cambia esta
 clase sin tocar la transcripción, lo que hace el código más práctico de
 mantener.

 * Tecnología: captura nativa de Java (javax.sound.sampled), sin librerías externas.
 */
public class EntradaVoz {

    /*
     * ======================= FORMATO DE AUDIO (CRÍTICO) =======================
     * Vosk y el modelo "vosk-model-small-es-0.42" esperan audio PCM con:
     *   - 16000 Hz de frecuencia de muestreo
     *   - 16 bits por muestra
     *   - 1 canal (mono)
     *   - con signo (signed) y little-endian (bigEndian = false)
     * Si se cambia cualquiera de estos valores, Vosk devuelve texto vacío o
     * basura. La misma frecuencia (FRECUENCIA_MUESTREO) se le pasa al
     * Recognizer en TranscripcionVoz, por eso es una constante pública.
     * ==========================================================================
     */
    public static final float FRECUENCIA_MUESTREO = 16000f;
    private static final int BITS_POR_MUESTRA = 16;
    private static final int CANALES = 1;
    private static final boolean CON_SIGNO = true;
    private static final boolean BIG_ENDIAN = false;

    // 4096 bytes = 2048 muestras ≈ 128 ms de audio por lectura: buena respuesta sin saturar a Vosk
    public static final int TAMANO_BUFFER = 4096;

    private TargetDataLine microfono;

    /** Formato PCM 16 kHz, 16 bits, mono, little-endian que exige Vosk. */
    public static AudioFormat obtenerFormato() {
        return new AudioFormat(FRECUENCIA_MUESTREO, BITS_POR_MUESTRA, CANALES, CON_SIGNO, BIG_ENDIAN);
    }

    /** Indica si el sistema tiene un micrófono que soporte el formato requerido. */
    public static boolean microfonoDisponible() {
        DataLine.Info info = new DataLine.Info(TargetDataLine.class, obtenerFormato());
        return AudioSystem.isLineSupported(info);
    }

    /**
     * Abre el micrófono y empieza a capturar.
     * @throws LineUnavailableException si no hay micrófono, está ocupado por otro programa
     *         o el sistema operativo no dio permiso de acceso.
     */
    public void abrir() throws LineUnavailableException {
        AudioFormat formato = obtenerFormato();
        DataLine.Info info = new DataLine.Info(TargetDataLine.class, formato);
        if (!AudioSystem.isLineSupported(info)) {
            throw new LineUnavailableException(
                    "No se encontró un micrófono compatible con PCM 16000 Hz, 16 bits, mono.");
        }
        microfono = (TargetDataLine) AudioSystem.getLine(info);
        microfono.open(formato, TAMANO_BUFFER * 4);
        microfono.start();
    }

    /**
     * Lee el siguiente bloque de audio. Se bloquea hasta llenar el buffer
     * (por eso SIEMPRE debe llamarse desde un hilo secundario, nunca desde la interfaz).
     * @return cantidad de bytes leídos (0 o negativo si el micrófono se cerró)
     */
    public int leer(byte[] buffer) {
        if (microfono == null) {
            return -1;
        }
        return microfono.read(buffer, 0, buffer.length);
    }

    public boolean isAbierta() {
        return microfono != null && microfono.isOpen();
    }

    /** Detiene y libera el micrófono para que otros programas puedan usarlo. */
    public void cerrar() {
        if (microfono != null) {
            microfono.stop();
            microfono.flush();
            microfono.close();
            microfono = null;
        }
    }
}
