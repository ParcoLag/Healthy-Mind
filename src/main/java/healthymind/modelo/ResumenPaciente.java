package healthymind.modelo;

import java.sql.Timestamp;

public class ResumenPaciente {

    private int idUsuario;
    private String nombre;
    private String correo;
    private String categoriaEdad;
    private int totalSesiones;
    private Timestamp ultimaSesion;

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getCategoriaEdad() { return categoriaEdad; }
    public void setCategoriaEdad(String categoriaEdad) { this.categoriaEdad = categoriaEdad; }

    public int getTotalSesiones() { return totalSesiones; }
    public void setTotalSesiones(int totalSesiones) { this.totalSesiones = totalSesiones; }

    public Timestamp getUltimaSesion() { return ultimaSesion; }
    public void setUltimaSesion(Timestamp ultimaSesion) { this.ultimaSesion = ultimaSesion; }
}
