package healthymind.dao;

import healthymind.conexion.ConexionBD;
import healthymind.modelo.Usuario;
import healthymind.seguridad.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a la tabla usuario: consultas SQL con PreparedStatement.
 */
public class UsuarioDAO {

    private static final String COLUMNAS = "id_usuario, nombre, edad, correo, contrasena, "
            + "nacionalidad, telefono, tipo_usuario, categoria_edad";

    /** Registra un usuario nuevo; la contraseña se guarda con hash. */
    public boolean insertar(Usuario usuario) {
        String categoria = usuario.getCategoriaEdad() != null
                ? usuario.getCategoriaEdad() : Usuario.categoriaPorEdad(usuario.getEdad());
        String sql = "INSERT INTO usuario (nombre, edad, correo, contrasena, nacionalidad, "
                + "telefono, tipo_usuario, categoria_edad) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuario.getNombre());
            ps.setInt(2, usuario.getEdad());
            ps.setString(3, usuario.getCorreo());
            ps.setString(4, PasswordUtil.hash(usuario.getContrasena()));
            ps.setString(5, usuario.getNacionalidad());
            ps.setString(6, usuario.getTelefono());
            ps.setString(7, usuario.getTipoUsuario());
            ps.setString(8, categoria);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al insertar: " + e.getMessage());
            return false;
        }
    }

    /** Devuelve todos los usuarios (sin contraseña). */
    public List<Usuario> listar() {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT " + COLUMNAS + " FROM usuario ORDER BY id_usuario";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                usuarios.add(mapear(rs, false));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar: " + e.getMessage());
        }
        return usuarios;
    }

    /** Busca por correo e incluye el hash de la contraseña (para el login). */
    public Usuario buscarPorCorreo(String correo) {
        return buscar("SELECT " + COLUMNAS + " FROM usuario WHERE correo = ?", correo, true);
    }

    /** Busca por id (sin contraseña). */
    public Usuario buscarPorId(int idUsuario) {
        return buscar("SELECT " + COLUMNAS + " FROM usuario WHERE id_usuario = ?",
                String.valueOf(idUsuario), false);
    }

    /** Actualiza los datos personales de un usuario (no cambia la contraseña). */
    public boolean actualizar(Usuario usuario) {
        String sql = "UPDATE usuario SET nombre = ?, edad = ?, correo = ?, nacionalidad = ?, "
                + "telefono = ?, tipo_usuario = ?, categoria_edad = ? WHERE id_usuario = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuario.getNombre());
            ps.setInt(2, usuario.getEdad());
            ps.setString(3, usuario.getCorreo());
            ps.setString(4, usuario.getNacionalidad());
            ps.setString(5, usuario.getTelefono());
            ps.setString(6, usuario.getTipoUsuario());
            ps.setString(7, usuario.getCategoriaEdad() != null
                    ? usuario.getCategoriaEdad() : Usuario.categoriaPorEdad(usuario.getEdad()));
            ps.setInt(8, usuario.getIdUsuario());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar: " + e.getMessage());
            return false;
        }
    }

    /** Cambia la contraseña de un usuario (se guarda con hash). */
    public boolean actualizarContrasena(int idUsuario, String contrasenaNueva) {
        String sql = "UPDATE usuario SET contrasena = ? WHERE id_usuario = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, PasswordUtil.hash(contrasenaNueva));
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al cambiar la contraseña: " + e.getMessage());
            return false;
        }
    }

    /** Cuenta los usuarios de un tipo (sirve para no borrar al último administrador). */
    public int contarPorTipo(String tipoUsuario) {
        String sql = "SELECT COUNT(*) FROM usuario WHERE tipo_usuario = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tipoUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al contar usuarios: " + e.getMessage());
            return 0;
        }
    }

    /** Elimina un usuario por su id. */
    public boolean eliminar(int idUsuario) {
        String sql = "DELETE FROM usuario WHERE id_usuario = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar: " + e.getMessage());
            return false;
        }
    }

    // Consulta común de búsqueda: el parámetro es texto o número según la consulta
    private Usuario buscar(String sql, String valor, boolean conClave) {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, valor);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs, conClave) : null;
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar: " + e.getMessage());
            return null;
        }
    }

    // Convierte una fila de la base de datos en un objeto Usuario
    private Usuario mapear(ResultSet rs, boolean conClave) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setNombre(rs.getString("nombre"));
        u.setEdad(rs.getInt("edad"));
        u.setCorreo(rs.getString("correo"));
        u.setNacionalidad(rs.getString("nacionalidad"));
        u.setTelefono(rs.getString("telefono"));
        u.setTipoUsuario(rs.getString("tipo_usuario"));
        u.setCategoriaEdad(rs.getString("categoria_edad"));
        if (conClave) {
            u.setContrasena(rs.getString("contrasena"));
        }
        return u;
    }
}
