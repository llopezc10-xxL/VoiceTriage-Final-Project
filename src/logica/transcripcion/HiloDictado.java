/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package logica.transcripcion;

import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.SwingWorker;

import logica.entradavoz.EntradaVoz;

/**
 * Hilo secundario que une EntradaVoz (micrófono) con TranscripcionVoz (Vosk).
 *
 * Por qué un SwingWorker: leer el micrófono se bloquea mientras la persona habla.
 * Si eso se hiciera en el hilo de la interfaz (EDT), la ventana se congelaría.
 * Aquí doInBackground() corre en segundo plano y los avances se envían a la
 * interfaz con publish()/process(), que Swing ejecuta de forma segura en el EDT.
 *
 * Uso: new HiloDictado(entrada, transcripcion, oyente).execute();  ...  detener();
 */
public class HiloDictado extends SwingWorker<String, HiloDictado.Avance> {

    /** Lo que la interfaz necesita saber del dictado. Todos los métodos se llaman en el EDT. */
    public interface OyenteDictado {
        void estadoCambiado(String estado);
        void textoParcial(String textoAcumulado);
        void dictadoFinalizado(String textoCompleto);
        void errorDictado(String mensaje);
    }

    /** Mensaje intermedio enviado del hilo secundario a la interfaz. */
    static class Avance {
        final boolean esEstado;
        final String texto;

        Avance(boolean esEstado, String texto) {
            this.esEstado = esEstado;
            this.texto = texto;
        }
    }

    public static final String ESTADO_CARGANDO = "Cargando modelo de voz...";
    public static final String ESTADO_ESCUCHANDO = "Escuchando...";
    public static final String ESTADO_PROCESANDO = "Procesando...";

    private final EntradaVoz entradaVoz;
    private final TranscripcionVoz transcripcion;
    private final OyenteDictado oyente;
    private volatile boolean detenido = false;

    public HiloDictado(EntradaVoz entradaVoz, TranscripcionVoz transcripcion, OyenteDictado oyente) {
        this.entradaVoz = entradaVoz;
        this.transcripcion = transcripcion;
        this.oyente = oyente;
    }

    /** Pide terminar el dictado; el hilo procesa lo pendiente y finaliza. */
    public void detener() {
        detenido = true;
    }

    @Override
    protected String doInBackground() throws Exception {
        StringBuilder textoCompleto = new StringBuilder();
        try {
            if (!transcripcion.isModeloCargado()) {
                publish(new Avance(true, ESTADO_CARGANDO));
                transcripcion.cargarModelo();
            }
            transcripcion.iniciarSesion();
            entradaVoz.abrir();
            publish(new Avance(true, ESTADO_ESCUCHANDO));

            byte[] buffer = new byte[EntradaVoz.TAMANO_BUFFER];
            String ultimoParcial = "";
            while (!detenido && !isCancelled()) {
                int leidos = entradaVoz.leer(buffer);
                if (leidos <= 0) {
                    continue;
                }
                if (transcripcion.procesarAudio(buffer, leidos)) {
                    // Vosk cerró una frase: se agrega al texto definitivo
                    agregar(textoCompleto, transcripcion.obtenerSegmento());
                    ultimoParcial = "";
                    publish(new Avance(false, textoCompleto.toString()));
                } else {
                    String parcial = transcripcion.obtenerParcial();
                    if (!parcial.equals(ultimoParcial)) {
                        ultimoParcial = parcial;
                        publish(new Avance(false, unir(textoCompleto.toString(), parcial)));
                    }
                }
            }
            publish(new Avance(true, ESTADO_PROCESANDO));
        } finally {
            // Siempre se libera el micrófono, incluso si hubo un error
            entradaVoz.cerrar();
            agregar(textoCompleto, transcripcion.finalizarSesion());
        }
        return textoCompleto.toString();
    }

    @Override
    protected void process(List<Avance> avances) {
        // Se ejecuta en el EDT: aquí sí se puede tocar la interfaz
        for (Avance avance : avances) {
            if (avance.esEstado) {
                oyente.estadoCambiado(avance.texto);
            } else {
                oyente.textoParcial(avance.texto);
            }
        }
    }

    @Override
    protected void done() {
        try {
            oyente.dictadoFinalizado(get());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            oyente.errorDictado("El dictado fue interrumpido.");
        } catch (ExecutionException e) {
            Throwable causa = e.getCause() != null ? e.getCause() : e;
            oyente.errorDictado(causa.getMessage() != null ? causa.getMessage() : causa.toString());
        } catch (java.util.concurrent.CancellationException e) {
            oyente.errorDictado("El dictado fue cancelado.");
        }
    }

    private static void agregar(StringBuilder destino, String segmento) {
        if (segmento != null && !segmento.isEmpty()) {
            if (destino.length() > 0) {
                destino.append(' ');
            }
            destino.append(segmento);
        }
    }

    private static String unir(String a, String b) {
        if (a.isEmpty()) return b;
        if (b.isEmpty()) return a;
        return a + " " + b;
    }
}
