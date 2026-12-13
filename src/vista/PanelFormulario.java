/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.text.JTextComponent;

import logica.analisis.DatosExtraidos;
import modelo.FormularioTriaje;
import modelo.NivelTriaje;
import modelo.Paciente;
import modelo.SignosVitales;

/**
 * Formulario de triaje: dictado, revisión y confirmación.
 *
 * Flujo: Iniciar Dictado -> (Escuchando...) -> Detener Dictado -> (Procesando...) ->
 * campos llenados y habilitados para corregir -> "Verificar y Guardar Paciente".
 *
 * Esta clase solo muestra y entrega datos como texto; las validaciones y el guardado
 * los hace ControladorTriaje (separación Vista / Controlador).
 */
public class PanelFormulario extends JPanel {

    // Colores del indicador de estado
    public static final Color COLOR_LISTO = new Color(46, 125, 50);
    public static final Color COLOR_ESCUCHANDO = new Color(198, 40, 40);
    public static final Color COLOR_PROCESANDO = new Color(239, 108, 0);
    public static final Color COLOR_INFO = new Color(21, 101, 192);

    private final JLabel lblTitulo = new JLabel("Nuevo paciente");
    private String nombreProfesional = "";   // quién registra: se muestra en el título
    private final JButton btnDictado = new JButton("Iniciar Dictado");
    private final JLabel lblEstado = new JLabel("Listo");
    private final JTextArea txtTranscripcion = new JTextArea(4, 30);
    private final JButton btnAnalizar = new JButton("Analizar texto");

    private final JTextField txtNombre = new JTextField();
    private final JTextField txtDocumento = new JTextField();
    private final JTextField txtEdad = new JTextField(4);
    private final JComboBox<String> cmbSexo = new JComboBox<>(new String[]{"", "Masculino", "Femenino", "Otro"});
    private final JTextField txtEps = new JTextField();

    private final JTextField txtSistolica = new JTextField(4);
    private final JTextField txtDiastolica = new JTextField(4);
    private final JTextField txtFrecuencia = new JTextField(4);
    private final JTextField txtTemperatura = new JTextField(4);
    private final JTextField txtSaturacion = new JTextField(4);
    private final JTextField txtDolor = new JTextField(4);

    private final JTextArea txtMotivo = new JTextArea(3, 30);

    private final JComboBox<NivelTriaje> cmbNivel = new JComboBox<>(NivelTriaje.values());
    private final JButton btnRecalcular = new JButton("Recalcular");
    private final JLabel lblRazones = new JLabel(" ");

    private final JButton btnGuardar = new JButton("✔  Verificar y Guardar Paciente");
    private final JButton btnLimpiar = new JButton("Limpiar");

