/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package logica.analisis;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import modelo.NivelTriaje;

/**
 * Sugiere un nivel de triaje (I Rojo a V Azul) a partir de los signos vitales
 * y de palabras clave de alerta presentes en el dictado.
 *
 * IMPORTANTE: es una SUGERENCIA de apoyo. El nivel final lo decide el
 * profesional de salud, que puede cambiarlo en el formulario antes de guardar.
 * Los criterios están inspirados en la Resolución 5596 de 2015 (Colombia) y en
 * los rangos que ya usa la clase SignosVitales; deben validarse con el equipo clínico.
 *
 * Regla: se evalúan todos los criterios y gana el nivel MÁS urgente encontrado.
 * Las palabras clave precedidas de una negación ("no", "niega", "sin") se ignoran,
 * por ejemplo "niega dolor torácico".
 */
public class ClasificadorTriaje {

    /** Nivel sugerido y las razones que lo justifican (se muestran en pantalla). */
    public static class Resultado {
        private final NivelTriaje nivel;
        private final List<String> razones;

        Resultado(NivelTriaje nivel, List<String> razones) {
            this.nivel = nivel;
            this.razones = Collections.unmodifiableList(razones);
        }

        public NivelTriaje getNivel() { return nivel; }
        public List<String> getRazones() { return razones; }
    }

    // Palabras clave por nivel (se buscan en el texto sin tildes)
    private static final String[] ALERTAS_I = {
        "paro", "no respira", "sin pulso", "inconsciente", "inconsciencia", "no responde", "convulsion",
        "convulsionando", "apnea", "hemorragia masiva", "politraumatismo", "shock"};
    private static final String[] ALERTAS_II = {
        "dolor toracico", "dolor en el pecho", "dificultad respiratoria", "dificultad para respirar",
        "falta de aire", "disnea", "hemorragia", "sangrado abundante", "trauma craneoencefalico", "desmayo",
        "sincope", "perdida de conciencia", "perdida de fuerza", "convulsiono", "intento suicida",
        "ideacion suicida", "quemadura extensa", "fractura expuesta", "reaccion alergica", "anafilaxia"};
    private static final String[] ALERTAS_III = {
        "dolor abdominal", "agudo", "vomito", "vomitos", "fiebre", "fractura", "deshidratacion", "diarrea",
        "sangrado", "trauma", "herida profunda", "dolor intenso", "cefalea intensa", "embarazo"};
    private static final String[] ALERTAS_IV = {
        "tos", "dolor de garganta", "gripa", "gripe", "esguince", "herida", "cefalea", "dolor de cabeza",
        "malestar", "dolor leve", "mareo", "brote", "picadura"};

    private static final Pattern NEGACION = Pattern.compile("\\b(?:no|niega|sin)\\s+(?:\\w+\\s+){0,2}$");

    /** Clasifica usando los datos extraídos (o los que el profesional corrigió en el formulario). */
    public Resultado clasificar(DatosExtraidos datos) {
        int nivel = 5;
        List<String> razones = new ArrayList<>();

        nivel = evaluarSignos(datos, nivel, razones);

        String texto = ConversorNumeros.sinTildes(
                (datos.getTextoNormalizado() + " " + (datos.getMotivoConsulta() == null ? "" : datos.getMotivoConsulta()))
                        .toLowerCase());
        nivel = evaluarPalabras(texto, ALERTAS_I, 1, nivel, razones);
        nivel = evaluarPalabras(texto, ALERTAS_II, 2, nivel, razones);
        nivel = evaluarPalabras(texto, ALERTAS_III, 3, nivel, razones);
        nivel = evaluarPalabras(texto, ALERTAS_IV, 4, nivel, razones);

        if (razones.isEmpty()) {
            razones.add("Sin signos de alarma detectados");
        }
        return new Resultado(NivelTriaje.desdeNumero(nivel), razones);
    }

    private int evaluarSignos(DatosExtraidos d, int nivel, List<String> razones) {
        Integer sat = d.getSaturacionOxigeno();
        if (sat != null) {
            if (sat < 85) nivel = marcar(1, "SpO2 " + sat + "% (< 85%)", nivel, razones);
            else if (sat < 90) nivel = marcar(2, "SpO2 " + sat + "% (85-89%)", nivel, razones);
            else if (sat <= 92) nivel = marcar(3, "SpO2 " + sat + "% (90-92%)", nivel, razones);
        }
        Integer fc = d.getFrecuenciaCardiaca();
        if (fc != null) {
            if (fc < 40 || fc > 150) nivel = marcar(1, "FC " + fc + " lpm (crítica)", nivel, razones);
            else if (fc < 50 || fc >= 130) nivel = marcar(2, "FC " + fc + " lpm", nivel, razones);
            else if (fc < 60 || fc > 100) nivel = marcar(3, "FC " + fc + " lpm", nivel, razones);
        }
        Integer pas = d.getPresionSistolica();
        Integer pad = d.getPresionDiastolica();
        if (pas != null) {
            if (pas < 70) nivel = marcar(1, "PAS " + pas + " mmHg (< 70)", nivel, razones);
            else if (pas < 90 || pas >= 180) nivel = marcar(2, "PAS " + pas + " mmHg", nivel, razones);
            else if (pas >= 160) nivel = marcar(3, "PAS " + pas + " mmHg", nivel, razones);
        }
        if (pad != null) {
            if (pad >= 120) nivel = marcar(2, "PAD " + pad + " mmHg (>= 120)", nivel, razones);
            else if (pad >= 100) nivel = marcar(3, "PAD " + pad + " mmHg", nivel, razones);
        }
        Double t = d.getTemperatura();
        if (t != null) {
            if (t >= 40.0 || t < 35.0) nivel = marcar(2, "Temperatura " + t + " °C", nivel, razones);
            else if (t >= 38.5) nivel = marcar(3, "Temperatura " + t + " °C", nivel, razones);
            else if (t > 37.5) nivel = marcar(4, "Temperatura " + t + " °C", nivel, razones);
        }
        Integer dolor = d.getEscalaDolor();
        if (dolor != null) {
            if (dolor >= 8) nivel = marcar(2, "Dolor " + dolor + "/10", nivel, razones);
            else if (dolor >= 5) nivel = marcar(3, "Dolor " + dolor + "/10", nivel, razones);
            else if (dolor >= 1) nivel = marcar(4, "Dolor " + dolor + "/10", nivel, razones);
        }
        return nivel;
    }

    private int evaluarPalabras(String texto, String[] palabras, int nivelPalabra, int nivel, List<String> razones) {
        for (String palabra : palabras) {
            Matcher m = Pattern.compile("\\b" + Pattern.quote(palabra) + "\\b").matcher(texto);
            while (m.find()) {
                String antes = texto.substring(Math.max(0, m.start() - 30), m.start());
                if (!NEGACION.matcher(antes).find()) {
                    nivel = marcar(nivelPalabra, "\"" + palabra + "\"", nivel, razones);
                    break;
                }
            }
        }
        return nivel;
    }

    private int marcar(int nivelCriterio, String razon, int nivelActual, List<String> razones) {
        razones.add(razon + " → Triaje " + NivelTriaje.desdeNumero(nivelCriterio).name());
        return Math.min(nivelActual, nivelCriterio);
    }
}
