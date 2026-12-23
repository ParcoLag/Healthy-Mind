package healthymind.dao;

import healthymind.conexion.ConexionBD;
import healthymind.modelo.EvaluacionOpcion;
import healthymind.modelo.EvaluacionPregunta;
import healthymind.modelo.EvaluacionTest;
import healthymind.modelo.ResultadoEvaluacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EvaluacionDAO {

    private static final String BASE_RESULTADO = "SELECT r.id_resultado, r.id_usuario, r.id_test, t.codigo, t.nombre, "
            + "r.puntaje, r.puntaje_max, r.nivel, r.alerta, r.fecha "
            + "FROM evaluacion_resultado r JOIN evaluacion_test t ON t.id_test = r.id_test ";

    public List<EvaluacionTest> listarTests() {
        List<EvaluacionTest> lista = new ArrayList<>();
        String sql = "SELECT t.id_test, t.codigo, t.nombre, t.descripcion, t.instrucciones, t.fuente, "
                + "(SELECT COUNT(*) FROM evaluacion_pregunta p WHERE p.id_test = t.id_test) AS preguntas "
                + "FROM evaluacion_test t ORDER BY t.id_test";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                EvaluacionTest t = leerTest(rs);
                int n = rs.getInt("preguntas");
                for (int i = 0; i < n; i++) {
                    t.getPreguntas().add(new EvaluacionPregunta());
                }
                lista.add(t);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar las evaluaciones: " + e.getMessage());
        }
        return lista;
    }

    public EvaluacionTest buscarTest(int idTest) {
        String sql = "SELECT id_test, codigo, nombre, descripcion, instrucciones, fuente FROM evaluacion_test WHERE id_test = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTest);
            EvaluacionTest t;
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                t = leerTest(rs);
            }
            try (PreparedStatement pp = con.prepareStatement(
                    "SELECT id_pregunta, orden, texto, inversa FROM evaluacion_pregunta WHERE id_test = ? ORDER BY orden")) {
                pp.setInt(1, idTest);
                try (ResultSet rs = pp.executeQuery()) {
                    while (rs.next()) {
                        EvaluacionPregunta p = new EvaluacionPregunta();
                        p.setIdPregunta(rs.getInt("id_pregunta"));
                        p.setOrden(rs.getInt("orden"));
                        p.setTexto(rs.getString("texto"));
                        p.setInversa(rs.getBoolean("inversa"));
                        t.getPreguntas().add(p);
                    }
                }
            }
            try (PreparedStatement po = con.prepareStatement(
                    "SELECT valor, texto FROM evaluacion_opcion WHERE id_test = ? ORDER BY valor")) {
                po.setInt(1, idTest);
                try (ResultSet rs = po.executeQuery()) {
                    while (rs.next()) {
                        EvaluacionOpcion o = new EvaluacionOpcion();
                        o.setValor(rs.getInt("valor"));
                        o.setTexto(rs.getString("texto"));
                        t.getOpciones().add(o);
                    }
                }
            }
            return t;
        } catch (SQLException e) {
            System.out.println("Error al buscar la evaluación: " + e.getMessage());
            return null;
        }
    }

    public int guardarResultado(int idUsuario, int idTest, int puntaje, int puntajeMax, String nivel,
                                boolean alerta, Map<Integer, Integer> respuestas) {
        String sqlResultado = "INSERT INTO evaluacion_resultado (id_usuario, id_test, puntaje, puntaje_max, nivel, alerta) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlRespuesta = "INSERT INTO evaluacion_respuesta (id_resultado, id_pregunta, valor) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                int idResultado;
                try (PreparedStatement ps = con.prepareStatement(sqlResultado, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idUsuario);
                    ps.setInt(2, idTest);
                    ps.setInt(3, puntaje);
                    ps.setInt(4, puntajeMax);
                    ps.setString(5, nivel);
                    ps.setBoolean(6, alerta);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            con.rollback();
                            return 0;
                        }
                        idResultado = keys.getInt(1);
                    }
                }
                try (PreparedStatement pr = con.prepareStatement(sqlRespuesta)) {
                    for (Map.Entry<Integer, Integer> e : respuestas.entrySet()) {
                        pr.setInt(1, idResultado);
                        pr.setInt(2, e.getKey());
                        pr.setInt(3, e.getValue());
                        pr.addBatch();
                    }
                    pr.executeBatch();
                }
                con.commit();
                return idResultado;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error al guardar la evaluación: " + e.getMessage());
            return 0;
        }
    }

    public ResultadoEvaluacion buscarResultado(int idResultado) {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(BASE_RESULTADO + "WHERE r.id_resultado = ?")) {
            ps.setInt(1, idResultado);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leerResultado(rs) : null;
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar el resultado: " + e.getMessage());
            return null;
        }
    }

    public List<ResultadoEvaluacion> listarResultados(int idUsuario, int limite) {
        List<ResultadoEvaluacion> lista = new ArrayList<>();
        String sql = BASE_RESULTADO + "WHERE r.id_usuario = ? ORDER BY r.fecha DESC, r.id_resultado DESC LIMIT ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leerResultado(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar los resultados: " + e.getMessage());
        }
        return lista;
    }

    public List<ResultadoEvaluacion> ultimosPorTest(int idUsuario) {
        List<ResultadoEvaluacion> lista = new ArrayList<>();
        String sql = BASE_RESULTADO + "WHERE r.id_resultado IN (SELECT MAX(id_resultado) FROM evaluacion_resultado "
                + "WHERE id_usuario = ? GROUP BY id_test) ORDER BY t.id_test";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leerResultado(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar los últimos resultados: " + e.getMessage());
        }
        return lista;
    }

    private EvaluacionTest leerTest(ResultSet rs) throws SQLException {
        EvaluacionTest t = new EvaluacionTest();
        t.setIdTest(rs.getInt("id_test"));
        t.setCodigo(rs.getString("codigo"));
        t.setNombre(rs.getString("nombre"));
        t.setDescripcion(rs.getString("descripcion"));
        t.setInstrucciones(rs.getString("instrucciones"));
        t.setFuente(rs.getString("fuente"));
        return t;
    }

    private ResultadoEvaluacion leerResultado(ResultSet rs) throws SQLException {
        ResultadoEvaluacion r = new ResultadoEvaluacion();
        r.setIdResultado(rs.getInt("id_resultado"));
        r.setIdUsuario(rs.getInt("id_usuario"));
        r.setIdTest(rs.getInt("id_test"));
        r.setCodigoTest(rs.getString("codigo"));
        r.setNombreTest(rs.getString("nombre"));
        r.setPuntaje(rs.getInt("puntaje"));
        r.setPuntajeMax(rs.getInt("puntaje_max"));
        r.setNivel(rs.getString("nivel"));
        r.setAlerta(rs.getBoolean("alerta"));
        r.setFecha(rs.getTimestamp("fecha"));
        return r;
    }
}
