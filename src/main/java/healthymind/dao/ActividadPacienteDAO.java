package healthymind.dao;

import healthymind.conexion.ConexionBD;
import healthymind.modelo.ActividadPaciente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ActividadPacienteDAO {

    public ActividadPaciente resumen(int idPaciente) {
        ActividadPaciente r = new ActividadPaciente();
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM usuario_actividad WHERE id_usuario = ? AND estado = 'COMPLETADA') AS completadas, "
                + "(SELECT COUNT(*) FROM usuario_actividad WHERE id_usuario = ? AND estado = 'EN_PROGRESO') AS en_progreso, "
                + "(SELECT COUNT(*) FROM sesion_juego WHERE id_usuario = ?) AS sesiones, "
                + "(SELECT MAX(fecha) FROM sesion_juego WHERE id_usuario = ?) AS ultima_sesion, "
                + "(SELECT COUNT(*) FROM foro WHERE id_usuario = ?) AS temas, "
                + "(SELECT COUNT(*) FROM comentario WHERE id_usuario = ?) AS comentarios, "
                + "(SELECT COUNT(*) FROM consulta_mensaje WHERE id_paciente = ? AND id_autor = id_paciente) AS consultas, "
                + "(SELECT MAX(fecha) FROM consulta_mensaje WHERE id_paciente = ?) AS ultima_consulta, "
                + "(SELECT COUNT(*) FROM retroalimentacion WHERE id_paciente = ?) AS retros, "
                + "(SELECT COUNT(*) FROM evaluacion_resultado WHERE id_usuario = ?) AS evaluaciones, "
                + "(SELECT MAX(fecha) FROM evaluacion_resultado WHERE id_usuario = ?) AS ultima_evaluacion";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 1; i <= 11; i++) {
                ps.setInt(i, idPaciente);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    r.setActividadesCompletadas(rs.getInt("completadas"));
                    r.setActividadesEnProgreso(rs.getInt("en_progreso"));
                    r.setSesionesJuego(rs.getInt("sesiones"));
                    r.setUltimaSesion(rs.getTimestamp("ultima_sesion"));
                    r.setTemasForo(rs.getInt("temas"));
                    r.setComentariosForo(rs.getInt("comentarios"));
                    r.setMensajesConsulta(rs.getInt("consultas"));
                    r.setUltimaConsulta(rs.getTimestamp("ultima_consulta"));
                    r.setRetroalimentaciones(rs.getInt("retros"));
                    r.setEvaluaciones(rs.getInt("evaluaciones"));
                    r.setUltimaEvaluacion(rs.getTimestamp("ultima_evaluacion"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al armar el resumen del paciente: " + e.getMessage());
        }
        return r;
    }
}
