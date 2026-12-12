/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logica;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import modelo.EstadoAtencion;
import modelo.FormularioTriaje;
import modelo.Paciente;
import modelo.SignosVitales;

/**
 *
 * @author Lucho
 * CLASE: GestorArchivos
 *
 * PROPÓSITO DEL MÓDULO (Persistencia):
 * Esta clase centraliza y gestiona todas las operaciones de entrada y salida (I/O)
 * del sistema VoiceTriage. Su función principal es asegurar la persistencia de los datos
 * mediante el uso de archivos planos (.txt o .csv), garantizando que la información no
 * se pierda al cerrar la aplicación.
 *
 * RESPONSABILIDADES CLAVE:
 * 1. Gestión de Credenciales: Leer y validar desde un archivo plano los usuarios,
 *    contraseñas y perfiles del personal de salud para el inicio de sesión.
 * 2. Registro Histórico: Almacenar de forma estructurada cada FormularioTriaje
 *    confirmado (incluyendo datos del paciente, signos vitales y nivel de prioridad asignado),
 *    creando una bitácora legal y auditable para el hospital.
 * 3. Recuperación de Datos: Permitir la consulta posterior de los triajes guardados
 *    en el sistema para auditorías o revisión médica.
 *
 * ESTADO ACTUAL:
 * - Implementados 2 y 3: guardado y carga del historial en data/triajes.csv (UTF-8, separador ';').
 * - Pendiente 1: inicio de sesión del personal de salud (validarUsuarioArchivo).
 *
 * Formato del CSV (una fila por formulario, con encabezado):
 *   id;fechaHora;estado;confirmado;nivel;nombre;documento;edad;sexo;eps;
 *   sistolica;diastolica;frecuencia;temperatura;saturacion;dolor;motivo;transcripcion
 * Se usa ';' porque Excel en español abre así el archivo directamente en columnas.
 * Los campos con ';', comillas o saltos de línea se escriben entre comillas dobles.
 * Un signo vital vacío significa "no registrado".
 */
public class GestorArchivos {

    // Ruta RELATIVA a la carpeta del proyecto (NetBeans ejecuta desde ahí). La carpeta se crea sola.
    public static final String RUTA_HISTORIAL_POR_DEFECTO = "data/triajes.csv";

    private static final String SEPARADOR = ";";
    private static final String ENCABEZADO = "id;fechaHora;estado;confirmado;nivel;nombre;documento;edad;sexo;eps;"
            + "sistolica;diastolica;frecuencia;temperatura;saturacion;dolor;motivo;transcripcion";
    private static final int COLUMNAS = 18;

    private final File archivo;
    private int filasDescartadas = 0;

    public GestorArchivos() {
        this(RUTA_HISTORIAL_POR_DEFECTO);
    }

    public GestorArchivos(String ruta) {
        this.archivo = new File(ruta);
    }

    public File getArchivo() {
        return archivo;
    }

    /** Filas del CSV que no se pudieron leer en la última carga (archivo editado a mano, por ejemplo). */
    public int getFilasDescartadas() {
        return filasDescartadas;
    }

