/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package vista;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

import modelo.EstadoAtencion;
import modelo.FormularioTriaje;
import modelo.NivelTriaje;

/**
 * Modelo de datos de las tablas del historial. La tabla no guarda copias:
 * lee directamente de la lista de FormularioTriaje del Historial.
 *
 * Con conDoctor = true agrega al inicio la columna "Doctor" (pestaña "Todos los pacientes").
 */
public class ModeloTablaTriajes extends AbstractTableModel {

    private static final String[] COLUMNAS_BASE = {
        "ID/Documento", "Nombre", "Edad", "Nivel de Triaje", "Motivo", "Hora de ingreso", "Estado"};
    private static final Class<?>[] TIPOS_BASE = {
        String.class, String.class, Integer.class, NivelTriaje.class, String.class, String.class, EstadoAtencion.class};
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("dd/MM  HH:mm");

    public static final String SIN_ASIGNAR = "Sin asignar";

    private final boolean conDoctor;
    private List<FormularioTriaje> formularios = new ArrayList<>();

    public ModeloTablaTriajes() {
        this(false);
    }

    public ModeloTablaTriajes(boolean conDoctor) {
        this.conDoctor = conDoctor;
    }

    /** Nombre del profesional que registró el ingreso (o "Sin asignar"). */
    public static String nombreDoctor(FormularioTriaje f) {
        return f.getPersonalSalud() != null && f.getPersonalSalud().getNombre() != null
                ? f.getPersonalSalud().getNombre() : SIN_ASIGNAR;
    }

    public void setFormularios(List<FormularioTriaje> formularios) {
        this.formularios = formularios;
        fireTableDataChanged();
    }

    public FormularioTriaje getFormularioEn(int filaModelo) {
        return formularios.get(filaModelo);
    }

    /** Fila (del modelo) que corresponde al id dado, o -1. */
    public int filaDeId(int idRegistro) {
        for (int i = 0; i < formularios.size(); i++) {
            if (formularios.get(i).getIdRegistro() == idRegistro) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int getRowCount() {
        return formularios.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS_BASE.length + (conDoctor ? 1 : 0);
    }

    @Override
    public String getColumnName(int columna) {
        if (conDoctor) {
            return columna == 0 ? "Doctor" : COLUMNAS_BASE[columna - 1];
        }
        return COLUMNAS_BASE[columna];
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        if (conDoctor) {
            return columna == 0 ? String.class : TIPOS_BASE[columna - 1];
        }
        return TIPOS_BASE[columna];
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        FormularioTriaje f = formularios.get(fila);
        if (conDoctor) {
            if (columna == 0) {
                return nombreDoctor(f);
            }
            columna--;
        }
        switch (columna) {
            case 0: return f.getPaciente() != null ? f.getPaciente().getIdentificacion() : "";
            case 1: return f.getPaciente() != null ? f.getPaciente().getNombre() : "";
            case 2: return f.getPaciente() != null ? f.getPaciente().getEdad() : null;
            case 3: return NivelTriaje.desdeNumero(f.getNivelTriajeSugerido());
            case 4: return f.getMotivoConsulta();
            case 5: return f.getFechaHoraRegistro().format(FORMATO_HORA);
            case 6: return f.getEstado();
            default: return "";
        }
    }
}
