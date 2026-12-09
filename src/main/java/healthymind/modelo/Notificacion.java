package healthymind.modelo;

import java.sql.Timestamp;

/** Mensaje para el usuario (tabla notificacion). */
public class Notificacion {

    private int idNotificacion;
    private String mensaje;
    private Timestamp fecha;
    private boolean leida;

    public int getIdNotificacion() { return idNotificacion; }
    public void setIdNotificacion(int idNotificacion) { this.idNotificacion = idNotificacion; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public Timestamp getFecha() { return fecha; }
    public void setFecha(Timestamp fecha) { this.fecha = fecha; }

    public boolean isLeida() { return leida; }
    public void setLeida(boolean leida) { this.leida = leida; }
}
