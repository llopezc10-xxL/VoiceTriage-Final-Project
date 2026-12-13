/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package controlador;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

import logica.Historial;
import modelo.PersonalSalud;
import logica.analisis.AnalizadorTexto;
import logica.analisis.ClasificadorTriaje;
import logica.analisis.DatosExtraidos;
import logica.entradavoz.EntradaVoz;
import logica.transcripcion.HiloDictado;
import logica.transcripcion.TranscripcionVoz;
import modelo.EstadoAtencion;
import modelo.FormularioTriaje;
import modelo.NivelTriaje;
import modelo.Paciente;
import modelo.SignosVitales;
import vista.DialogoDetalle;
import vista.PanelFormulario;
import vista.PanelHistorial;
import vista.VentanaPrincipal;

/**
 * Controlador: conecta la vista (Swing) con la lógica (audio, analizador, historial).
 *
 * - Dictado: crea un HiloDictado por cada dictado y actualiza la vista con sus avances.
 * - Al terminar: analiza el texto, llena el formulario, sugiere el triaje y habilita los campos.
 * - Guardar: valida, arma el FormularioTriaje, lo registra en el Historial (que guarda en disco)
 *   y limpia el formulario.
 * - Historial: editar, cambiar estado y ver detalle del registro seleccionado.
 * - Sesión: cada ingreso queda a nombre del profesional que inició sesión. En "Mis pacientes"
 *   solo ve y edita los suyos; en "Todos los pacientes" consulta los de todos, agrupados por doctor.
 */
public class ControladorTriaje implements HiloDictado.OyenteDictado {

    private final VentanaPrincipal ventana;
    private final PanelFormulario formulario;
    private final PanelHistorial historialVista;
    private final Historial historial;
    private final TranscripcionVoz transcripcion;
    private final ControladorSesion sesion;
    private PersonalSalud usuarioActual;          // profesional con la sesión abierta
    private final AnalizadorTexto analizador = new AnalizadorTexto();
    private final ClasificadorTriaje clasificador = new ClasificadorTriaje();

    private HiloDictado hiloDictado;            // null cuando no se está dictando
    private String textoAntesDelDictado = "";   // permite dictar en varias partes
    private FormularioTriaje formularioEnEdicion; // null = paciente nuevo

    public ControladorTriaje(VentanaPrincipal ventana, Historial historial, TranscripcionVoz transcripcion,
            ControladorSesion sesion, PersonalSalud usuarioActual) {
        this.ventana = ventana;
        this.formulario = ventana.getPanelFormulario();
        this.historialVista = ventana.getPanelHistorial();
        this.historial = historial;
        this.transcripcion = transcripcion;
        this.sesion = sesion;
        this.usuarioActual = usuarioActual;
    }

