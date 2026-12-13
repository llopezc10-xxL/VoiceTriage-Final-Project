/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package logica.analisis;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Convierte en cifras los números que Vosk entrega escritos en palabras.
 *
 * El modelo de Vosk en español NO escribe dígitos: transcribe
 * "noventa y cinco" en lugar de "95" y "ciento veinte sobre ochenta" en lugar
 * de "120/80". Sin este paso, el AnalizadorTexto no podría encontrar los signos vitales.
 *
 * Ejemplos:
 *   "treinta y cuatro años"            -> "34 años"
 *   "presión ciento veinte sobre ochenta" -> "presión 120 sobre 80"
 *   "documento uno cero cuatro siete"  -> "documento 1 0 4 7"   (el analizador une los dígitos)
 *   "mil cuarenta y siete"             -> "1047"
 *
 * "un" y "una" solo se convierten cuando forman parte de un número
 * ("treinta y un", "un mil"), para no cambiar artículos como "un dolor".
 */
public final class ConversorNumeros {

    private enum Tipo { CERO, UNIDAD, ESPECIAL, DECENA, CENTENA, MIL }

    private static final Map<String, Integer> VALORES = new HashMap<>();
    private static final Locale ESPANOL = Locale.forLanguageTag("es-CO");

    static {
        String[] unidades = {"cero", "uno", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve"};
        for (int i = 0; i < unidades.length; i++) {
            VALORES.put(unidades[i], i);
        }
        VALORES.put("un", 1);
        VALORES.put("una", 1);
        String[] especiales = {"diez", "once", "doce", "trece", "catorce", "quince", "dieciseis", "diecisiete",
            "dieciocho", "diecinueve", "veinte", "veintiuno", "veintidos", "veintitres", "veinticuatro",
            "veinticinco", "veintiseis", "veintisiete", "veintiocho", "veintinueve"};
        for (int i = 0; i < especiales.length; i++) {
            VALORES.put(especiales[i], 10 + i);
        }
        VALORES.put("veintiun", 21);
        VALORES.put("veintiuna", 21);
        String[] decenas = {"treinta", "cuarenta", "cincuenta", "sesenta", "setenta", "ochenta", "noventa"};
        for (int i = 0; i < decenas.length; i++) {
            VALORES.put(decenas[i], 30 + i * 10);
        }
        VALORES.put("cien", 100);
        VALORES.put("ciento", 100);
        String[] centenas = {"doscientos", "trescientos", "cuatrocientos", "quinientos", "seiscientos",
            "setecientos", "ochocientos", "novecientos"};
        for (int i = 0; i < centenas.length; i++) {
            VALORES.put(centenas[i], 200 + i * 100);
            VALORES.put(centenas[i].replace("ientos", "ientas"), 200 + i * 100);
        }
        VALORES.put("mil", 1000);
    }

    private ConversorNumeros() {
    }

    /**
     * Pasa el texto a minúsculas y reemplaza los números escritos en palabras por cifras.
     * Las palabras que no son números se conservan tal cual (con tildes).
     */
    public static String normalizar(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return "";
        }
        String[] palabras = texto.toLowerCase(ESPANOL).trim().split("\\s+");
        StringBuilder salida = new StringBuilder();
        Acumulador numero = null;

        for (int i = 0; i < palabras.length; i++) {
            String palabra = palabras[i];
            String clave = sinTildes(palabra);
            String siguiente = (i + 1 < palabras.length) ? sinTildes(palabras[i + 1]) : "";

            // "y" que une decena y unidad: "treinta y cuatro"
            if (clave.equals("y") && numero != null && numero.ultimoTipo == Tipo.DECENA
                    && tipoDe(siguiente) == Tipo.UNIDAD) {
                numero.esperandoUnidad = true;
                continue;
            }

            Integer valor = VALORES.get(clave);
            boolean esArticulo = (clave.equals("un") || clave.equals("una"))
                    && !(numero != null && numero.esperandoUnidad)
                    && !siguiente.equals("mil");

            if (valor == null || esArticulo) {
                numero = volcar(numero, salida);
                agregarPalabra(salida, palabra);
                continue;
            }

            Tipo tipo = tipoDe(clave);
            if (numero == null || !numero.acepta(tipo)) {
                numero = volcar(numero, salida);
                numero = new Acumulador();
            }
            numero.agregar(tipo, valor);
        }
        volcar(numero, salida);
        return salida.toString();
    }

    /**
     * Quita tildes y diéresis conservando EXACTAMENTE la misma longitud del texto
     * (una letra por letra). Así las posiciones encontradas en el texto sin tildes
     * sirven para recortar el texto original con tildes.
     */
    public static String sinTildes(String texto) {
        StringBuilder sb = new StringBuilder(texto.length());
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c < 128) {
                sb.append(c);
            } else {
                String base = Normalizer.normalize(String.valueOf(c), Normalizer.Form.NFD);
                sb.append(base.charAt(0));
            }
        }
        return sb.toString();
    }

    private static Tipo tipoDe(String clave) {
        Integer v = VALORES.get(clave);
        if (v == null) return null;
        if (v == 0) return Tipo.CERO;
        if (v < 10) return Tipo.UNIDAD;
        if (v < 30) return Tipo.ESPECIAL;
        if (v < 100) return Tipo.DECENA;
        if (v < 1000) return Tipo.CENTENA;
        return Tipo.MIL;
    }

    private static Acumulador volcar(Acumulador numero, StringBuilder salida) {
        if (numero != null) {
            agregarPalabra(salida, String.valueOf(numero.valor()));
        }
        return null;
    }

    private static void agregarPalabra(StringBuilder salida, String palabra) {
        if (salida.length() > 0) {
            salida.append(' ');
        }
        salida.append(palabra);
    }

    /** Arma un número a partir de sus palabras, respetando la gramática del español. */
    private static class Acumulador {
        long miles = 0;
        int actual = 0;
        boolean tieneMil = false;
        boolean esCero = false;
        boolean esperandoUnidad = false;
        Tipo ultimoTipo = null;

        boolean acepta(Tipo tipo) {
            if (esCero || tipo == Tipo.CERO) {
                return false;                       // "cero" siempre va solo (dígitos de un documento)
            }
            if (esperandoUnidad) {
                return tipo == Tipo.UNIDAD;         // "treinta y ..." solo admite una unidad
            }
            boolean hayBase = actual > 0 || tieneMil;
            switch (tipo) {
                case MIL:
                    return !tieneMil && actual > 0;  // "dos mil", "trescientos mil"
                case CENTENA:
                    return tieneMil && actual == 0;  // "mil doscientos"
                case DECENA:
                case ESPECIAL:
                case UNIDAD:
                    return hayBase && actual % 100 == 0; // "ciento veinte", "mil cinco"
                default:
                    return false;
            }
        }

        void agregar(Tipo tipo, int valor) {
            if (tipo == Tipo.CERO) {
                esCero = true;
            } else if (tipo == Tipo.MIL) {
                miles = (actual == 0 ? 1 : actual) * 1000L;
                actual = 0;
                tieneMil = true;
            } else {
                actual += valor;
            }
            esperandoUnidad = false;
            ultimoTipo = tipo;
        }

        long valor() {
            return miles + actual;
        }
    }
}
