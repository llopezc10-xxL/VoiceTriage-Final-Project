/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package controlador;

import java.awt.Window;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.JOptionPane;

import logica.GestorArchivos;
import modelo.PersonalSalud;
import vista.DialogoLogin;
import vista.DialogoRegistroPersonal;

/**
 * Inicio de sesión del personal de salud.
 *
 * Muestra el DialogoLogin, valida usuario y contraseña contra data/personal.csv
 * (GestorArchivos.validarUsuarioArchivo) y permite registrar profesionales nuevos.
 * Si todavía no hay nadie registrado, abre directamente el registro del primer profesional.
 */
public class ControladorSesion {

    private final GestorArchivos gestorArchivos;
    private PersonalSalud resultado;

    public ControladorSesion(GestorArchivos gestorArchivos) {
        this.gestorArchivos = gestorArchivos;
    }

    /**
     * Muestra la ventana de inicio de sesión y espera (es modal).
     * @return el profesional que inició sesión, o null si eligió Salir.
     */
    public PersonalSalud iniciarSesion(Window propietario) {
        resultado = null;
        DialogoLogin dialogo = new DialogoLogin(propietario);

        dialogo.getBtnIngresar().addActionListener(e -> intentarIngreso(dialogo));
        dialogo.getBtnRegistrar().addActionListener(e -> {
            PersonalSalud nuevo = registrarProfesional(dialogo);
            if (nuevo != null) {
                dialogo.setUsuario(nuevo.getUser());
                dialogo.limpiarPassword();
                dialogo.mostrarMensaje("Profesional registrado. Ahora inicia sesión.", false);
            }
        });
        dialogo.getBtnSalir().addActionListener(e -> dialogo.dispose());
        dialogo.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                dialogo.dispose();
            }

            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                // Primer uso: no hay nadie registrado
                try {
                    if (!gestorArchivos.hayPersonalRegistrado()) {
                        dialogo.mostrarMensaje("No hay profesionales registrados. Registra el primero.", false);
                        dialogo.getBtnRegistrar().doClick();
                    }
                } catch (IOException ex) {
                    dialogo.mostrarMensaje("No se pudo leer data/personal.csv: " + ex.getMessage(), true);
                }
            }
        });

        dialogo.setVisible(true); // bloquea hasta que se cierre
        return resultado;
    }

    private void intentarIngreso(DialogoLogin dialogo) {
        char[] password = dialogo.getPassword();
        try {
            if (dialogo.getUsuario().isEmpty() || password.length == 0) {
                dialogo.mostrarMensaje("Escribe usuario y contraseña.", true);
                return;
            }
            PersonalSalud profesional = gestorArchivos.validarUsuarioArchivo(dialogo.getUsuario(), new String(password));
            if (profesional == null) {
                dialogo.mostrarMensaje("Usuario o contraseña incorrectos.", true);
                dialogo.limpiarPassword();
                return;
            }
            resultado = profesional;
            dialogo.dispose();
        } catch (IOException ex) {
            dialogo.mostrarMensaje("No se pudo leer data/personal.csv: " + ex.getMessage(), true);
        } finally {
            Arrays.fill(password, '\0'); // borra la contraseña de la memoria
        }
    }

    /** Abre el formulario de registro. Devuelve el profesional creado o null si se canceló. */
    private PersonalSalud registrarProfesional(Window propietario) {
        DialogoRegistroPersonal dialogo = new DialogoRegistroPersonal(propietario);
        PersonalSalud[] creado = new PersonalSalud[1];
        dialogo.getBtnGuardar().addActionListener(e -> {
            List<String> errores = new ArrayList<>();
            PersonalSalud nuevo = construir(dialogo, errores);
            if (nuevo != null) {
                try {
                    gestorArchivos.registrarPersonal(nuevo);
                    creado[0] = nuevo;
                    dialogo.dispose();
                    return;
                } catch (IllegalArgumentException ex) {
                    errores.add(ex.getMessage());
                } catch (IOException ex) {
                    errores.add("No se pudo guardar en data/personal.csv: " + ex.getMessage());
                }
            }
            JOptionPane.showMessageDialog(dialogo, "• " + String.join("\n• ", errores),
                    "Revise los datos", JOptionPane.WARNING_MESSAGE);
        });
        dialogo.setVisible(true);
        return creado[0];
    }

    private PersonalSalud construir(DialogoRegistroPersonal d, List<String> errores) {
        if (d.getNombre().isEmpty()) errores.add("Nombre completo es obligatorio.");
        if (d.getDocumento().isEmpty()) errores.add("Documento es obligatorio.");
        Integer edad = null;
        try {
            edad = Integer.valueOf(d.getEdad());
            if (edad < 18 || edad > 100) {
                errores.add("Edad debe estar entre 18 y 100.");
            }
        } catch (NumberFormatException ex) {
            errores.add("Edad debe ser un número.");
        }
        if (d.getCargo().isEmpty()) errores.add("Cargo es obligatorio.");
        if (d.getEspecialidad().isEmpty()) errores.add("Especialidad es obligatoria.");
        if (d.getRegistro().isEmpty()) errores.add("Registro profesional es obligatorio.");
        if (!d.getUsuario().matches("[A-Za-z0-9._-]{3,20}")) {
            errores.add("Usuario: de 3 a 20 letras o números, sin espacios ni tildes.");
        }
        char[] pass = d.getPassword();
        char[] conf = d.getConfirmacion();
        try {
            if (pass.length < 4) errores.add("La contraseña debe tener al menos 4 caracteres.");
            if (!Arrays.equals(pass, conf)) errores.add("Las contraseñas no coinciden.");
            if (!errores.isEmpty()) {
                return null;
            }
            PersonalSalud p = new PersonalSalud(d.getNombre(), d.getDocumento(), edad, d.getEspecialidad(),
                    d.getCargo(), d.getRegistro());
            p.setUser(d.getUsuario());
            p.setPassword(new String(pass));
            return p;
        } finally {
            Arrays.fill(pass, '\0');
            Arrays.fill(conf, '\0');
        }
    }
}
