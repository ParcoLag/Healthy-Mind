package healthymind.modelo;

import java.sql.Timestamp;

public class ResultadoEvaluacion {

    private int idResultado;
    private int idUsuario;
    private int idTest;
    private String codigoTest;
    private String nombreTest;
    private int puntaje;
    private int puntajeMax;
    private String nivel;
    private boolean alerta;
    private Timestamp fecha;

    public int getIdResultado() { return idResultado; }
    public void setIdResultado(int idResultado) { this.idResultado = idResultado; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public int getIdTest() { return idTest; }
    public void setIdTest(int idTest) { this.idTest = idTest; }

    public String getCodigoTest() { return codigoTest; }
    public void setCodigoTest(String codigoTest) { this.codigoTest = codigoTest; }

    public String getNombreTest() { return nombreTest; }
    public void setNombreTest(String nombreTest) { this.nombreTest = nombreTest; }

    public int getPuntaje() { return puntaje; }
    public void setPuntaje(int puntaje) { this.puntaje = puntaje; }

    public int getPuntajeMax() { return puntajeMax; }
    public void setPuntajeMax(int puntajeMax) { this.puntajeMax = puntajeMax; }

    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }

    public boolean isAlerta() { return alerta; }
    public void setAlerta(boolean alerta) { this.alerta = alerta; }

    public Timestamp getFecha() { return fecha; }
    public void setFecha(Timestamp fecha) { this.fecha = fecha; }
}
