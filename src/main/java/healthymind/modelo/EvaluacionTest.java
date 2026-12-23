package healthymind.modelo;

import java.util.ArrayList;
import java.util.List;

public class EvaluacionTest {

    private int idTest;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String instrucciones;
    private String fuente;
    private List<EvaluacionPregunta> preguntas = new ArrayList<>();
    private List<EvaluacionOpcion> opciones = new ArrayList<>();

    public int getIdTest() { return idTest; }
    public void setIdTest(int idTest) { this.idTest = idTest; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getInstrucciones() { return instrucciones; }
    public void setInstrucciones(String instrucciones) { this.instrucciones = instrucciones; }

    public String getFuente() { return fuente; }
    public void setFuente(String fuente) { this.fuente = fuente; }

    public List<EvaluacionPregunta> getPreguntas() { return preguntas; }
    public void setPreguntas(List<EvaluacionPregunta> preguntas) { this.preguntas = preguntas; }

    public List<EvaluacionOpcion> getOpciones() { return opciones; }
    public void setOpciones(List<EvaluacionOpcion> opciones) { this.opciones = opciones; }
}
