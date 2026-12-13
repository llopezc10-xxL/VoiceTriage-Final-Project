/*
 * VoiceTriage - Proyecto Final de Programación Orientada a Objetos
 * Universidad de Cartagena
 *
 * Integrantes: Luis Ricardo López Castro, William Junior Mosquera Gullioso
 */
package logica.analisis;

/**
 * Resultado del AnalizadorTexto: los datos que se lograron identificar en el dictado.
 *
 * Todos los campos pueden ser null: significa que el dato no se dictó o no se
 * entendió, y el profesional debe completarlo a mano en el formulario.
 * Se usan tipos envoltorio (Integer, Double) justamente para poder representar "vacío".
 */
public class DatosExtraidos {

    private String nombre;
    private Integer edad;
    private String documento;
    private String sexo;
    private String eps;

    private Integer presionSistolica;
    private Integer presionDiastolica;
    private Integer frecuenciaCardiaca;
    private Double temperatura;
    private Integer saturacionOxigeno;
    private Integer escalaDolor;

    private String motivoConsulta;
    private String textoNormalizado = "";   // Texto en minúsculas y con cifras, útil para el clasificador

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Integer getEdad() { return edad; }
    public void setEdad(Integer edad) { this.edad = edad; }

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }

    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }

    public String getEps() { return eps; }
    public void setEps(String eps) { this.eps = eps; }

    public Integer getPresionSistolica() { return presionSistolica; }
    public void setPresionSistolica(Integer presionSistolica) { this.presionSistolica = presionSistolica; }

    public Integer getPresionDiastolica() { return presionDiastolica; }
    public void setPresionDiastolica(Integer presionDiastolica) { this.presionDiastolica = presionDiastolica; }

    public Integer getFrecuenciaCardiaca() { return frecuenciaCardiaca; }
    public void setFrecuenciaCardiaca(Integer frecuenciaCardiaca) { this.frecuenciaCardiaca = frecuenciaCardiaca; }

    public Double getTemperatura() { return temperatura; }
    public void setTemperatura(Double temperatura) { this.temperatura = temperatura; }

    public Integer getSaturacionOxigeno() { return saturacionOxigeno; }
    public void setSaturacionOxigeno(Integer saturacionOxigeno) { this.saturacionOxigeno = saturacionOxigeno; }

    public Integer getEscalaDolor() { return escalaDolor; }
    public void setEscalaDolor(Integer escalaDolor) { this.escalaDolor = escalaDolor; }

    public String getMotivoConsulta() { return motivoConsulta; }
    public void setMotivoConsulta(String motivoConsulta) { this.motivoConsulta = motivoConsulta; }

    public String getTextoNormalizado() { return textoNormalizado; }
    public void setTextoNormalizado(String textoNormalizado) {
        this.textoNormalizado = textoNormalizado == null ? "" : textoNormalizado;
    }

    @Override
    public String toString() {
        return "DatosExtraidos{nombre=" + nombre + ", edad=" + edad + ", documento=" + documento
                + ", sexo=" + sexo + ", eps=" + eps + ", PA=" + presionSistolica + "/" + presionDiastolica
                + ", FC=" + frecuenciaCardiaca + ", T=" + temperatura + ", SpO2=" + saturacionOxigeno
                + ", dolor=" + escalaDolor + ", motivo=" + motivoConsulta + "}";
    }
}
