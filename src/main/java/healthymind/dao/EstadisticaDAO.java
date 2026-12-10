package healthymind.dao;

import healthymind.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EstadisticaDAO {

    public int contarActividadesCompletadas(int idUsuario) {
        return contar("SELECT COUNT(*) FROM usuario_actividad "
                + "WHERE id_usuario = ? AND estado = 'COMPLETADA'", idUsuario);
    }

    public int contarLogros(int idUsuario) {
        return contar("SELECT COUNT(*) FROM usuario_logro WHERE id_usuario = ?", idUsuario);
    }

    private int contar(String sql, int idUsuario) {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            System.out.println("Error en estadísticas: " + e.getMessage());
            return 0;
        }
    }
}
