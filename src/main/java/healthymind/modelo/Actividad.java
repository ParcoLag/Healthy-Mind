package healthymind.modelo;

/**
 * Actividad de bienestar que el usuario puede realizar.
 * estadoUsuario es null si el usuario aún no la ha comenzado.
 */
public class Actividad {

    private int idActividad;
    private String titulo;
    private String descripcion;
    private double tiempo;            // minutos
    private String categoria;
    private String estadoUsuario;     // null, EN_PROGRESO o COMPLETADA

    public int getIdActividad() { return idActividad; }
    public void setIdActividad(int idActividad) { this.idActividad = idActividad; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public double getTiempo() { return tiempo; }
    public void setTiempo(double tiempo) { this.tiempo = tiempo; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getEstadoUsuario() { return estadoUsuario; }
    public void setEstadoUsuario(String estadoUsuario) { this.estadoUsuario = estadoUsuario; }
}
