package healthymind.modelo;

public class EvaluacionPregunta {

    private int idPregunta;
    private int orden;
    private String texto;
    private boolean inversa;

    public int getIdPregunta() { return idPregunta; }
    public void setIdPregunta(int idPregunta) { this.idPregunta = idPregunta; }

    public int getOrden() { return orden; }
    public void setOrden(int orden) { this.orden = orden; }

    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }

    public boolean isInversa() { return inversa; }
    public void setInversa(boolean inversa) { this.inversa = inversa; }
}
