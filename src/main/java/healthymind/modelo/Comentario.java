package healthymind.modelo;

import java.sql.Timestamp;

public class Comentario {

    private int idComentario;
    private String contenido;
    private Timestamp fecha;
    private int idUsuario;
    private int idForo;
    private String autor;
    private String tipoAutor;

    public int getIdComentario() { return idComentario; }
    public void setIdComentario(int idComentario) { this.idComentario = idComentario; }

    public String getContenido() { return contenido; }
    public void setContenido(String contenido) { this.contenido = contenido; }

    public Timestamp getFecha() { return fecha; }
    public void setFecha(Timestamp fecha) { this.fecha = fecha; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public int getIdForo() { return idForo; }
    public void setIdForo(int idForo) { this.idForo = idForo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getTipoAutor() { return tipoAutor; }
    public void setTipoAutor(String tipoAutor) { this.tipoAutor = tipoAutor; }
}
