/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logica;
import java.io.IOException; //Maneja errores de entrada/salida al leer o escribir en disco
import java.nio.file.Files; //Crea carpetas y lee/escribe archivos en el PC
import java.nio.file.Path;  //Guarda la ruta/ubicación del archivo
import java.nio.file.Paths; //Arma la ruta sin generar errores por el sistema operativo
import modelo.PersonalSalud; //Trae los datos del médico para nombrar su archivo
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
 * - En fase de diseño y documentación de arquitectura.
 * - Preparado para la implementación de flujos con java.io (FileWriter, PrintWriter, BufferedReader).
 */
public class GestorArchivos {
    
    /**
     *  Implementar método para guardar un nuevo formulario de triaje en disco.
        public void guardarTriaje(FormularioTriaje formulario)

        Implementar método para leer y autenticar el personal de salud desde un archivo de texto.
        public boolean validarUsuarioArchivo(String usuario, String password) { return false; }

        Implementar método para listar los historiales previos almacenados.
        public void cargarHistorialTriajes()
    * 
    */
    private static final String CARPETA_BASE = "datos_triaje";
    private final PersonalSalud medico;
    private final Path rutaTxt;
    private final Path rutaCsv;

    public GestorArchivos(PersonalSalud medico) throws IOException {
        if (medico == null) {
            throw new IllegalArgumentException("El personal de salud no puede ser nulo.");
        }
        this.medico = medico;

        String idLimpio = normalizarId(medico.getRegistroProfesional()); // o getUsuario()
        Path carpeta = Paths.get(CARPETA_BASE);
        Files.createDirectories(carpeta);

        this.rutaTxt = carpeta.resolve("triajes_" + idLimpio + ".txt");
        this.rutaCsv = carpeta.resolve("triajes_" + idLimpio + ".csv");
    }

    private String normalizarId(String id) {
        if (id == null || id.isBlank()) {
            return "sin_id";
        }
        return id.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    public Path getRutaTxt() {
        return rutaTxt;
    }

    public Path getRutaCsv() {
        return rutaCsv;
    }

    public PersonalSalud getMedico() {
        return medico;
    }

    
    
    
    
}
