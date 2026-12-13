/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Documento clínico del triaje que consolida al Paciente, al PersonalSalud
 * y compone los SignosVitales capturados mediante dictado por voz.
 */
public class FormularioTriaje {

    private LocalDateTime fechaHoraRegistro;
    private Paciente paciente;
    private PersonalSalud personalSalud;
    private SignosVitales signosVitales;
    private String motivoConsulta;
    private String textoTranscritoOriginal;
    private int nivelTriajeSugerido; // Prioridad de 1 a 5
    private boolean confirmado;
    private int idRegistro;                 // Consecutivo interno del historial (un mismo documento puede consultar varias veces)
    private EstadoAtencion estado;          // Pendiente o Revisado / Atendido

    public FormularioTriaje(Paciente paciente, PersonalSalud personalSalud) {
        this.fechaHoraRegistro = LocalDateTime.now();
        this.paciente = paciente;
        this.personalSalud = personalSalud;
        // Composición: los signos vitales se crean a partir de este apartado, ya que forman parte del formulario de triaje.
        this.signosVitales = new SignosVitales();
        this.confirmado = false;
        this.estado = EstadoAtencion.PENDIENTE;
    }

    public int getIdRegistro() {
        return idRegistro;
    }

    public void setIdRegistro(int idRegistro) {
        this.idRegistro = idRegistro;
    }

    public EstadoAtencion getEstado() {
        return estado;
    }

    public void setEstado(EstadoAtencion estado) {
        this.estado = (estado != null) ? estado : EstadoAtencion.PENDIENTE;
    }

    /** Usado al recuperar el historial desde archivo, para conservar la hora de ingreso original. */
    public void setFechaHoraRegistro(LocalDateTime fechaHoraRegistro) {
        if (fechaHoraRegistro != null) {
            this.fechaHoraRegistro = fechaHoraRegistro;
        }
    }

    public LocalDateTime getFechaHoraRegistro() {
        return fechaHoraRegistro;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public PersonalSalud getPersonalSalud() {
        return personalSalud;
    }

    public void setPersonalSalud(PersonalSalud personalSalud) {
        this.personalSalud = personalSalud;
    }

    public SignosVitales getSignosVitales() {
        return signosVitales;
    }

    public void setSignosVitales(SignosVitales signosVitales) {
        this.signosVitales = signosVitales;
    }

    public String getMotivoConsulta() {
        return motivoConsulta;
    }

    public void setMotivoConsulta(String motivoConsulta) {
        this.motivoConsulta = motivoConsulta;
    }

    public String getTextoTranscritoOriginal() {
        return textoTranscritoOriginal;
    }

    public void setTextoTranscritoOriginal(String textoTranscritoOriginal) {
        this.textoTranscritoOriginal = textoTranscritoOriginal;
    }

    public int getNivelTriajeSugerido() {
        return nivelTriajeSugerido;
    }

    public void setNivelTriajeSugerido(int nivelTriajeSugerido) {
        if (nivelTriajeSugerido >= 1 && nivelTriajeSugerido <= 5) {
            this.nivelTriajeSugerido = nivelTriajeSugerido;
        } else {
            throw new IllegalArgumentException("El nivel de triaje debe ser entre 1 y 5.");
        }
    }

    public boolean isConfirmado() {
        return confirmado;
    }

    public void confirmarFormulario() {
        this.confirmado = true;
    }

    public String generarResumenFormulario() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return "==================================================\n" +
               "          FORMULARIO DE TRIAJE - URGENCIAS        \n" +
               "==================================================\n" +
               "Fecha/Hora : " + fechaHoraRegistro.format(formato) + "\n" +
               "Atendido por: " + (personalSalud != null
                        ? personalSalud.getNombre() + " - " + personalSalud.getCargo()
                          + (personalSalud.getEspecialidad() != null ? " / " + personalSalud.getEspecialidad() : "")
                          + (personalSalud.getRegistroProfesional() != null ? " (Reg. " + personalSalud.getRegistroProfesional() + ")" : "")
                        : "Sin asignar") + "\n" +
               "--------------------------------------------------\n" +
               (paciente != null ? paciente.obtenerResumenPerfil() : "Paciente: Pendiente") + "\n" +
               "Motivo     : " + motivoConsulta + "\n" +
               "Signos     : " + signosVitales.toString() + "\n" +
               "--------------------------------------------------\n" +
               "Dictado Voz: \"" + textoTranscritoOriginal + "\"\n" +
               "TRIAJE SUGERIDO: " + (NivelTriaje.desdeNumero(nivelTriajeSugerido) != null
                        ? NivelTriaje.desdeNumero(nivelTriajeSugerido) + " (" + NivelTriaje.desdeNumero(nivelTriajeSugerido).getDescripcion() + ")"
                        : "Sin asignar") + "\n" +
               "Atención   : " + estado + "\n" +
               "Estado     : " + (confirmado ? "CONFIRMADO" : "PENDIENTE DE REVISIÓN") + "\n" +
               "==================================================";
    }
}