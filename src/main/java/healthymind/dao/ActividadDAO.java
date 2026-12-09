package healthymind.dao;

import healthymind.conexion.ConexionBD;
import healthymind.modelo.Actividad;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Consultas de actividades y del avance de cada usuario (tablas actividad y usuario_actividad).
 */
public class ActividadDAO {

    /** Actividades activas, con el estado que tiene el usuario en cada una. */
    public List<Actividad> listarParaUsuario(int idUsuario) {
        List<Actividad> lista = new ArrayList<>();
        String sql = "SELECT a.id_actividad, a.titulo, a.descripcion, a.tiempo, c.nombre AS categoria, "
                + "(SELECT ua.estado FROM usuario_actividad ua "
                + "  WHERE ua.id_usuario = ? AND ua.id_actividad = a.id_actividad "
                + "  ORDER BY (ua.estado = 'COMPLETADA') DESC LIMIT 1) AS estado_usuario "
                + "FROM actividad a JOIN categoria c ON c.id_categoria = a.id_categoria "
                + "WHERE a.estado = 'ACTIVA' ORDER BY a.id_actividad";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Actividad a = new Actividad();
                    a.setIdActividad(rs.getInt("id_actividad"));
                    a.setTitulo(rs.getString("titulo"));
                    a.setDescripcion(rs.getString("descripcion"));
                    a.setTiempo(rs.getDouble("tiempo"));
                    a.setCategoria(rs.getString("categoria"));
                    a.setEstadoUsuario(rs.getString("estado_usuario"));
                    lista.add(a);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar actividades: " + e.getMessage());
        }
        return lista;
    }

    /** El usuario comienza una actividad (si ya la tenía registrada no hace nada). */
    public boolean comenzar(int idUsuario, int idActividad) {
        String sql = "INSERT INTO usuario_actividad (id_usuario, id_actividad) "
                + "SELECT ?, ? FROM DUAL "
                + "WHERE NOT EXISTS (SELECT 1 FROM usuario_actividad WHERE id_usuario = ? AND id_actividad = ?) "
                + "AND EXISTS (SELECT 1 FROM actividad WHERE id_actividad = ? AND estado = 'ACTIVA')";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, idActividad);
            ps.setInt(3, idUsuario);
            ps.setInt(4, idActividad);
            ps.setInt(5, idActividad);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al comenzar actividad: " + e.getMessage());
            return false;
        }
    }

    /** Marca como completada una actividad que el usuario tenía en progreso. */
    public boolean completar(int idUsuario, int idActividad) {
        String sql = "UPDATE usuario_actividad SET estado = 'COMPLETADA', resultado = 'Completada' "
                + "WHERE id_usuario = ? AND id_actividad = ? AND estado = 'EN_PROGRESO'";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, idActividad);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al completar actividad: " + e.getMessage());
            return false;
        }
    }
}