    public PanelFormulario() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 6));

        lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD, 16f));
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(lblTitulo);
        add(espacio());
        add(crearSeccionDictado());
        add(crearSeccionPaciente());
        add(crearSeccionSignos());
        add(crearSeccionMotivo());
        add(crearSeccionTriaje());
        add(crearBotones());

        cmbNivel.setSelectedIndex(-1);
        cmbNivel.setRenderer(new RenderizadorNivel());
        setEstado("Listo", COLOR_LISTO);
    }

    // ------------------------------------------------------------ secciones

    private JPanel crearSeccionDictado() {
        JPanel panel = seccion("Dictado por voz");
        panel.setLayout(new BorderLayout(0, 6));

        btnDictado.setFont(btnDictado.getFont().deriveFont(Font.BOLD, 14f));
        btnDictado.setPreferredSize(new Dimension(210, 36));
        lblEstado.setOpaque(true);
        lblEstado.setFont(lblEstado.getFont().deriveFont(Font.BOLD));
        lblEstado.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barra.add(btnDictado);
        barra.add(lblEstado);
        panel.add(barra, BorderLayout.NORTH);

        txtTranscripcion.setLineWrap(true);
        txtTranscripcion.setWrapStyleWord(true);
        txtTranscripcion.setToolTipText("Transcripción del dictado. También puedes escribir o pegar texto y pulsar \"Analizar texto\".");
        panel.add(new JScrollPane(txtTranscripcion), BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pie.add(btnAnalizar);
        panel.add(pie, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearSeccionPaciente() {
        JPanel panel = seccion("Datos del paciente");
        GridBagConstraints c = restricciones();
        fila(panel, c, 0, "Nombre completo *", txtNombre, 3);
        fila(panel, c, 1, "Documento *", txtDocumento, 1);
        campo(panel, c, 1, 2, "Edad *", txtEdad);
        fila(panel, c, 2, "Sexo", cmbSexo, 1);
        campo(panel, c, 2, 2, "EPS", txtEps);
        return panel;
    }

    private JPanel crearSeccionSignos() {
        JPanel panel = seccion("Signos vitales");
        GridBagConstraints c = restricciones();
        JPanel presion = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        presion.add(txtSistolica);
        presion.add(new JLabel("/"));
        presion.add(txtDiastolica);
        presion.add(unidad("mmHg"));
        fila(panel, c, 0, "Presión arterial", presion, 1);
        campo(panel, c, 0, 2, "Frec. cardíaca", conUnidad(txtFrecuencia, "lpm"));
        fila(panel, c, 1, "Temperatura", conUnidad(txtTemperatura, "°C"), 1);
        campo(panel, c, 1, 2, "Saturación O₂", conUnidad(txtSaturacion, "%"));
        fila(panel, c, 2, "Escala de dolor", conUnidad(txtDolor, "/ 10"), 1);
        return panel;
    }

    private JPanel crearSeccionMotivo() {
        JPanel panel = seccion("Síntomas / Motivo de consulta *");
        panel.setLayout(new BorderLayout());
        txtMotivo.setLineWrap(true);
        txtMotivo.setWrapStyleWord(true);
        panel.add(new JScrollPane(txtMotivo), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearSeccionTriaje() {
        JPanel panel = seccion("Clasificación de triaje (sugerida, confirmar) *");
        panel.setLayout(new BorderLayout(0, 4));
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        cmbNivel.setPreferredSize(new Dimension(230, 30));
        barra.add(cmbNivel);
        barra.add(btnRecalcular);
        btnRecalcular.setToolTipText("Vuelve a sugerir el nivel con los datos que están ahora en el formulario");
        panel.add(barra, BorderLayout.NORTH);
        lblRazones.setForeground(Color.DARK_GRAY);
        panel.add(lblRazones, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnGuardar.setFont(btnGuardar.getFont().deriveFont(Font.BOLD, 14f));
        btnGuardar.setPreferredSize(new Dimension(290, 38));
        panel.add(btnLimpiar);
        panel.add(btnGuardar);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        return panel;
    }

    // --------------------------------------------------------- API pública

    /** Indicador visual del estado del dictado. */
    public void setEstado(String texto, Color color) {
        lblEstado.setText(texto);
        lblEstado.setBackground(color);
        lblEstado.setForeground(Color.WHITE);
    }

    /** Durante el dictado se bloquean los campos; al terminar quedan habilitados para revisar. */
    public void setModoDictado(boolean dictando) {
        btnDictado.setText(dictando ? "■  Detener Dictado" : "Iniciar Dictado");
        for (JComponent comp : camposEditables()) {
            comp.setEnabled(!dictando);
        }
        txtTranscripcion.setEditable(!dictando);
        btnAnalizar.setEnabled(!dictando);
        btnRecalcular.setEnabled(!dictando);
        btnGuardar.setEnabled(!dictando);
        btnLimpiar.setEnabled(!dictando);
    }

    /** Mientras se edita un registro del historial el título y los botones cambian. */
    public void setModoEdicion(FormularioTriaje formulario) {
        if (formulario == null) {
            lblTitulo.setText("Nuevo paciente" + (nombreProfesional.isEmpty() ? "" : "  ·  registra: " + nombreProfesional));
            btnGuardar.setText("✔  Verificar y Guardar Paciente");
            btnLimpiar.setText("Limpiar");
        } else {
            lblTitulo.setText("Editando registro #" + formulario.getIdRegistro()
                    + (formulario.getPaciente() != null ? " – " + formulario.getPaciente().getNombre() : ""));
            btnGuardar.setText("✔  Verificar y Guardar Cambios");
            btnLimpiar.setText("Cancelar edición");
        }
    }

    /** Profesional con la sesión abierta; aparece en el título para evitar registrar a nombre de otro. */
    public void setNombreProfesional(String nombre) {
        this.nombreProfesional = nombre == null ? "" : nombre;
        setModoEdicion(null);
    }

    public String getTranscripcion() { return txtTranscripcion.getText().trim(); }
    public void setTranscripcion(String texto) {
        txtTranscripcion.setText(texto);
        txtTranscripcion.setCaretPosition(txtTranscripcion.getDocument().getLength());
    }

    /**
     * Llena los campos con lo que entendió el analizador. Solo se reemplazan los datos
     * encontrados: lo que el profesional ya escribió a mano no se borra.
     */
    public void mostrarDatos(DatosExtraidos d) {
        poner(txtNombre, d.getNombre());
        poner(txtDocumento, d.getDocumento());
        poner(txtEdad, d.getEdad());
        if (d.getSexo() != null) cmbSexo.setSelectedItem(d.getSexo());
        poner(txtEps, d.getEps());
        poner(txtSistolica, d.getPresionSistolica());
        poner(txtDiastolica, d.getPresionDiastolica());
        poner(txtFrecuencia, d.getFrecuenciaCardiaca());
        poner(txtTemperatura, d.getTemperatura());
        poner(txtSaturacion, d.getSaturacionOxigeno());
        poner(txtDolor, d.getEscalaDolor());
        poner(txtMotivo, d.getMotivoConsulta());
    }

    public void mostrarTriaje(NivelTriaje nivel, List<String> razones) {
        cmbNivel.setSelectedItem(nivel);
        StringBuilder html = new StringBuilder("<html><body style='width:380px'>");
        for (String r : razones) {
            html.append("• ").append(r.replace("<", "&lt;")).append("<br>");
        }
        lblRazones.setText(html.append("</body></html>").toString());
    }

    /** Carga un registro del historial para editarlo. */
    public void cargarFormulario(FormularioTriaje f) {
        limpiar();
        Paciente p = f.getPaciente();
        if (p != null) {
            txtNombre.setText(texto(p.getNombre()));
            txtDocumento.setText(texto(p.getIdentificacion()));
            txtEdad.setText(String.valueOf(p.getEdad()));
            cmbSexo.setSelectedItem(p.getSexo() == null ? "" : p.getSexo());
            txtEps.setText(texto(p.getEps()));
        }
        SignosVitales s = f.getSignosVitales();
        if (s.isSistolicaRegistrada()) txtSistolica.setText(String.valueOf(s.getPresionSistolica()));
        if (s.isDiastolicaRegistrada()) txtDiastolica.setText(String.valueOf(s.getPresionDiastolica()));
        if (s.isFrecuenciaRegistrada()) txtFrecuencia.setText(String.valueOf(s.getFrecuenciaCardiaca()));
        if (s.isTemperaturaRegistrada()) txtTemperatura.setText(String.valueOf(s.getTemperatura()));
        if (s.isSaturacionRegistrada()) txtSaturacion.setText(String.valueOf(s.getSaturacionOxigeno()));
        if (s.isDolorRegistrado()) txtDolor.setText(String.valueOf(s.getEscalaDolor()));
        txtMotivo.setText(texto(f.getMotivoConsulta()));
        txtTranscripcion.setText(texto(f.getTextoTranscritoOriginal()));
        cmbNivel.setSelectedItem(NivelTriaje.desdeNumero(f.getNivelTriajeSugerido()));
        setModoEdicion(f);
    }

    /** Deja el formulario listo para el siguiente paciente. */
    public void limpiar() {
        for (JTextComponent t : new JTextComponent[]{txtNombre, txtDocumento, txtEdad, txtEps, txtSistolica,
            txtDiastolica, txtFrecuencia, txtTemperatura, txtSaturacion, txtDolor, txtMotivo, txtTranscripcion}) {
            t.setText("");
        }
        cmbSexo.setSelectedIndex(0);
        cmbNivel.setSelectedIndex(-1);
        lblRazones.setText(" ");
        setModoEdicion(null);
    }

    public void enfocarNombre() { txtNombre.requestFocusInWindow(); }

    // Valores tal como los escribió el profesional (el controlador los valida)
    public String getNombre() { return txtNombre.getText().trim(); }
    public String getDocumento() { return txtDocumento.getText().trim(); }
    public String getEdad() { return txtEdad.getText().trim(); }
    public String getSexo() { return String.valueOf(cmbSexo.getSelectedItem()).trim(); }
    public String getEps() { return txtEps.getText().trim(); }
    public String getSistolica() { return txtSistolica.getText().trim(); }
    public String getDiastolica() { return txtDiastolica.getText().trim(); }
    public String getFrecuencia() { return txtFrecuencia.getText().trim(); }
    public String getTemperatura() { return txtTemperatura.getText().trim(); }
    public String getSaturacion() { return txtSaturacion.getText().trim(); }
    public String getDolor() { return txtDolor.getText().trim(); }
    public String getMotivo() { return txtMotivo.getText().trim(); }
    public NivelTriaje getNivelSeleccionado() { return (NivelTriaje) cmbNivel.getSelectedItem(); }

    public JButton getBtnDictado() { return btnDictado; }
    public JButton getBtnAnalizar() { return btnAnalizar; }
    public JButton getBtnRecalcular() { return btnRecalcular; }
    public JButton getBtnGuardar() { return btnGuardar; }
    public JButton getBtnLimpiar() { return btnLimpiar; }

    // ------------------------------------------------------------ utilidades

    private JComponent[] camposEditables() {
        return new JComponent[]{txtNombre, txtDocumento, txtEdad, cmbSexo, txtEps, txtSistolica, txtDiastolica,
            txtFrecuencia, txtTemperatura, txtSaturacion, txtDolor, txtMotivo, cmbNivel};
    }

    private static void poner(JTextComponent campo, Object valor) {
        if (valor != null) {
            campo.setText(String.valueOf(valor));
        }
    }

    private static String texto(String s) {
        return s == null ? "" : s;
    }

    private static JPanel seccion(String titulo) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(titulo),
                BorderFactory.createEmptyBorder(4, 6, 6, 6)));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    private static GridBagConstraints restricciones() {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 4, 3, 4);
        c.anchor = GridBagConstraints.WEST;
        return c;
    }

    /** Etiqueta en la columna 0 y el componente desde la columna 1 ocupando "ancho" columnas. */
    private static void fila(JPanel panel, GridBagConstraints c, int fila, String etiqueta, JComponent comp, int ancho) {
        c.gridy = fila;
        c.gridx = 0;
        c.gridwidth = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(etiqueta), c);
        c.gridx = 1;
        c.gridwidth = ancho;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(comp, c);
        c.gridwidth = 1;
    }

    /** Segundo par etiqueta/campo en la misma fila (columnas 2 y 3). */
    private static void campo(JPanel panel, GridBagConstraints c, int fila, int columna, String etiqueta, JComponent comp) {
        c.gridy = fila;
        c.gridx = columna;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(etiqueta), c);
        c.gridx = columna + 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(comp, c);
    }

    private static JPanel conUnidad(JTextField campo, String unidad) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.add(campo);
        p.add(unidad(unidad));
        return p;
    }

    private static JLabel unidad(String texto) {
        JLabel l = new JLabel(texto);
        l.setForeground(Color.GRAY);
        return l;
    }

    private static Component espacio() {
        JPanel p = new JPanel();
        p.setPreferredSize(new Dimension(1, 6));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    /** Muestra cada nivel del combo con su color. */
    private static class RenderizadorNivel extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                boolean seleccionado, boolean foco) {
            super.getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
            if (valor instanceof NivelTriaje) {
                NivelTriaje n = (NivelTriaje) valor;
                setText(" " + n + "   (" + n.getDescripcion() + ")");
                if (!seleccionado || indice < 0) {
                    setBackground(RenderizadorTriaje.colorDeNivel(n));
                    setForeground(RenderizadorTriaje.textoSobreNivel(n));
                }
                setFont(getFont().deriveFont(Font.BOLD));
            } else {
                setText(" Seleccione un nivel...");
            }
            return this;
        }
    }
}
