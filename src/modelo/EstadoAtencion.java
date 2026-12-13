/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package modelo;

/**
 * Estado de atención de un paciente dentro del historial de triaje.
 * Permite al personal de salud marcar en la tabla quién ya fue revisado.
 */
public enum EstadoAtencion {

    PENDIENTE("Pendiente"),
    ATENDIDO("Revisado / Atendido");

    private final String etiqueta;

    EstadoAtencion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
