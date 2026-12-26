package healthymind.dao;

import healthymind.conexion.ConexionBD;
import healthymind.modelo.ConsultaMensaje;
import healthymind.modelo.ResumenConsulta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ConsultaDAO {

    public boolean crear(int idPaciente, int idAutor, String mensaje) {
        String sql = "INSERT INTO consulta_mensaje (id_paciente, id_autor, mensaje) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            ps.setInt(2, idAutor);
            ps.setString(3, mensaje);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al guardar la consulta: " + e.getMessage());
            return false;
        }
    }

    public List<ConsultaMensaje> listar(int idPaciente, int limite) {
        List<ConsultaMensaje> lista = new ArrayList<>();
        String sql = "SELECT * FROM (SELECT m.id_mensaje, m.id_autor, m.mensaje, m.fecha, m.leido, "
                + "u.nombre, u.tipo_usuario FROM consulta_mensaje m "
                + "JOIN usuario u ON u.id_usuario = m.id_autor WHERE m.id_paciente = ? "
                + "ORDER BY m.fecha DESC, m.id_mensaje DESC LIMIT ?) t ORDER BY fecha ASC, id_mensaje ASC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ConsultaMensaje m = new ConsultaMensaje();
                    m.setIdMensaje(rs.getInt("id_mensaje"));
                    m.setIdAutor(rs.getInt("id_autor"));
                    m.setAutor(rs.getString("nombre"));
                    m.setTipoAutor(rs.getString("tipo_usuario"));
                    m.setMensaje(rs.getString("mensaje"));
                    m.setFecha(rs.getTimestamp("fecha"));
                    m.setLeido(rs.getBoolean("leido"));
                    lista.add(m);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar las consultas: " + e.getMessage());
        }
        return lista;
    }

    public void marcarLeidos(int idPaciente, boolean lectorEsPaciente) {
        String sql = "UPDATE consulta_mensaje SET leido = TRUE WHERE id_paciente = ? AND leido = FALSE AND "
                + (lectorEsPaciente ? "id_autor <> id_paciente" : "id_autor = id_paciente");
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al marcar las consultas como leídas: " + e.getMessage());
        }
    }

    public int contarNoLeidasPaciente(int idPaciente) {
        String sql = "SELECT COUNT(*) FROM consulta_mensaje WHERE id_paciente = ? "
                + "AND id_autor <> id_paciente AND leido = FALSE";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al contar las consultas: " + e.getMessage());
            return 0;
        }
    }

    public int contarNoLeidasProfesional(int idProfesional) {
        String sql = "SELECT COUNT(*) FROM consulta_mensaje m JOIN asignacion_paciente a ON a.id_paciente = m.id_paciente "
                + "WHERE a.id_profesional = ? AND m.id_autor = m.id_paciente AND m.leido = FALSE";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProfesional);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al contar las consultas: " + e.getMessage());
            return 0;
        }
    }

    public List<ResumenConsulta> resumenConversaciones(int idProfesional) {
        List<ResumenConsulta> lista = new ArrayList<>();
        String sql = "SELECT u.id_usuario, u.nombre, COUNT(*) AS total, "
                + "SUM(CASE WHEN m.id_autor = m.id_paciente AND m.leido = FALSE THEN 1 ELSE 0 END) AS no_leidos, "
                + "MAX(m.fecha) AS ultima, "
                + "(SELECT mm.mensaje FROM consulta_mensaje mm WHERE mm.id_paciente = u.id_usuario "
                + "ORDER BY mm.fecha DESC, mm.id_mensaje DESC LIMIT 1) AS ultimo "
                + "FROM consulta_mensaje m JOIN usuario u ON u.id_usuario = m.id_paciente "
                + "JOIN asignacion_paciente a ON a.id_paciente = m.id_paciente AND a.id_profesional = ? "
                + "GROUP BY u.id_usuario, u.nombre ORDER BY no_leidos DESC, ultima DESC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProfesional);
            try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ResumenConsulta r = new ResumenConsulta();
                r.setIdPaciente(rs.getInt("id_usuario"));
                r.setNombre(rs.getString("nombre"));
                r.setTotal(rs.getInt("total"));
                r.setNoLeidos(rs.getInt("no_leidos"));
                r.setUltimaFecha(rs.getTimestamp("ultima"));
                r.setUltimoMensaje(rs.getString("ultimo"));
                lista.add(r);
            }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar las conversaciones: " + e.getMessage());
        }
        return lista;
    }
}
