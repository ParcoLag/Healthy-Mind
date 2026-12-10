package healthymind.modelo;

import java.sql.Timestamp;

public class Foro {

    public static final String ABIERTO = "ABIERTO";
    public static final String CERRADO = "CERRADO";

    private int idForo;
    private String titulo;
    private String descripcion;
    private Timestamp fechaCreacion;
    private String estado;
    private int idUsuario;
    private String autor;
    private int totalComentarios;

    public int getIdForo() { return idForo; }
    public void setIdForo(int idForo) { this.idForo = idForo; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Timestamp getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Timestamp fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public int getTotalComentarios() { return totalComentarios; }
    public void setTotalComentarios(int totalComentarios) { this.totalComentarios = totalComentarios; }

    public boolean isCerrado() { return CERRADO.equals(estado); }
}
