/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 *
 * @author Lucho
 */
/**
 * Esta clase representa al personal de salud que trabaja en el hospital. De la
 * misma manera que Paciente, esta hereda atributos de la clase persona y cuenta
 * con atributos propios de esta clase.
 */
public class PersonalSalud extends Persona {
    
    private String especialidad;
    private String cargo;
    private String registroProfesional;
    //Usuario y contraseña pero inicio de sesion dentro del sistema, para así tener un mayor orden por cada personal de salud, y un mejor registro de pacientes
    private String user;
    private String password;

    public PersonalSalud(String nombre, String identificacion, int edad, String especialidad, String cargo, String registroProfesional) {
        super(nombre, identificacion, edad);
        setEspecialidad(especialidad); //Ejemplos: Pediatria, Ginecologia, Medicina Interna, etc.
        setCargo(cargo); //Ejemplos: Enfermero, Auxiliar, Medico, etc.
        setRegistroProfesional(registroProfesional); //Ejemplos: Numero de matricula, numero de registro profesional.
    }

    /**
     * Constructor vacio hecho para cuando se realize la implementacion del
     * reconocimiento de voz esta vaya llenando los datos del personal de salud
     * a medida que se vaya dictando la informacion.
     * Aun en desarrollo.
     */
    public PersonalSalud() {
        super();
    }

    //Metodos Getters y Setters
    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        if (especialidad == null || especialidad.trim().isEmpty()) {
            throw new IllegalArgumentException("Especialidad no puede estar vacía.");
        } else {
            this.especialidad = especialidad;
        }
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        if (cargo == null || cargo.trim().isEmpty()) {
            throw new IllegalArgumentException("Cargo no puede estar vacío.");
        } else {
            this.cargo = cargo;
        }
    }

    public String getRegistroProfesional() {
        return registroProfesional;
    }

    public void setRegistroProfesional(String registroProfesional) {
        if (registroProfesional == null || registroProfesional.trim().isEmpty()) {
            throw new IllegalArgumentException("Registro profesional no puede estar vacío.");
        } else {
            this.registroProfesional = registroProfesional;
        }
    }
    
    public String getUser(){
        return user;
    }
    
    public void setUser(String user){
        if(user == null || user.trim().isEmpty()){
            throw new IllegalArgumentException("User no puede estar vacio");
        }
        this.user = user;
    }
    /*
     * SEGURIDAD DE LA CONTRASEÑA:
     * La contraseña nunca se guarda tal cual. Se guarda su huella SHA-256 combinada con una
     * "sal" aleatoria (un texto distinto para cada usuario). Así, aunque alguien abra el archivo
     * data/personal.csv, no puede leer las contraseñas, y dos usuarios con la misma clave
     * tienen huellas diferentes.
     */
    private String sal;

    //Asigna (o reemplaza) la contraseña: genera una sal nueva y guarda solo la huella
    public void setPassword(String password) {
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 4 caracteres.");
        }
        this.sal = generarSal();
        this.password = huella(sal, password);
    }

    //Usado por GestorArchivos al cargar el personal: recibe la huella y la sal ya guardadas
    public void setPasswordGuardada(String huellaGuardada, String salGuardada) {
        this.password = huellaGuardada;
        this.sal = salGuardada;
    }

    public String getPasswordHuella() {
        return password;
    }

    public String getSal() {
        return sal;
    }

    //Metodo analizador para verificar que el User y password ingresados por el personal de salud sea correcto
    public boolean validarCredenciales(String userIngresado, String passIngresada) {
        if (this.user == null || this.password == null || this.sal == null || passIngresada == null) {
            return false;
        }
        return this.user.equalsIgnoreCase(userIngresado.trim())
                && MessageDigest.isEqual(this.password.getBytes(StandardCharsets.UTF_8),
                        huella(sal, passIngresada).getBytes(StandardCharsets.UTF_8));
    }

    //Metodo modificador de la contraseña con revision de seguridad
    public boolean cambiarPassword(String passActual, String passNueva) {
        if (this.password != null && validarCredenciales(this.user, passActual)) {
            setPassword(passNueva); // valida longitud minima y genera nueva sal
            return true; // Cambio exitoso
        }
        return false; // Clave actual incorrecta, no se permite el cambio
    }

    private static String generarSal() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static String huella(String sal, String password) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] resultado = sha.digest((sal + password).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(resultado);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible en esta JVM", e); // no ocurre en Java estándar
        }
    }

    //Nombre para mostrar en tablas y encabezados, por ejemplo "Ana Gómez (Medicina General)"
    public String getNombreVisible() {
        return nombre + (especialidad != null && !especialidad.isEmpty() ? " (" + especialidad + ")" : "");
    }

    //Metodo abstracto heradado de la clase Persona que permite obtener la informacion del personal de salud en su propio formato
    @Override
    public String obtenerResumenPerfil() {
        return "Nombre: " + nombre + "\n"
                + "Identificación: " + identificacion + "\n"
                + "Edad: " + edad + "\n"
                + "Especialidad: " + especialidad + "\n"
                + "Cargo: " + cargo + "\n"
                + "Registro Profesional: " + registroProfesional;
    }
}
