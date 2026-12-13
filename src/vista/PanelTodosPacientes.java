/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.table.TableRowSorter;

import modelo.EstadoAtencion;
import modelo.FormularioTriaje;

/**
 * "Todos los pacientes": lista completa de ingresos de todos los profesionales,
 * ordenada por nombre del doctor (y dentro de cada doctor, por nivel de triaje).
 *
 * Es de solo consulta: cada profesional edita únicamente sus propios pacientes
 * en la pestaña "Mis pacientes". Aquí solo se puede filtrar y ver el detalle.
 */
public class PanelTodosPacientes extends JPanel {

    private static final String TODOS = "Todos los doctores";

    private final ModeloTablaTriajes modeloTabla = new ModeloTablaTriajes(true);
    private final JTable tabla = new JTable(modeloTabla);
    private final JComboBox<String> cmbDoctor = new JComboBox<>();
    private final JLabel lblResumen = new JLabel(" ");
    private final JButton btnDetalle = new JButton("Ver detalle");
    private List<FormularioTriaje> todos = new ArrayList<>();

    public PanelTodosPacientes() {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 6, 10, 10));

        JLabel titulo = new JLabel("Todos los pacientes por doctor");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 16f));
        lblResumen.setForeground(Color.GRAY);
        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        filtro.add(new JLabel("Doctor:"));
        filtro.add(cmbDoctor);
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.add(titulo, BorderLayout.WEST);
        encabezado.add(filtro, BorderLayout.EAST);
        add(encabezado, BorderLayout.NORTH);

        tabla.setRowHeight(26);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        RenderizadorTriaje renderizador = new RenderizadorTriaje();
        int[] anchos = {130, 85, 150, 45, 160, 180, 100, 150};
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(renderizador);
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        // Orden: por doctor (A-Z) y luego por nivel de triaje (I primero)
        TableRowSorter<ModeloTablaTriajes> ordenador = new TableRowSorter<>(modeloTabla);
        ordenador.setSortKeys(Arrays.asList(
                new RowSorter.SortKey(0, SortOrder.ASCENDING),
                new RowSorter.SortKey(4, SortOrder.ASCENDING)));
        tabla.setRowSorter(ordenador);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout());
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        acciones.add(btnDetalle);
        pie.add(acciones, BorderLayout.WEST);
        pie.add(lblResumen, BorderLayout.EAST);
        add(pie, BorderLayout.SOUTH);

        cmbDoctor.addActionListener(e -> aplicarFiltro());
        tabla.getSelectionModel().addListSelectionListener(e -> btnDetalle.setEnabled(getFormularioSeleccionado() != null));
        btnDetalle.setEnabled(false);
    }

    /** Recibe todos los ingresos del historial y actualiza la lista de doctores del filtro. */
    public void mostrarFormularios(List<FormularioTriaje> formularios) {
        this.todos = formularios;
        Object seleccionado = cmbDoctor.getSelectedItem();
        TreeSet<String> doctores = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (FormularioTriaje f : formularios) {
            doctores.add(ModeloTablaTriajes.nombreDoctor(f));
        }
        DefaultComboBoxModel<String> opciones = new DefaultComboBoxModel<>();
        opciones.addElement(TODOS);
        for (String d : doctores) {
            opciones.addElement(d);
        }
        cmbDoctor.setModel(opciones);
        cmbDoctor.setSelectedItem(seleccionado != null && doctores.contains(seleccionado.toString()) ? seleccionado : TODOS);
        aplicarFiltro();
    }

    private void aplicarFiltro() {
        String doctor = (String) cmbDoctor.getSelectedItem();
        List<FormularioTriaje> visibles = new ArrayList<>();
        for (FormularioTriaje f : todos) {
            if (doctor == null || TODOS.equals(doctor) || doctor.equals(ModeloTablaTriajes.nombreDoctor(f))) {
                visibles.add(f);
            }
        }
        modeloTabla.setFormularios(visibles);
        long pendientes = visibles.stream().filter(f -> f.getEstado() == EstadoAtencion.PENDIENTE).count();
        lblResumen.setText(visibles.size() + " pacientes  ·  " + pendientes + " pendientes");
    }

    public FormularioTriaje getFormularioSeleccionado() {
        int filaVista = tabla.getSelectedRow();
        return filaVista < 0 ? null : modeloTabla.getFormularioEn(tabla.convertRowIndexToModel(filaVista));
    }

    public void alHacerDobleClic(Runnable accion) {
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabla.getSelectedRow() >= 0) {
                    accion.run();
                }
            }
        });
    }

    public JButton getBtnDetalle() { return btnDetalle; }
}
