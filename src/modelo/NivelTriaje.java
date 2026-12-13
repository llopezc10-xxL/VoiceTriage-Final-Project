/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package modelo;

/**
 * Niveles de triaje I a V con su color de referencia (inspirados en la
 * Resolución 5596 de 2015 del Ministerio de Salud de Colombia).
 *
 * FormularioTriaje guarda el nivel como un int (1-5); este enum solo da el
 * nombre, el color y la descripción para mostrarlos en pantalla.
 * El color se guarda como texto para no acoplar el modelo a Swing/AWT:
 * la vista decide el color real (ver vista.RenderizadorTriaje).
 */
public enum NivelTriaje {

    I(1, "Rojo", "Atención inmediata"),
    II(2, "Naranja", "Emergencia (hasta 30 min)"),
    III(3, "Amarillo", "Urgencia"),
    IV(4, "Verde", "Urgencia menor"),
    V(5, "Azul", "No urgente");

    private final int numero;
    private final String color;
    private final String descripcion;

    NivelTriaje(int numero, String color, String descripcion) {
        this.numero = numero;
        this.color = color;
        this.descripcion = descripcion;
    }

    public int getNumero() {
        return numero;
    }

    public String getColor() {
        return color;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /** Convierte el número guardado en FormularioTriaje (1-5) al enum. Devuelve null si no es válido. */
    public static NivelTriaje desdeNumero(int numero) {
        for (NivelTriaje nivel : values()) {
            if (nivel.numero == numero) {
                return nivel;
            }
        }
        return null;
    }

    /** Ejemplo: "Triaje III - Amarillo" */
    @Override
    public String toString() {
        return "Triaje " + name() + " - " + color;
    }
}