    /**
     * Reescribe el historial completo. Se escribe primero en un archivo temporal y luego se
     * reemplaza el original, para no corromper los datos si el programa se cierra a mitad de la escritura.
     */
    public synchronized void guardarHistorial(List<FormularioTriaje> formularios) throws IOException {
        File carpeta = archivo.getAbsoluteFile().getParentFile();
        if (carpeta != null && !carpeta.exists() && !carpeta.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta " + carpeta.getAbsolutePath());
        }
        Path temporal = new File(archivo.getAbsolutePath() + ".tmp").toPath();
        try (BufferedWriter escritor = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
            escritor.write('﻿'); // BOM: hace que Excel reconozca las tildes (UTF-8)
            escritor.write(ENCABEZADO);
            escritor.newLine();
            for (FormularioTriaje f : formularios) {
                escritor.write(aFila(f));
                escritor.newLine();
            }
        }
        Files.move(temporal, archivo.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    /** Carga el historial guardado. Si el archivo no existe todavía, devuelve una lista vacía. */
    public synchronized List<FormularioTriaje> cargarHistorialTriajes() throws IOException {
        List<FormularioTriaje> formularios = new ArrayList<>();
        filasDescartadas = 0;
        if (!archivo.exists()) {
            return formularios;
        }
        try (BufferedReader lector = Files.newBufferedReader(archivo.toPath(), StandardCharsets.UTF_8)) {
            String registro;
            boolean primera = true;
            while ((registro = leerRegistro(lector)) != null) {
                if (primera) {               // encabezado
                    primera = false;
                    continue;
                }
                if (registro.trim().isEmpty()) {
                    continue;
                }
                try {
                    formularios.add(deFila(dividir(registro)));
                } catch (RuntimeException e) {
                    filasDescartadas++;
                }
            }
        }
        return formularios;
    }

    /*
     * Pendiente (fuera del alcance actual):
     * public boolean validarUsuarioArchivo(String usuario, String password)
     */

    // ------------------------------------------------------------ conversión

    private String aFila(FormularioTriaje f) {
        Paciente p = f.getPaciente();
        SignosVitales s = f.getSignosVitales();
        String[] c = new String[COLUMNAS];
        c[0] = String.valueOf(f.getIdRegistro());
        c[1] = f.getFechaHoraRegistro().withNano(0).toString();
        c[2] = f.getEstado().name();
        c[3] = String.valueOf(f.isConfirmado());
        c[4] = String.valueOf(f.getNivelTriajeSugerido());
        c[5] = p == null ? "" : texto(p.getNombre());
        c[6] = p == null ? "" : texto(p.getIdentificacion());
        c[7] = p == null ? "" : String.valueOf(p.getEdad());
        c[8] = p == null ? "" : texto(p.getSexo());
        c[9] = p == null ? "" : texto(p.getEps());
        c[10] = s.isSistolicaRegistrada() ? String.valueOf(s.getPresionSistolica()) : "";
        c[11] = s.isDiastolicaRegistrada() ? String.valueOf(s.getPresionDiastolica()) : "";
        c[12] = s.isFrecuenciaRegistrada() ? String.valueOf(s.getFrecuenciaCardiaca()) : "";
        c[13] = s.isTemperaturaRegistrada() ? String.valueOf(s.getTemperatura()) : "";
        c[14] = s.isSaturacionRegistrada() ? String.valueOf(s.getSaturacionOxigeno()) : "";
        c[15] = s.isDolorRegistrado() ? String.valueOf(s.getEscalaDolor()) : "";
        c[16] = texto(f.getMotivoConsulta());
        c[17] = texto(f.getTextoTranscritoOriginal());
        StringBuilder fila = new StringBuilder();
        for (int i = 0; i < c.length; i++) {
            if (i > 0) {
                fila.append(SEPARADOR);
            }
            fila.append(escapar(c[i]));
        }
        return fila.toString();
    }

    private FormularioTriaje deFila(List<String> c) {
        if (c.size() < COLUMNAS) {
            throw new IllegalArgumentException("Fila incompleta");
        }
        Paciente paciente = new Paciente();
        paciente.setNombre(c.get(5));
        paciente.setIdentificacion(c.get(6));
        if (!c.get(7).isEmpty()) {
            paciente.setEdad(Integer.parseInt(c.get(7)));
        }
        paciente.setSexo(c.get(8).isEmpty() ? null : c.get(8));
        if (!c.get(9).isEmpty()) {
            paciente.setEps(c.get(9));
        }

        FormularioTriaje f = new FormularioTriaje(paciente, null);
        f.setIdRegistro(Integer.parseInt(c.get(0)));
        f.setFechaHoraRegistro(LocalDateTime.parse(c.get(1)));
        f.setEstado(EstadoAtencion.valueOf(c.get(2)));
        if (Boolean.parseBoolean(c.get(3))) {
            f.confirmarFormulario();
        }
        int nivel = Integer.parseInt(c.get(4));
        if (nivel >= 1 && nivel <= 5) {
            f.setNivelTriajeSugerido(nivel);
        }

        SignosVitales s = f.getSignosVitales();
        if (!c.get(10).isEmpty()) s.setPresionSistolica(Integer.parseInt(c.get(10)));
        if (!c.get(11).isEmpty()) s.setPresionDiastolica(Integer.parseInt(c.get(11)));
        if (!c.get(12).isEmpty()) s.setFrecuenciaCardiaca(Integer.parseInt(c.get(12)));
        if (!c.get(13).isEmpty()) s.setTemperatura(Double.parseDouble(c.get(13)));
        if (!c.get(14).isEmpty()) s.setSaturacionOxigeno(Integer.parseInt(c.get(14)));
        if (!c.get(15).isEmpty()) s.setEscalaDolor(Integer.parseInt(c.get(15)));

        f.setMotivoConsulta(c.get(16));
        f.setTextoTranscritoOriginal(c.get(17));
        return f;
    }

    // -------------------------------------------------------------- CSV básico

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }

    private static String escapar(String valor) {
        if (valor.contains(SEPARADOR) || valor.contains("\"") || valor.contains("\n") || valor.contains("\r")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }

    /** Lee un registro completo, aunque un campo entre comillas contenga saltos de línea. */
    private static String leerRegistro(BufferedReader lector) throws IOException {
        String linea = lector.readLine();
        if (linea == null) {
            return null;
        }
        if (linea.startsWith("﻿")) {
            linea = linea.substring(1);
        }
        StringBuilder registro = new StringBuilder(linea);
        while (contarComillas(registro) % 2 != 0) {
            String siguiente = lector.readLine();
            if (siguiente == null) {
                break;
            }
            registro.append('\n').append(siguiente);
        }
        return registro.toString();
    }

    private static int contarComillas(CharSequence texto) {
        int n = 0;
        for (int i = 0; i < texto.length(); i++) {
            if (texto.charAt(i) == '"') {
                n++;
            }
        }
        return n;
    }

    private static List<String> dividir(String registro) {
        List<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean entreComillas = false;
        for (int i = 0; i < registro.length(); i++) {
            char c = registro.charAt(i);
            if (entreComillas) {
                if (c == '"') {
                    if (i + 1 < registro.length() && registro.charAt(i + 1) == '"') {
                        actual.append('"');
                        i++;
                    } else {
                        entreComillas = false;
                    }
                } else {
                    actual.append(c);
                }
            } else if (c == '"') {
                entreComillas = true;
            } else if (c == ';') {
                campos.add(actual.toString());
                actual.setLength(0);
            } else {
                actual.append(c);
            }
        }
        campos.add(actual.toString());
        return campos;
    }
}
