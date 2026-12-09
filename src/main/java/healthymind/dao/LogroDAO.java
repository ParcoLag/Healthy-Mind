package healthymind.dao;

import healthymind.conexion.ConexionBD;
import healthymind.modelo.Logro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Logros disponibles y los que cada usuario ha desbloqueado. */
public class LogroDAO {

    /**
     * Desbloquea un logro por su nombre.
     * @return true solo si era nuevo (si el usuario ya lo tenía devuelve false)
     */
    public boolean desbloquear(int idUsuario, String nombreLogro) {
        String sql = "INSERT IGNORE INTO usuario_logro (id_usuario, id_logro) "
                + "SELECT ?, id_logro FROM logro WHERE nombre = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setString(2, nombreLogro);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al desbloquear logro: " + e.getMessage());
            return false;
        }
    }

    /** Todos los logros, indicando cuáles tiene el usuario. */
    public List<Logro> listarConEstado(int idUsuario) {
        List<Logro> lista = new ArrayList<>();
        String sql = "SELECT l.id_logro, l.nombre, l.descripcion, ul.fecha_desbloqueo "
                + "FROM logro l LEFT JOIN usuario_logro ul "
                + "ON ul.id_logro = l.id_logro AND ul.id_usuario = ? ORDER BY l.id_logro";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Logro l = new Logro();
                    l.setIdLogro(rs.getInt("id_logro"));
                    l.setNombre(rs.getString("nombre"));
                    l.setDescripcion(rs.getString("descripcion"));
                    l.setFechaDesbloqueo(rs.getTimestamp("fecha_desbloqueo"));
                    lista.add(l);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar logros: " + e.getMessage());
        }
        return lista;
    }
}
