package healthymind.modelo;

import java.sql.Timestamp;

/** Un logro y si el usuario ya lo desbloqueó (fechaDesbloqueo != null). */
public class Logro {

    private int idLogro;
    private String nombre;
    private String descripcion;
    private Timestamp fechaDesbloqueo;

    public int getIdLogro() { return idLogro; }
    public void setIdLogro(int idLogro) { this.idLogro = idLogro; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Timestamp getFechaDesbloqueo() { return fechaDesbloqueo; }
    public void setFechaDesbloqueo(Timestamp fechaDesbloqueo) { this.fechaDesbloqueo = fechaDesbloqueo; }

    public boolean isDesbloqueado() { return fechaDesbloqueo != null; }
}
