/*
 * Proyecto: VoiceTriage - Sistema de Triaje de Urgencias con Voz
 * Curso: Programación Orientada a Objetos - Universidad de Cartagena
 * Integrantes: [Nombre Integrante 1], [Nombre Integrante 2]
 * Clase: Historial
 * Descripción: Administra en memoria los formularios de triaje del médico activo
 *              y permite consultarlos o filtrarlos sin mezclar expedientes.
 */
package logica;
/**
 *
 * @author Lucho
 * 
 */
import java.util.ArrayList; // Lista dinámica para guardar formularios en memoria
import java.util.Collections; // Devuelve copias protegidas de la lista
import java.util.List; // Interfaz base para colecciones de elementos
import modelo.FormularioTriaje; // Entidad que representa un formulario de triaje
import modelo.PersonalSalud; // Entidad del dominio que representa al profesional de salud

public class Historial {

    private final List<FormularioTriaje> registros; // Guarda los formularios cargados o creados
    private final PersonalSalud medicoActivo; // Profesional asociado a este historial

    // Constructor: recibe el médico activo para controlar el acceso a los registros
    public Historial(PersonalSalud medicoActivo) {
        if (medicoActivo == null) {
            throw new IllegalArgumentException("El profesional de salud no puede ser nulo.");
        }
        this.medicoActivo = medicoActivo;
        this.registros = new ArrayList<>();
    }

    // Agrega un formulario nuevo si no es nulo
    public boolean agregarTriaje(FormularioTriaje triaje) {
        if (triaje == null) {
            return false;
        }
        return registros.add(triaje);
    }

    // Carga una lista de formularios (por ejemplo, al leer desde GestorArchivos) evitando duplicados exactos
    public void cargarRegistros(List<FormularioTriaje> formulariosCargados) {
        if (formulariosCargados == null) {
            return;
        }
        for (FormularioTriaje formulario : formulariosCargados) {
            if (formulario != null && !registros.contains(formulario)) {
                registros.add(formulario);
            }
        }
    }

    // Devuelve todos los registros guardados actualmente en memoria
    public List<FormularioTriaje> obtenerTodos() {
        return Collections.unmodifiableList(registros);
    }

    // Filtra los formularios que pertenecen al médico activo
    public List<FormularioTriaje> obtenerTriajesPropios() {
        List<FormularioTriaje> filtrados = new ArrayList<>();
        String idMedico = obtenerIdMedico(medicoActivo);

        for (FormularioTriaje formulario : registros) {
            if (formulario != null && formulario.getMedico() != null) {
                String idFormulario = obtenerIdMedico((PersonalSalud) formulario.getMedico());
                if (idMedico.equalsIgnoreCase(idFormulario)) {
                    filtrados.add(formulario);
                }
            }
        }
        return filtrados;
    }

    // Busca triajes por cédula/identificación dentro de los registros del médico activo
    public List<FormularioTriaje> buscarPorIdentificacion(String identificacion) {
        List<FormularioTriaje> resultados = new ArrayList<>();
        if (identificacion == null || identificacion.isBlank()) {
            return resultados;
        }

        String buscada = identificacion.trim();
        for (FormularioTriaje formulario : obtenerTriajesPropios()) {
            if (formulario.getPaciente() != null && formulario.getPaciente().getIdentificacion() != null) {
                String docPaciente = formulario.getPaciente().getIdentificacion().trim();
                if (docPaciente.equalsIgnoreCase(buscada)) {
                    resultados.add(formulario);
                }
            }
        }
        return resultados;
    }

    // Obtiene un identificador seguro del profesional (ajusta el getter según tu clase PersonalSalud)
    private String obtenerIdMedico(PersonalSalud profesional) {
        if (profesional == null || profesional.getRegistroProfesional() == null) {
            return "";
        }
        return profesional.getRegistroProfesional().trim();
    }

    // Cantidad actual de registros en el historial
    public int cantidadRegistros() {
        return registros.size();
    }

    // Limpia la lista en memoria si se requiere reiniciar la vista o el turno
    public void limpiarHistorial() {
        registros.clear();
    }
}