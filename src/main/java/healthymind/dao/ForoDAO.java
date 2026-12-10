package healthymind.dao;

import healthymind.conexion.ConexionBD;
import healthymind.modelo.Comentario;
import healthymind.modelo.Foro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ForoDAO {

    private static final String CONSULTA_TEMA = "SELECT f.id_foro, f.titulo, f.descripcion, f.fecha_creacion, "
            + "f.estado, f.id_usuario, u.nombre AS autor, "
            + "(SELECT COUNT(*) FROM comentario c WHERE c.id_foro = f.id_foro) AS total "
            + "FROM foro f JOIN usuario u ON u.id_usuario = f.id_usuario ";

    public List<Foro> listar() {
        List<Foro> lista = new ArrayList<>();
        String sql = CONSULTA_TEMA + "ORDER BY f.fecha_creacion DESC, f.id_foro DESC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearTema(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar temas: " + e.getMessage());
        }
        return lista;
    }

    public Foro buscar(int idForo) {
        String sql = CONSULTA_TEMA + "WHERE f.id_foro = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idForo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearTema(rs) : null;
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar tema: " + e.getMessage());
            return null;
        }
    }

    public int crear(String titulo, String descripcion, int idUsuario) {
        String sql = "INSERT INTO foro (titulo, descripcion, id_usuario) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, titulo);
            ps.setString(2, descripcion);
            ps.setInt(3, idUsuario);
            if (ps.executeUpdate() == 0) {
                return 0;
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                return claves.next() ? claves.getInt(1) : 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al crear tema: " + e.getMessage());
            return 0;
        }
    }

    public boolean cambiarEstado(int idForo, String estado) {
        String sql = "UPDATE foro SET estado = ? WHERE id_foro = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, idForo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al cambiar estado del tema: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int idForo) {
        return ejecutar("DELETE FROM foro WHERE id_foro = ?", idForo);
    }

    public List<Comentario> comentarios(int idForo) {
        List<Comentario> lista = new ArrayList<>();
        String sql = "SELECT c.id_comentario, c.contenido, c.fecha, c.id_usuario, c.id_foro, "
                + "u.nombre, u.tipo_usuario FROM comentario c "
                + "JOIN usuario u ON u.id_usuario = c.id_usuario "
                + "WHERE c.id_foro = ? ORDER BY c.fecha, c.id_comentario";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idForo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearComentario(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar comentarios: " + e.getMessage());
        }
        return lista;
    }

    public Comentario buscarComentario(int idComentario) {
        String sql = "SELECT c.id_comentario, c.contenido, c.fecha, c.id_usuario, c.id_foro, "
                + "u.nombre, u.tipo_usuario FROM comentario c "
                + "JOIN usuario u ON u.id_usuario = c.id_usuario WHERE c.id_comentario = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idComentario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearComentario(rs) : null;
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar comentario: " + e.getMessage());
            return null;
        }
    }

    public boolean agregarComentario(int idForo, int idUsuario, String contenido) {
        String sql = "INSERT INTO comentario (contenido, id_usuario, id_foro) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, contenido);
            ps.setInt(2, idUsuario);
            ps.setInt(3, idForo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al comentar: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarComentario(int idComentario) {
        return ejecutar("DELETE FROM comentario WHERE id_comentario = ?", idComentario);
    }

    private boolean ejecutar(String sql, int id) {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error en el foro: " + e.getMessage());
            return false;
        }
    }

    private Foro mapearTema(ResultSet rs) throws SQLException {
        Foro f = new Foro();
        f.setIdForo(rs.getInt("id_foro"));
        f.setTitulo(rs.getString("titulo"));
        f.setDescripcion(rs.getString("descripcion"));
        f.setFechaCreacion(rs.getTimestamp("fecha_creacion"));
        f.setEstado(rs.getString("estado"));
        f.setIdUsuario(rs.getInt("id_usuario"));
        f.setAutor(rs.getString("autor"));
        f.setTotalComentarios(rs.getInt("total"));
        return f;
    }

    private Comentario mapearComentario(ResultSet rs) throws SQLException {
        Comentario c = new Comentario();
        c.setIdComentario(rs.getInt("id_comentario"));
        c.setContenido(rs.getString("contenido"));
        c.setFecha(rs.getTimestamp("fecha"));
        c.setIdUsuario(rs.getInt("id_usuario"));
        c.setIdForo(rs.getInt("id_foro"));
        c.setAutor(rs.getString("nombre"));
        c.setTipoAutor(rs.getString("tipo_usuario"));
        return c;
    }
}
