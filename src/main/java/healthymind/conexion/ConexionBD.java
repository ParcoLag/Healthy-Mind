package healthymind.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Administra la conexión con la base de datos MySQL "healthymind" mediante JDBC.
 * La contraseña no se escribe en el código: se lee de la variable de entorno DB_CLAVE.
 */
public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/healthymind";
    private static final String USUARIO = "root";
    private static final String CLAVE = System.getenv().getOrDefault("DB_CLAVE", "TU_CONTRASENA");

    /**
     * Abre una conexión nueva con la base de datos.
     *
     * @return conexión lista para ejecutar consultas
     * @throws SQLException si no se encuentra el driver o la conexión falla
     */
    public static Connection obtenerConexion() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontro el driver de MySQL", e);
        }
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
