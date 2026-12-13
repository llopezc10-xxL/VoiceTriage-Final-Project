/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package logica.analisis;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Analizador (extractor de entidades) del dictado clínico.
 *
 * Recibe el texto transcrito por Vosk y, mediante palabras clave y expresiones
 * regulares, identifica los datos del formulario de triaje:
 * nombre, edad, documento, sexo, EPS, signos vitales, escala de dolor y motivo de consulta.
 *
 * Funcionamiento:
 *  1. ConversorNumeros pasa el texto a minúsculas y los números en palabras a cifras.
 *  2. Se genera una copia sin tildes (misma longitud) para que las búsquedas no
 *     fallen por "presión"/"presion" o "cardíaca"/"cardiaca".
 *  3. Los nombres y el motivo se recortan del texto CON tildes usando las mismas posiciones.
 *
 * Ejemplo de dictado:
 *   "paciente juan pérez treinta y cuatro años documento uno cero cuatro siete
 *    frecuencia cardíaca noventa y cinco presión ciento veinte sobre ochenta
 *    motivo de consulta dolor abdominal agudo"
 *
 * Lo que no se identifique queda en null y el profesional lo completa a mano.
 */
public class AnalizadorTexto {

    // Palabras que indican que el nombre (o la EPS) terminó y empieza otro dato
    private static final Set<String> PALABRAS_DE_CORTE = new HashSet<>(Arrays.asList(
            "de", "del", "con", "y", "edad", "anos", "ano", "meses", "documento", "cedula", "identificacion",
            "identidad", "cc", "ti", "numero", "sexo", "genero", "masculino", "femenino", "hombre", "mujer",
            "eps", "frecuencia", "cardiaca", "pulso", "presion", "tension", "arterial", "temperatura",
            "saturacion", "saturando", "satura", "oxigeno", "motivo", "consulta", "dolor", "refiere",
            "presenta", "acude", "tiene", "quien", "que", "escala", "paciente", "natural", "procedente",
            // Descripciones clínicas que suelen ir después de "paciente" y no son nombres
            "sin", "en", "por", "a", "al", "se", "es", "inconsciente", "consciente", "alerta", "orientado",
            "orientada", "adulto", "adulta", "menor", "joven", "anciano", "anciana", "masculina", "femenina",
            "gestante", "embarazada", "llega", "ingresa", "traido", "traida", "remitido", "remitida"));

    // Palabras de relleno que se saltan justo después de la palabra clave del nombre
    private static final Set<String> RELLENO_NOMBRE = new HashSet<>(Arrays.asList(
            "es", "el", "la", "un", "una", "se", "llama", "nombre", "del", "paciente", "senor", "senora", "sr", "sra",
            "completo"));

    private static final Pattern CLAVE_NOMBRE = Pattern.compile(
            "\\b(?:nombre(?: completo)?(?: del paciente)?|se llama|llamad[oa])\\b");
    private static final Pattern CLAVE_PACIENTE = Pattern.compile("\\bpaciente\\b");

    private static final Pattern EDAD_ANOS = Pattern.compile("\\b(\\d{1,3})\\s+anos?\\b");
    private static final Pattern EDAD_CLAVE = Pattern.compile("\\bedad(?:\\s+(?:de|es))?\\s+(\\d{1,3})\\b");
    private static final Pattern EDAD_MESES = Pattern.compile("\\b(\\d{1,2})\\s+meses\\b");

    private static final Pattern CLAVE_DOCUMENTO = Pattern.compile(
            "\\b(?:numero de documento|documento de identidad|documento|cedula(?: de ciudadania)?|"
            + "identificacion|tarjeta de identidad|registro civil|cc|ti)\\b");
    private static final Set<String> RELLENO_DOCUMENTO = new HashSet<>(Arrays.asList(
            "numero", "es", "de", "identidad", "ciudadania", "no", "n", "el"));

    // Presión: "presión 120/80", "presión arterial de 120 sobre 80", "tensión 120 con 80", "pa 120 80"
    private static final Pattern PRESION = Pattern.compile(
            "\\b(?:presion|tension|pa|ta)(?:\\s+arterial)?(?:\\s+(?:de|es|en))?\\s+(\\d{2,3})\\s*(?:/|\\s+(?:sobre|con|por)\\s+|\\s+)(\\d{2,3})\\b");

    // Frecuencia cardíaca: se excluye "frecuencia respiratoria"
    private static final Pattern FRECUENCIA = Pattern.compile(
            "\\b(?:frecuencia cardiaca|frecuencia(?!\\s+respiratoria)|pulso|fc)(?:\\s+(?:de|es|en))?\\s+(\\d{2,3})\\b");
    private static final Pattern FRECUENCIA_LATIDOS = Pattern.compile("\\b(\\d{2,3})\\s+(?:latidos|lpm)\\b");

