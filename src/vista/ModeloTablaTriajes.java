package vista;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

import modelo.EstadoAtencion;
import modelo.FormularioTriaje;
import modelo.NivelTriaje;

/**
 * Modelo de datos de la JTable del historial. La tabla no guarda copias:
 * lee directamente de la lista de FormularioTriaje del Historial.
 */
public class ModeloTablaTriajes extends AbstractTableModel {

    private static final String[] COLUMNAS = {
        "ID/Documento", "Nombre", "Edad", "Nivel de Triaje", "Motivo", "Hora de ingreso", "Estado"};
    private static final Class<?>[] TIPOS = {
        String.class, String.class, Integer.class, NivelTriaje.class, String.class, String.class, EstadoAtencion.class};
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("dd/MM  HH:mm");

    private List<FormularioTriaje> formularios = new ArrayList<>();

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
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        return TIPOS[columna];
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        FormularioTriaje f = formularios.get(fila);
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
