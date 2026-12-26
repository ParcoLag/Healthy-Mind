package healthymind.dao;

import healthymind.conexion.ConexionBD;
import healthymind.modelo.ResumenPaciente;
import healthymind.modelo.Retroalimentacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class RetroalimentacionDAO {

    public boolean crear(int idProfesional, int idPaciente, int idSesion, String mensaje) {
        String sql = "INSERT INTO retroalimentacion (id_profesional, id_paciente, id_sesion, mensaje) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProfesional);
            ps.setInt(2, idPaciente);
            if (idSesion > 0) {
                ps.setInt(3, idSesion);
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, mensaje);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al guardar la retroalimentación: " + e.getMessage());
            return false;
        }
    }

    public List<Retroalimentacion> listarPorPaciente(int idPaciente, int limite) {
        List<Retroalimentacion> lista = new ArrayList<>();
        String sql = "SELECT r.id_retroalimentacion, r.mensaje, r.fecha, p.nombre AS profesional, "
                + "a.titulo AS juego, s.puntaje "
                + "FROM retroalimentacion r "
                + "JOIN usuario p ON p.id_usuario = r.id_profesional "
                + "LEFT JOIN sesion_juego s ON s.id_sesion = r.id_sesion "
                + "LEFT JOIN actividad a ON a.id_actividad = s.id_actividad "
                + "WHERE r.id_paciente = ? ORDER BY r.fecha DESC, r.id_retroalimentacion DESC LIMIT ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Retroalimentacion r = new Retroalimentacion();
                    r.setIdRetroalimentacion(rs.getInt("id_retroalimentacion"));
                    r.setMensaje(rs.getString("mensaje"));
                    r.setFecha(rs.getTimestamp("fecha"));
                    r.setProfesional(rs.getString("profesional"));
                    r.setJuego(rs.getString("juego"));
                    int puntaje = rs.getInt("puntaje");
                    r.setPuntaje(rs.wasNull() ? null : puntaje);
                    lista.add(r);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar retroalimentaciones: " + e.getMessage());
        }
        return lista;
    }

    public List<ResumenPaciente> resumenPacientes(int idProfesional) {
        List<ResumenPaciente> lista = new ArrayList<>();
        String sql = "SELECT u.id_usuario, u.nombre, u.correo, u.categoria_edad, "
                + "COUNT(s.id_sesion) AS total, MAX(s.fecha) AS ultima "
                + "FROM usuario u JOIN asignacion_paciente a ON a.id_paciente = u.id_usuario AND a.id_profesional = ? "
                + "LEFT JOIN sesion_juego s ON s.id_usuario = u.id_usuario "
                + "WHERE u.tipo_usuario = 'PACIENTE' "
                + "GROUP BY u.id_usuario, u.nombre, u.correo, u.categoria_edad "
                + "ORDER BY ultima DESC, u.nombre";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProfesional);
            try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ResumenPaciente r = new ResumenPaciente();
                r.setIdUsuario(rs.getInt("id_usuario"));
                r.setNombre(rs.getString("nombre"));
                r.setCorreo(rs.getString("correo"));
                r.setCategoriaEdad(rs.getString("categoria_edad"));
                r.setTotalSesiones(rs.getInt("total"));
                r.setUltimaSesion(rs.getTimestamp("ultima"));
                lista.add(r);
            }
            }
        } catch (SQLException e) {
            System.out.println("Error al resumir pacientes: " + e.getMessage());
        }
        return lista;
    }
}
