package healthymind.modelo;

import java.sql.Timestamp;

/** Una sesión de juego guardada (una fila de sesion_juego). */
public class SesionJuego {

    private int idSesion;
    private String juego;
    private int puntaje;
    private int duracionSeg;
    private String detalle;
    private Timestamp fecha;

    public int getIdSesion() { return idSesion; }
    public void setIdSesion(int idSesion) { this.idSesion = idSesion; }

    public String getJuego() { return juego; }
    public void setJuego(String juego) { this.juego = juego; }

    public int getPuntaje() { return puntaje; }
    public void setPuntaje(int puntaje) { this.puntaje = puntaje; }

    public int getDuracionSeg() { return duracionSeg; }
    public void setDuracionSeg(int duracionSeg) { this.duracionSeg = duracionSeg; }

    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }

    public Timestamp getFecha() { return fecha; }
    public void setFecha(Timestamp fecha) { this.fecha = fecha; }
}
