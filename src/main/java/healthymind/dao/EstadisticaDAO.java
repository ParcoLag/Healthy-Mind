package healthymind.dao;

import healthymind.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Consultas de resumen para la pantalla de inicio del usuario.
 */
public class EstadisticaDAO {

    /** Cantidad de actividades que el usuario ha completado. */
    public int contarActividadesCompletadas(int idUsuario) {
        return contar("SELECT COUNT(*) FROM usuario_actividad "
                + "WHERE id_usuario = ? AND estado = 'COMPLETADA'", idUsuario);
    }

    /** Cantidad de logros que el usuario ha desbloqueado. */
    public int contarLogros(int idUsuario) {
        return contar("SELECT COUNT(*) FROM usuario_logro WHERE id_usuario = ?", idUsuario);
    }

    // Ejecuta una consulta COUNT con el id del usuario como único parámetro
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
