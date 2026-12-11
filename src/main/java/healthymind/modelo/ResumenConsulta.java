package healthymind.modelo;

import java.sql.Timestamp;

public class ResumenConsulta {

    private int idPaciente;
    private String nombre;
    private int total;
    private int noLeidos;
    private Timestamp ultimaFecha;
    private String ultimoMensaje;

    public int getIdPaciente() { return idPaciente; }
    public void setIdPaciente(int idPaciente) { this.idPaciente = idPaciente; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public int getNoLeidos() { return noLeidos; }
    public void setNoLeidos(int noLeidos) { this.noLeidos = noLeidos; }

    public Timestamp getUltimaFecha() { return ultimaFecha; }
    public void setUltimaFecha(Timestamp ultimaFecha) { this.ultimaFecha = ultimaFecha; }

    public String getUltimoMensaje() { return ultimoMensaje; }
    public void setUltimoMensaje(String ultimoMensaje) { this.ultimoMensaje = ultimoMensaje; }
}