    /** Conecta los eventos, carga el historial guardado y muestra la ventana. */
    public void iniciar() {
        formulario.getBtnDictado().addActionListener(e -> alternarDictado());
        formulario.getBtnAnalizar().addActionListener(e -> analizarTexto(formulario.getTranscripcion()));
        formulario.getBtnRecalcular().addActionListener(e -> recalcularTriaje());
        formulario.getBtnGuardar().addActionListener(e -> guardarPaciente());
        formulario.getBtnLimpiar().addActionListener(e -> limpiarFormulario());

        historialVista.getBtnEditar().addActionListener(e -> editarSeleccionado());
        historialVista.getBtnPendiente().addActionListener(e -> cambiarEstadoSeleccionado(EstadoAtencion.PENDIENTE));
        historialVista.getBtnAtendido().addActionListener(e -> cambiarEstadoSeleccionado(EstadoAtencion.ATENDIDO));
        historialVista.getBtnDetalle().addActionListener(e -> verDetalleSeleccionado());
        historialVista.alHacerDobleClic(this::verDetalleSeleccionado);
        ventana.getPanelTodos().getBtnDetalle().addActionListener(e -> verDetalleTodos());
        ventana.getPanelTodos().alHacerDobleClic(this::verDetalleTodos);
        ventana.getBtnCerrarSesion().addActionListener(e -> cerrarSesion());

        ventana.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrarAplicacion();
            }
        });

        aplicarSesion();
        cargarHistorial();
        ventana.setVisible(true);
        formulario.enfocarNombre();
    }

    // ================================================================ dictado

    private void alternarDictado() {
        if (hiloDictado == null) {
            iniciarDictado();
        } else {
            // Al detener, el hilo procesa el audio pendiente y luego llama a dictadoFinalizado()
            formulario.getBtnDictado().setEnabled(false);
            hiloDictado.detener();
        }
    }

    private void iniciarDictado() {
        if (!EntradaVoz.microfonoDisponible()) {
            error("No se detectó un micrófono compatible (16000 Hz, 16 bits, mono).\n"
                    + "Conecta un micrófono y verifica los permisos de audio del sistema.");
            return;
        }
        textoAntesDelDictado = formulario.getTranscripcion();
        formulario.setModoDictado(true);
        formulario.getBtnDictado().setEnabled(true);
        hiloDictado = new HiloDictado(new EntradaVoz(), transcripcion, this);
        hiloDictado.execute();
    }

    @Override
    public void estadoCambiado(String estado) {
        if (HiloDictado.ESTADO_ESCUCHANDO.equals(estado)) {
            formulario.setEstado("● " + estado, PanelFormulario.COLOR_ESCUCHANDO);
        } else if (HiloDictado.ESTADO_PROCESANDO.equals(estado)) {
            formulario.setEstado(estado, PanelFormulario.COLOR_PROCESANDO);
        } else {
            formulario.setEstado(estado, PanelFormulario.COLOR_INFO);
        }
    }

    @Override
    public void textoParcial(String textoAcumulado) {
        formulario.setTranscripcion(unir(textoAntesDelDictado, textoAcumulado));
    }

    @Override
    public void dictadoFinalizado(String textoCompleto) {
        hiloDictado = null;
        String texto = unir(textoAntesDelDictado, textoCompleto);
        formulario.setTranscripcion(texto);
        formulario.setModoDictado(false);
        formulario.getBtnDictado().setEnabled(true);
        if (textoCompleto.trim().isEmpty()) {
            formulario.setEstado("Listo (no se reconoció voz)", PanelFormulario.COLOR_PROCESANDO);
            return;
        }
        analizarTexto(texto);
    }

    @Override
    public void errorDictado(String mensaje) {
        hiloDictado = null;
        formulario.setModoDictado(false);
        formulario.getBtnDictado().setEnabled(true);
        formulario.setEstado("Error en el dictado", PanelFormulario.COLOR_ESCUCHANDO);
        error(mensaje);
    }

    // ============================================================== análisis

    /** Extrae los datos del texto, llena el formulario y sugiere el nivel de triaje. */
    private void analizarTexto(String texto) {
        if (texto.isEmpty()) {
            formulario.setEstado("Listo", PanelFormulario.COLOR_LISTO);
            return;
        }
        formulario.setEstado("Procesando...", PanelFormulario.COLOR_PROCESANDO);
        DatosExtraidos datos = analizador.analizar(texto);
        formulario.mostrarDatos(datos);
        recalcularTriaje();
        formulario.setEstado("Listo – revise los datos", PanelFormulario.COLOR_LISTO);
    }

    /** Sugiere el triaje con lo que está AHORA en el formulario (incluye las correcciones manuales). */
    private void recalcularTriaje() {
        DatosExtraidos datos = new DatosExtraidos();
        datos.setPresionSistolica(enteroOpcional(formulario.getSistolica()));
        datos.setPresionDiastolica(enteroOpcional(formulario.getDiastolica()));
        datos.setFrecuenciaCardiaca(enteroOpcional(formulario.getFrecuencia()));
        datos.setTemperatura(decimalOpcional(formulario.getTemperatura()));
        datos.setSaturacionOxigeno(enteroOpcional(formulario.getSaturacion()));
        datos.setEscalaDolor(enteroOpcional(formulario.getDolor()));
        datos.setMotivoConsulta(formulario.getMotivo());
        datos.setTextoNormalizado(formulario.getTranscripcion());
        ClasificadorTriaje.Resultado resultado = clasificador.clasificar(datos);
        formulario.mostrarTriaje(resultado.getNivel(), resultado.getRazones());
    }

    // =============================================================== guardar

    private void guardarPaciente() {
        List<String> errores = new ArrayList<>();
        FormularioTriaje nuevo = construirFormulario(errores);
        if (!errores.isEmpty()) {
            JOptionPane.showMessageDialog(ventana, "Revise los siguientes campos:\n\n• " + String.join("\n• ", errores),
                    "Datos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (formularioEnEdicion == null) {
                historial.agregar(nuevo);
            } else {
                // Se conservan id, hora de ingreso y estado del registro original
                nuevo.setIdRegistro(formularioEnEdicion.getIdRegistro());
                nuevo.setFechaHoraRegistro(formularioEnEdicion.getFechaHoraRegistro());
                nuevo.setEstado(formularioEnEdicion.getEstado());
                nuevo.setPersonalSalud(formularioEnEdicion.getPersonalSalud()); // el responsable no cambia al editar
                nuevo.confirmarFormulario();
                historial.actualizar(nuevo);
            }
        } catch (IOException ex) {
            error("No se pudo guardar el historial en " + historial.getGestorArchivos().getArchivo().getAbsolutePath()
                    + "\n" + ex.getMessage());
            return;
        }
        refrescarTablas();
        historialVista.seleccionarPorId(nuevo.getIdRegistro());
        String accion = formularioEnEdicion == null ? "Paciente guardado" : "Cambios guardados";
        limpiarFormulario();
        formulario.setEstado(accion + " ✔", PanelFormulario.COLOR_LISTO);
    }

    /** Valida los campos y arma el FormularioTriaje. Los problemas se agregan a "errores". */
    private FormularioTriaje construirFormulario(List<String> errores) {
        String nombre = formulario.getNombre();
        String documento = formulario.getDocumento();
        Integer edad = null;
        if (nombre.isEmpty()) errores.add("Nombre completo es obligatorio.");
        if (documento.isEmpty()) errores.add("Documento es obligatorio.");
        if (formulario.getEdad().isEmpty()) {
            errores.add("Edad es obligatoria.");
        } else {
            edad = enteroOpcional(formulario.getEdad());
            if (edad == null || edad < 0 || edad > 120) {
                errores.add("Edad debe ser un número entre 0 y 120.");
                edad = null;
            }
        }
        if (formulario.getMotivo().isEmpty()) errores.add("Síntomas / Motivo de consulta es obligatorio.");
        NivelTriaje nivel = formulario.getNivelSeleccionado();
        if (nivel == null) errores.add("Seleccione el nivel de triaje.");

        // Signos vitales: opcionales, pero si se escriben deben ser válidos
        SignosVitales signos = new SignosVitales();
        Integer pas = numero("Presión sistólica", formulario.getSistolica(), errores);
        Integer pad = numero("Presión diastólica", formulario.getDiastolica(), errores);
        if ((pas == null) != (pad == null) && errores.isEmpty()) {
            errores.add("Presión arterial: escriba sistólica y diastólica (ej. 120 / 80).");
        }
        if (pas != null) signos.setPresionSistolica(pas);
        if (pad != null) signos.setPresionDiastolica(pad);
        Integer fc = numero("Frecuencia cardíaca", formulario.getFrecuencia(), errores);
        if (fc != null) signos.setFrecuenciaCardiaca(fc);
        Integer sat = numero("Saturación de oxígeno", formulario.getSaturacion(), errores);
        if (sat != null) signos.setSaturacionOxigeno(sat);
        Integer dolor = numero("Escala de dolor", formulario.getDolor(), errores);
        if (dolor != null) signos.setEscalaDolor(dolor);
        if (!formulario.getTemperatura().isEmpty()) {
            Double t = decimalOpcional(formulario.getTemperatura());
            if (t == null) errores.add("Temperatura debe ser un número (ej. 37.5).");
            else signos.setTemperatura(t);
        }
        // SignosVitales marca los valores fuera de rango clínico en lugar de lanzar excepciones
        if (signos.tieneErroresDeCaptura()) {
            for (String marca : new String[]{signos.getMarcaSistolica(), signos.getMarcaDiastolica(),
                signos.getMarcaFrecuencia(), signos.getMarcaTemperatura(), signos.getMarcaSaturacion(),
                signos.getMarcaDolor()}) {
                if (marca.contains("Error")) errores.add(marca);
            }
        }
        if (!errores.isEmpty()) {
            return null;
        }

        Paciente paciente = new Paciente();
        paciente.setNombre(nombre);
        paciente.setIdentificacion(documento);
        paciente.setEdad(edad);
        paciente.setSexo(formulario.getSexo().isEmpty() ? null : formulario.getSexo());
        if (!formulario.getEps().isEmpty()) {
            paciente.setEps(formulario.getEps());
        }

        // El ingreso queda a nombre del profesional con la sesión abierta
        FormularioTriaje nuevo = new FormularioTriaje(paciente, usuarioActual);
        nuevo.setSignosVitales(signos);
        nuevo.setMotivoConsulta(formulario.getMotivo());
        nuevo.setTextoTranscritoOriginal(formulario.getTranscripcion());
        nuevo.setNivelTriajeSugerido(nivel.getNumero());
        return nuevo;
    }

    private void limpiarFormulario() {
        formularioEnEdicion = null;
        formulario.limpiar();
        formulario.setEstado("Listo", PanelFormulario.COLOR_LISTO);
        formulario.enfocarNombre();
    }

    // ============================================================= historial

    private void cargarHistorial() {
        try {
            historial.cargar();
            int descartadas = historial.getGestorArchivos().getFilasDescartadas();
            if (descartadas > 0) {
                error(descartadas + " fila(s) del archivo de historial estaban dañadas y no se cargaron.");
            }
        } catch (IOException ex) {
            error("No se pudo leer el historial guardado:\n" + ex.getMessage());
        }
        refrescarTablas();
    }

    private void editarSeleccionado() {
        FormularioTriaje seleccionado = historialVista.getFormularioSeleccionado();
        if (seleccionado == null || !esPropio(seleccionado) || !puedeReemplazarFormulario()) {
            return;
        }
        formularioEnEdicion = seleccionado;
        formulario.cargarFormulario(seleccionado);
        formulario.setEstado("Editando – corrija y guarde", PanelFormulario.COLOR_INFO);
    }

    private void cambiarEstadoSeleccionado(EstadoAtencion estado) {
        FormularioTriaje seleccionado = historialVista.getFormularioSeleccionado();
        if (seleccionado == null || !esPropio(seleccionado)) {
            return;
        }
        try {
            historial.cambiarEstado(seleccionado.getIdRegistro(), estado);
        } catch (IOException ex) {
            error("No se pudo guardar el cambio de estado:\n" + ex.getMessage());
        }
        refrescarTablas();
    }

    private void verDetalleSeleccionado() {
        FormularioTriaje seleccionado = historialVista.getFormularioSeleccionado();
        if (seleccionado != null) {
            new DialogoDetalle(ventana, seleccionado).setVisible(true);
        }
    }

    private void verDetalleTodos() {
        FormularioTriaje seleccionado = ventana.getPanelTodos().getFormularioSeleccionado();
        if (seleccionado != null) {
            new DialogoDetalle(ventana, seleccionado).setVisible(true);
        }
    }

    // ================================================================ sesión

    /** Actualiza las dos tablas: "Mis pacientes" (solo los propios) y "Todos los pacientes". */
    private void refrescarTablas() {
        historialVista.mostrarFormularios(historial.obtenerDe(usuarioActual));
        ventana.getPanelTodos().mostrarFormularios(historial.obtenerTodos());
    }

    private void aplicarSesion() {
        ventana.mostrarSesion(usuarioActual.getCargo() + ": " + usuarioActual.getNombreVisible());
        ventana.setTitle("VoiceTriage – " + usuarioActual.getNombre());
        formulario.setNombreProfesional(usuarioActual.getNombre());
    }

    /** Protección extra: un profesional solo modifica los ingresos que él registró. */
    private boolean esPropio(FormularioTriaje f) {
        if (Historial.perteneceA(f, usuarioActual)) {
            return true;
        }
        error("Este paciente fue registrado por " + vista.ModeloTablaTriajes.nombreDoctor(f)
                + ".\nSolo quien lo registró puede modificarlo.");
        return false;
    }

    /** Cierra la sesión y vuelve a la ventana de inicio de sesión (para cambiar de profesional). */
    private void cerrarSesion() {
        if (!puedeReemplazarFormulario()) {
            return;
        }
        ventana.setVisible(false);
        PersonalSalud nuevo = sesion.iniciarSesion(null);
        if (nuevo == null) {
            cerrarAplicacion();
            return;
        }
        usuarioActual = nuevo;
        formularioEnEdicion = null;
        formulario.limpiar();
        aplicarSesion();
        refrescarTablas();
        formulario.setEstado("Listo", PanelFormulario.COLOR_LISTO);
        ventana.setVisible(true);
    }

    /** Evita perder datos: si el formulario tiene algo escrito, pregunta antes de reemplazarlo. */
    private boolean puedeReemplazarFormulario() {
        if (hiloDictado != null) {
            error("Detenga el dictado primero.");
            return false;
        }
        boolean vacio = formulario.getNombre().isEmpty() && formulario.getMotivo().isEmpty()
                && formulario.getTranscripcion().isEmpty();
        if (vacio) {
            return true;
        }
        return JOptionPane.showConfirmDialog(ventana,
                "El formulario tiene datos sin guardar. ¿Descartarlos y continuar?",
                "Datos sin guardar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void cerrarAplicacion() {
        if (hiloDictado != null) {
            hiloDictado.detener();
        }
        transcripcion.cerrar();
        ventana.dispose();
        System.exit(0);
    }

    // ============================================================ utilidades

    private Integer numero(String campo, String valor, List<String> errores) {
        if (valor.isEmpty()) {
            return null;
        }
        Integer n = enteroOpcional(valor);
        if (n == null) {
            errores.add(campo + " debe ser un número entero.");
        }
        return n;
    }

    private static Integer enteroOpcional(String valor) {
        try {
            return valor.isEmpty() ? null : Integer.valueOf(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Double decimalOpcional(String valor) {
        try {
            return valor.isEmpty() ? null : Double.valueOf(valor.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String unir(String a, String b) {
        if (a == null || a.isEmpty()) return b == null ? "" : b;
        if (b == null || b.isEmpty()) return a;
        return a + " " + b;
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(ventana, mensaje, "VoiceTriage", JOptionPane.ERROR_MESSAGE);
    }
}