    // Temperatura: "temperatura 37.5", "treinta y siete punto cinco", "38 y medio", "39 grados"
    private static final Pattern TEMPERATURA = Pattern.compile(
            "\\b(?:temperatura|temp)(?:\\s+(?:de|es|en))?\\s+(\\d{2})(?:\\s*(?:\\.|,|\\s+punto\\s+|\\s+coma\\s+|\\s+con\\s+)\\s*(\\d))?(\\s+y\\s+medio)?");
    private static final Pattern TEMPERATURA_GRADOS = Pattern.compile(
            "\\b(\\d{2})(?:\\s*(?:\\.|,|\\s+punto\\s+|\\s+coma\\s+)\\s*(\\d))?(\\s+y\\s+medio)?\\s+grados\\b");

    private static final Pattern SATURACION = Pattern.compile(
            "\\b(?:saturacion(?:\\s+de\\s+oxigeno)?|saturando|satura|spo2|sat|oximetria)(?:\\s+(?:de|es|en|al))?\\s+(\\d{2,3})\\b");

    private static final Pattern DOLOR_ESCALA = Pattern.compile(
            "\\bescala de dolor(?:\\s+(?:de|en|es))?\\s+(\\d{1,2})\\b");
    private static final Pattern DOLOR_SOBRE_DIEZ = Pattern.compile(
            "\\bdolor(?:\\s+(?:de|en))?\\s+(\\d{1,2})\\s+(?:sobre|de)\\s+10\\b");

    private static final Pattern SEXO = Pattern.compile("\\b(masculino|femenino|hombre|mujer)\\b");
    private static final Pattern CLAVE_EPS = Pattern.compile("\\beps\\b");

    private static final Pattern CLAVE_MOTIVO = Pattern.compile(
            "\\b(?:motivo de (?:la )?consulta|motivo|consulta por|acude por|refiere|presenta)\\b"
            + "(?:\\s+(?:es|de|por|que))*\\s+");
    // Dónde termina el motivo: cuando empieza otro dato
    private static final Pattern FIN_MOTIVO = Pattern.compile(
            "\\s+(?:frecuencia|presion|tension|temperatura|saturacion|saturando|eps|documento|cedula|edad|"
            + "sexo|pulso|escala de dolor|signos vitales)\\b");

    /** Analiza el dictado completo y devuelve los datos encontrados. */
    public DatosExtraidos analizar(String transcripcion) {
        DatosExtraidos datos = new DatosExtraidos();
        if (transcripcion == null || transcripcion.trim().isEmpty()) {
            return datos;
        }
        // Comas, puntos finales, dos puntos, etc. se vuelven espacios ("37.5" y "120/80" se conservan)
        String limpio = transcripcion.replaceAll("[,;:¿?¡!\"()]", " ").replaceAll("(?<!\\d)\\.|\\.(?!\\d)", " ");
        String normal = ConversorNumeros.normalizar(limpio);
        String clave = ConversorNumeros.sinTildes(normal);
        datos.setTextoNormalizado(normal);

        datos.setNombre(extraerNombre(normal, clave));
        datos.setEdad(extraerEdad(clave));
        datos.setDocumento(extraerDocumento(clave));
        datos.setSexo(extraerSexo(clave));
        datos.setEps(extraerEps(normal, clave));
        extraerPresion(clave, datos);
        datos.setFrecuenciaCardiaca(extraerEntero(clave, 20, 250, FRECUENCIA, FRECUENCIA_LATIDOS));
        datos.setTemperatura(extraerTemperatura(clave));
        datos.setSaturacionOxigeno(extraerEntero(clave, 30, 100, SATURACION));
        datos.setEscalaDolor(extraerEntero(clave, 0, 10, DOLOR_ESCALA, DOLOR_SOBRE_DIEZ));
        datos.setMotivoConsulta(extraerMotivo(normal, clave));
        return datos;
    }

    // ----------------------------------------------------------------- nombre

    private String extraerNombre(String normal, String clave) {
        // Primero "nombre ..." o "se llama ...", luego "paciente ..."
        for (Pattern patron : new Pattern[]{CLAVE_NOMBRE, CLAVE_PACIENTE}) {
            Matcher m = patron.matcher(clave);
            while (m.find()) {
                String nombre = tomarPalabras(normal, clave, m.end(), 4, RELLENO_NOMBRE);
                if (nombre != null) {
                    return nombre;
                }
            }
        }
        return null;
    }

    /**
     * Toma hasta "maximo" palabras a partir de la posición indicada, saltando el relleno inicial
     * y deteniéndose en números o palabras de corte. Devuelve las palabras con tildes y en formato título.
     */
    private String tomarPalabras(String normal, String clave, int desde, int maximo, Set<String> relleno) {
        String[] palabrasClave = clave.substring(desde).trim().split("\\s+");
        String[] palabrasNormal = normal.substring(desde).trim().split("\\s+");
        StringBuilder resultado = new StringBuilder();
        int tomadas = 0;
        boolean saltandoRelleno = true;
        for (int i = 0; i < palabrasClave.length && tomadas < maximo; i++) {
            String p = palabrasClave[i];
            if (saltandoRelleno && relleno != null && relleno.contains(p)) {
                continue;
            }
            saltandoRelleno = false;
            if (!p.matches("[a-z]+") || PALABRAS_DE_CORTE.contains(p)) {
                break;
            }
            if (resultado.length() > 0) {
                resultado.append(' ');
            }
            resultado.append(capitalizar(palabrasNormal[i]));
            tomadas++;
        }
        return resultado.length() > 0 ? resultado.toString() : null;
    }

