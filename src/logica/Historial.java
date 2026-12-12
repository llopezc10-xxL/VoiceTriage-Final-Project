/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logica;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import modelo.EstadoAtencion;
import modelo.FormularioTriaje;
import modelo.PersonalSalud;

/**
 *
 * @author Lucho
 *
 * Historial de los formularios de triaje confirmados.
 *
 * Mantiene la lista en memoria (la que muestra la tabla) y, después de CADA
 * cambio (agregar, editar o cambiar estado), la guarda automáticamente en disco
 * mediante GestorArchivos. Así el historial se conserva al cerrar el programa.
 */
public class Historial {

    private final GestorArchivos gestorArchivos;
    private final List<FormularioTriaje> formularios = new ArrayList<>();
    private int siguienteId = 1;

    public Historial(GestorArchivos gestorArchivos) {
        this.gestorArchivos = gestorArchivos;
    }

    /** Carga lo guardado en disco (se llama una vez al abrir la aplicación). */
    public void cargar() throws IOException {
        formularios.clear();
        formularios.addAll(gestorArchivos.cargarHistorialTriajes());
        siguienteId = 1;
        for (FormularioTriaje f : formularios) {
            siguienteId = Math.max(siguienteId, f.getIdRegistro() + 1);
        }
    }

    /** Registra un formulario nuevo, le asigna su id y lo guarda en disco. */
    public void agregar(FormularioTriaje formulario) throws IOException {
        formulario.setIdRegistro(siguienteId++);
        formulario.confirmarFormulario();
        formularios.add(formulario);
        guardar();
    }

    /** Reemplaza el formulario con el mismo id (edición desde la tabla). */
    public void actualizar(FormularioTriaje formulario) throws IOException {
        int indice = indiceDe(formulario.getIdRegistro());
        if (indice < 0) {
            throw new IllegalArgumentException("No existe el registro #" + formulario.getIdRegistro());
        }
        formularios.set(indice, formulario);
        guardar();
    }

    public void cambiarEstado(int idRegistro, EstadoAtencion estado) throws IOException {
        FormularioTriaje f = buscarPorId(idRegistro);
        if (f != null) {
            f.setEstado(estado);
            guardar();
        }
    }

    public FormularioTriaje buscarPorId(int idRegistro) {
        int indice = indiceDe(idRegistro);
        return indice < 0 ? null : formularios.get(indice);
    }

    /** Lista de solo lectura: los cambios deben pasar por esta clase para que se guarden. */
    public List<FormularioTriaje> obtenerTodos() {
        return Collections.unmodifiableList(formularios);
    }

    /** Solo los ingresos registrados por un profesional (su lista de pacientes). */
    public List<FormularioTriaje> obtenerDe(PersonalSalud profesional) {
        List<FormularioTriaje> propios = new ArrayList<>();
        for (FormularioTriaje f : formularios) {
            if (perteneceA(f, profesional)) {
                propios.add(f);
            }
        }
        return propios;
    }

    /** true si el ingreso fue registrado por ese profesional (se compara por usuario). */
    public static boolean perteneceA(FormularioTriaje f, PersonalSalud profesional) {
        return profesional != null && f.getPersonalSalud() != null && f.getPersonalSalud().getUser() != null
                && f.getPersonalSalud().getUser().equalsIgnoreCase(profesional.getUser());
    }

    public int cantidad() {
        return formularios.size();
    }

    public GestorArchivos getGestorArchivos() {
        return gestorArchivos;
    }

    private void guardar() throws IOException {
        gestorArchivos.guardarHistorial(formularios);
    }

    private int indiceDe(int idRegistro) {
        for (int i = 0; i < formularios.size(); i++) {
            if (formularios.get(i).getIdRegistro() == idRegistro) {
                return i;
            }
        }
        return -1;
    }
}