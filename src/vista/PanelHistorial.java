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
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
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
 * "Mis pacientes": los ingresos registrados por el profesional con la sesión abierta.
 * Tabla interactiva con acciones
 * Editar, Marcar Pendiente / Atendido y Ver detalle.
 * Solo muestra y avisa; la lógica de cada acción está en ControladorTriaje.
 */
public class PanelHistorial extends JPanel {

    private final ModeloTablaTriajes modeloTabla = new ModeloTablaTriajes();
    private final JTable tabla = new JTable(modeloTabla);
    private final JButton btnEditar = new JButton("Editar");
    private final JButton btnPendiente = new JButton("Marcar Pendiente");
    private final JButton btnAtendido = new JButton("Marcar Atendido");
    private final JButton btnDetalle = new JButton("Ver detalle");
    private final JLabel lblResumen = new JLabel(" ");

    public PanelHistorial() {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 6, 10, 10));

        JLabel titulo = new JLabel("Mis pacientes");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 16f));
        lblResumen.setForeground(Color.GRAY);
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.add(titulo, BorderLayout.WEST);
        encabezado.add(lblResumen, BorderLayout.EAST);
        add(encabezado, BorderLayout.NORTH);

        configurarTabla();
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        acciones.add(btnEditar);
        acciones.add(btnPendiente);
        acciones.add(btnAtendido);
        acciones.add(btnDetalle);
        add(acciones, BorderLayout.SOUTH);

        tabla.getSelectionModel().addListSelectionListener(e -> actualizarBotones());
        actualizarBotones();
    }

    private void configurarTabla() {
        tabla.setRowHeight(26);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        RenderizadorTriaje renderizador = new RenderizadorTriaje();
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(renderizador);
        }
        int[] anchos = {95, 160, 45, 140, 210, 110, 150};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        // Orden inicial: los más urgentes arriba (nivel I primero)
        TableRowSorter<ModeloTablaTriajes> ordenador = new TableRowSorter<>(modeloTabla);
        ordenador.setSortKeys(java.util.Collections.singletonList(new RowSorter.SortKey(3, SortOrder.ASCENDING)));
        tabla.setRowSorter(ordenador);
    }

    /** Refresca la tabla con la lista del historial, conservando la selección. */
    public void mostrarFormularios(List<FormularioTriaje> formularios) {
        FormularioTriaje seleccionado = getFormularioSeleccionado();
        modeloTabla.setFormularios(formularios);
        if (seleccionado != null) {
            seleccionarPorId(seleccionado.getIdRegistro());
        }
        long pendientes = formularios.stream().filter(f -> f.getEstado() == EstadoAtencion.PENDIENTE).count();
        lblResumen.setText(formularios.size() + " pacientes  ·  " + pendientes + " pendientes");
        actualizarBotones();
    }

    public void seleccionarPorId(int idRegistro) {
        int filaModelo = modeloTabla.filaDeId(idRegistro);
        if (filaModelo >= 0) {
            int filaVista = tabla.convertRowIndexToView(filaModelo);
            tabla.setRowSelectionInterval(filaVista, filaVista);
            tabla.scrollRectToVisible(tabla.getCellRect(filaVista, 0, true));
        }
    }

    /** Formulario de la fila seleccionada (o null). Convierte el índice de vista a modelo por el ordenamiento. */
    public FormularioTriaje getFormularioSeleccionado() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) {
            return null;
        }
        return modeloTabla.getFormularioEn(tabla.convertRowIndexToModel(filaVista));
    }

    /** Doble clic en una fila: lo usa el controlador para abrir el detalle. */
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

    private void actualizarBotones() {
        FormularioTriaje f = getFormularioSeleccionado();
        btnEditar.setEnabled(f != null);
        btnDetalle.setEnabled(f != null);
        btnPendiente.setEnabled(f != null && f.getEstado() != EstadoAtencion.PENDIENTE);
        btnAtendido.setEnabled(f != null && f.getEstado() != EstadoAtencion.ATENDIDO);
    }

    public JTable getTabla() { return tabla; }
    public JButton getBtnEditar() { return btnEditar; }
    public JButton getBtnPendiente() { return btnPendiente; }
    public JButton getBtnAtendido() { return btnAtendido; }
    public JButton getBtnDetalle() { return btnDetalle; }
}
