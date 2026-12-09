package healthymind.dao;

import healthymind.conexion.ConexionBD;
import healthymind.modelo.Comparativa;
import healthymind.modelo.SesionJuego;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Sesiones de juego: guardado, historial y consultas para comparar resultados.
 */
public class JuegoDAO {

    /** Id de la actividad con ese título (0 si no existe). */
    public int idActividadPorTitulo(String titulo) {
        String sql = "SELECT id_actividad FROM actividad WHERE titulo = ? LIMIT 1";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, titulo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar actividad: " + e.getMessage());
            return 0;
        }
    }

    /** Guarda una sesión terminada. */
    public boolean guardarSesion(int idUsuario, int idActividad, int puntaje, int duracionSeg, String detalle) {
        String sql = "INSERT INTO sesion_juego (id_usuario, id_actividad, puntaje, duracion_seg, detalle) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idActividad);
            ps.setInt(3, puntaje);
            ps.setInt(4, duracionSeg);
            ps.setString(5, detalle);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al guardar sesión: " + e.getMessage());
            return false;
        }
    }

    /** Deja la actividad del usuario como COMPLETADA (la crea si no existía). */
    public void marcarCompletada(int idUsuario, int idActividad) {
        String actualizar = "UPDATE usuario_actividad SET estado = 'COMPLETADA', resultado = 'Completada' "
                + "WHERE id_usuario = ? AND id_actividad = ?";
        String insertar = "INSERT INTO usuario_actividad (id_usuario, id_actividad, estado, resultado) "
                + "VALUES (?, ?, 'COMPLETADA', 'Completada')";
        try (Connection con = ConexionBD.obtenerConexion()) {
            int filas;
            try (PreparedStatement ps = con.prepareStatement(actualizar)) {
                ps.setInt(1, idUsuario);
                ps.setInt(2, idActividad);
                filas = ps.executeUpdate();
            }
            if (filas == 0) {
                try (PreparedStatement ps = con.prepareStatement(insertar)) {
                    ps.setInt(1, idUsuario);
                    ps.setInt(2, idActividad);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al marcar completada: " + e.getMessage());
        }
    }

    /** Mejor puntaje del usuario en una actividad (0 si no ha jugado). */
    public int mejorPuntaje(int idUsuario, int idActividad) {
        return consultaEntera("SELECT COALESCE(MAX(puntaje), 0) FROM sesion_juego "
                + "WHERE id_usuario = ? AND id_actividad = ?", idUsuario, idActividad);
    }

    /** Cuántas sesiones lleva el usuario en una actividad. */
    public int contarSesionesJuego(int idUsuario, int idActividad) {
        return consultaEntera("SELECT COUNT(*) FROM sesion_juego "
                + "WHERE id_usuario = ? AND id_actividad = ?", idUsuario, idActividad);
    }

    /** Cuántas sesiones lleva el usuario en total. */
    public int contarSesiones(int idUsuario) {
        return consultaEntera("SELECT COUNT(*) FROM sesion_juego WHERE id_usuario = ?", idUsuario);
    }

    /** Cuántos juegos distintos ha jugado el usuario. */
    public int contarJuegosDistintos(int idUsuario) {
        return consultaEntera("SELECT COUNT(DISTINCT id_actividad) FROM sesion_juego "
                + "WHERE id_usuario = ?", idUsuario);
    }

    /** Puntaje de la sesión más reciente de una actividad (-1 si no hay). */
    public int ultimoPuntaje(int idUsuario, int idActividad) {
        List<Integer> p = ultimosPuntajes(idUsuario, idActividad, 1);
        return p.isEmpty() ? -1 : p.get(0);
    }

    /** Puntajes más recientes primero. */
    public List<Integer> ultimosPuntajes(int idUsuario, int idActividad, int limite) {
        List<Integer> lista = new ArrayList<>();
        String sql = "SELECT puntaje FROM sesion_juego WHERE id_usuario = ? AND id_actividad = ? "
                + "ORDER BY fecha DESC, id_sesion DESC LIMIT ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idActividad);
            ps.setInt(3, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al leer puntajes: " + e.getMessage());
        }
        return lista;
    }

    /** Días distintos (más reciente primero) en los que el usuario jugó. */
    public List<LocalDate> diasConActividad(int idUsuario) {
        List<LocalDate> dias = new ArrayList<>();
        String sql = "SELECT DISTINCT DATE(fecha) AS dia FROM sesion_juego "
                + "WHERE id_usuario = ? ORDER BY dia DESC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    dias.add(rs.getDate("dia").toLocalDate());
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al leer días: " + e.getMessage());
        }
        return dias;
    }

    /** Últimas sesiones del usuario (todas las actividades), la más reciente primero. */
    public List<SesionJuego> historial(int idUsuario, int limite) {
        List<SesionJuego> lista = new ArrayList<>();
        String sql = "SELECT s.id_sesion, a.titulo, s.puntaje, s.duracion_seg, s.detalle, s.fecha "
                + "FROM sesion_juego s JOIN actividad a ON a.id_actividad = s.id_actividad "
                + "WHERE s.id_usuario = ? ORDER BY s.fecha DESC, s.id_sesion DESC LIMIT ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SesionJuego s = new SesionJuego();
                    s.setIdSesion(rs.getInt("id_sesion"));
                    s.setJuego(rs.getString("titulo"));
                    s.setPuntaje(rs.getInt("puntaje"));
                    s.setDuracionSeg(rs.getInt("duracion_seg"));
                    s.setDetalle(rs.getString("detalle"));
                    s.setFecha(rs.getTimestamp("fecha"));
                    lista.add(s);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al leer el historial: " + e.getMessage());
        }
        return lista;
    }

    /** Resumen de un juego (última vs anterior, mejor, total); null si la actividad no existe. */
    public Comparativa comparativa(int idUsuario, String tituloJuego) {
        int idActividad = idActividadPorTitulo(tituloJuego);
        if (idActividad == 0) {
            return null;
        }
        Comparativa c = new Comparativa();
        c.setJuego(tituloJuego);
        c.setTotal(contarSesionesJuego(idUsuario, idActividad));
        c.setMejor(mejorPuntaje(idUsuario, idActividad));
        List<Integer> ultimos = ultimosPuntajes(idUsuario, idActividad, 2);
        if (!ultimos.isEmpty()) {
            c.setUltimo(ultimos.get(0));
        }
        if (ultimos.size() > 1) {
            c.setAnterior(ultimos.get(1));
        }
        return c;
    }

    // Consulta que devuelve un entero; los parámetros son enteros, en orden
    private int consultaEntera(String sql, int... parametros) {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setInt(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            System.out.println("Error en consulta: " + e.getMessage());
            return 0;
        }
    }
}
