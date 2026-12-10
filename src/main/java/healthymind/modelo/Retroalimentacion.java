package healthymind.modelo;

import java.sql.Timestamp;

public class Retroalimentacion {

    private int idRetroalimentacion;
    private String profesional;
    private String mensaje;
    private Timestamp fecha;
    private String juego;
    private Integer puntaje;

    public int getIdRetroalimentacion() { return idRetroalimentacion; }
    public void setIdRetroalimentacion(int idRetroalimentacion) { this.idRetroalimentacion = idRetroalimentacion; }

    public String getProfesional() { return profesional; }
    public void setProfesional(String profesional) { this.profesional = profesional; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public Timestamp getFecha() { return fecha; }
    public void setFecha(Timestamp fecha) { this.fecha = fecha; }

    public String getJuego() { return juego; }
    public void setJuego(String juego) { this.juego = juego; }

    public Integer getPuntaje() { return puntaje; }
    public void setPuntaje(Integer puntaje) { this.puntaje = puntaje; }
}