    // ------------------------------------------------------------ edad / doc

    private Integer extraerEdad(String clave) {
        Integer edad = extraerEntero(clave, 0, 120, EDAD_ANOS, EDAD_CLAVE);
        if (edad == null && EDAD_MESES.matcher(clave).find()) {
            edad = 0;   // Lactante: se registra 0 años (el detalle queda en la transcripción)
        }
        return edad;
    }

    private String extraerDocumento(String clave) {
        Matcher m = CLAVE_DOCUMENTO.matcher(clave);
        while (m.find()) {
            String[] palabras = clave.substring(m.end()).trim().split("\\s+");
            StringBuilder digitos = new StringBuilder();
            int i = 0;
            while (i < palabras.length && RELLENO_DOCUMENTO.contains(palabras[i])) {
                i++;
            }
            // Une los grupos de cifras seguidos: "1 0 4 7" o "10 47 382" -> "1047" / "1047382"
            for (; i < palabras.length && palabras[i].matches("\\d+"); i++) {
                String siguiente = (i + 1 < palabras.length) ? palabras[i + 1] : "";
                if (siguiente.matches("anos?|meses")) {
                    break;   // ese número es la edad, no parte del documento
                }
                digitos.append(palabras[i]);
            }
            if (digitos.length() >= 3) {
                return digitos.toString();
            }
        }
        return null;
    }

    // ------------------------------------------------------- signos vitales

    private void extraerPresion(String clave, DatosExtraidos datos) {
        Matcher m = PRESION.matcher(clave);
        if (m.find()) {
            int sistolica = Integer.parseInt(m.group(1));
            int diastolica = Integer.parseInt(m.group(2));
            if (sistolica >= 40 && sistolica <= 300 && diastolica >= 20 && diastolica <= 300) {
                datos.setPresionSistolica(sistolica);
                datos.setPresionDiastolica(diastolica);
            }
        }
    }

    private Double extraerTemperatura(String clave) {
        for (Pattern patron : new Pattern[]{TEMPERATURA, TEMPERATURA_GRADOS}) {
            Matcher m = patron.matcher(clave);
            if (m.find()) {
                double valor = Integer.parseInt(m.group(1));
                if (m.group(2) != null) {
                    valor += Integer.parseInt(m.group(2)) / 10.0;
                } else if (m.group(3) != null) {
                    valor += 0.5;
                }
                if (valor >= 30.0 && valor <= 44.0) {
                    return valor;
                }
            }
        }
        return null;
    }

    /** Busca con cada patrón en orden y devuelve el primer número dentro del rango clínico. */
    private Integer extraerEntero(String clave, int minimo, int maximo, Pattern... patrones) {
        for (Pattern patron : patrones) {
            Matcher m = patron.matcher(clave);
            while (m.find()) {
                int valor = Integer.parseInt(m.group(1));
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
            }
        }
        return null;
    }

    // ---------------------------------------------------- sexo, eps, motivo

    private String extraerSexo(String clave) {
        Matcher m = SEXO.matcher(clave);
        if (!m.find()) {
            return null;
        }
        String s = m.group(1);
        return (s.equals("masculino") || s.equals("hombre")) ? "Masculino" : "Femenino";
    }

    private String extraerEps(String normal, String clave) {
        Matcher m = CLAVE_EPS.matcher(clave);
        while (m.find()) {
            String eps = tomarPalabras(normal, clave, m.end(), 3, new HashSet<>(Arrays.asList("es", "la", "de")));
            if (eps != null) {
                return eps;
            }
        }
        return null;
    }

    private String extraerMotivo(String normal, String clave) {
        Matcher m = CLAVE_MOTIVO.matcher(clave);
        if (!m.find()) {
            return null;
        }
        int inicio = m.end();
        Matcher fin = FIN_MOTIVO.matcher(clave);
        int termino = fin.find(inicio) ? fin.start() : clave.length();
        String motivo = normal.substring(inicio, termino).trim();
        return motivo.isEmpty() ? null : capitalizarPrimera(motivo);
    }

    // ------------------------------------------------------------- utilidades

    private static String capitalizar(String palabra) {
        return palabra.isEmpty() ? palabra : Character.toUpperCase(palabra.charAt(0)) + palabra.substring(1);
    }

    private static String capitalizarPrimera(String texto) {
        return capitalizar(texto);
    }
}
