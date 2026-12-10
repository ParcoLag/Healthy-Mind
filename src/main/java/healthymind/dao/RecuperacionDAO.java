package healthymind.dao;

import healthymind.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class RecuperacionDAO {

    public boolean crear(int idUsuario, String tokenHash, int minutosValidez) {
        String invalidar = "UPDATE recuperacion_clave SET usado = TRUE WHERE id_usuario = ? AND usado = FALSE";
        String insertar = "INSERT INTO recuperacion_clave (id_usuario, token_hash, expira) "
                + "VALUES (?, ?, DATE_ADD(NOW(), INTERVAL ? MINUTE))";
        try (Connection con = ConexionBD.obtenerConexion()) {
            try (PreparedStatement ps = con.prepareStatement(invalidar)) {
                ps.setInt(1, idUsuario);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(insertar)) {
                ps.setInt(1, idUsuario);
                ps.setString(2, tokenHash);
                ps.setInt(3, minutosValidez);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al crear la recuperación: " + e.getMessage());
            return false;
        }
    }

    public int buscarUsuarioValido(String tokenHash) {
        String sql = "SELECT id_usuario FROM recuperacion_clave "
                + "WHERE token_hash = ? AND usado = FALSE AND expira > NOW()";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tokenHash);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al validar la recuperación: " + e.getMessage());
            return 0;
        }
    }

    public boolean marcarUsado(String tokenHash) {
        String sql = "UPDATE recuperacion_clave SET usado = TRUE WHERE token_hash = ? AND usado = FALSE";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tokenHash);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al cerrar la recuperación: " + e.getMessage());
            return false;
        }
    }
}
