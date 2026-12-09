package healthymind.dao;

import healthymind.conexion.ConexionBD;
import healthymind.modelo.Notificacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Notificaciones de cada usuario (tabla notificacion). */
public class NotificacionDAO {

    public boolean crear(int idUsuario, String mensaje) {
        String sql = "INSERT INTO notificacion (mensaje, id_usuario) VALUES (?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, mensaje);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al crear notificación: " + e.getMessage());
            return false;
        }
    }

    public List<Notificacion> listar(int idUsuario) {
        List<Notificacion> lista = new ArrayList<>();
        String sql = "SELECT id_notificacion, mensaje, fecha, leida FROM notificacion "
                + "WHERE id_usuario = ? ORDER BY fecha DESC, id_notificacion DESC LIMIT 50";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Notificacion n = new Notificacion();
                    n.setIdNotificacion(rs.getInt("id_notificacion"));
                    n.setMensaje(rs.getString("mensaje"));
                    n.setFecha(rs.getTimestamp("fecha"));
                    n.setLeida(rs.getBoolean("leida"));
                    lista.add(n);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar notificaciones: " + e.getMessage());
        }
        return lista;
    }

    public int contarNoLeidas(int idUsuario) {
        String sql = "SELECT COUNT(*) FROM notificacion WHERE id_usuario = ? AND leida = FALSE";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al contar notificaciones: " + e.getMessage());
            return 0;
        }
    }

    public void marcarTodasLeidas(int idUsuario) {
        String sql = "UPDATE notificacion SET leida = TRUE WHERE id_usuario = ? AND leida = FALSE";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al marcar notificaciones: " + e.getMessage());
        }
    }
}
