package healthymind.modelo;

/**
 * Representa a un usuario de HealthyMind (tabla usuario).
 */
public class Usuario {

    /** Tipos de usuario (roles) permitidos por la base de datos. */
    public static final String TIPO_PACIENTE = "PACIENTE";
    public static final String TIPO_ADMINISTRADOR = "ADMINISTRADOR";
    public static final String TIPO_PROFESIONAL = "PROFESIONAL";

    private int idUsuario;
    private String nombre;
    private int edad;
    private String correo;
    private String contrasena;
    private String nacionalidad;
    private String telefono;
    private String tipoUsuario;
    private String categoriaEdad;

    /** Constructor vacío: se usa al leer datos de la base de datos. */
    public Usuario() {
    }

    /** Constructor con los datos que se piden al registrarse. */
    public Usuario(String nombre, int edad, String correo, String contrasena,
                   String nacionalidad, String telefono, String tipoUsuario) {
        this.nombre = nombre;
        this.edad = edad;
        this.correo = correo;
        this.contrasena = contrasena;
        this.nacionalidad = nacionalidad;
        this.telefono = telefono;
        this.tipoUsuario = tipoUsuario;
    }

    /**
     * Calcula la categoría de edad a partir de la edad.
     *
     * @param edad edad en años
     * @return JOVEN (hasta 25), ADULTO (26 a 59) o ADULTO_MAYOR (60 o más)
     */
    public static String categoriaPorEdad(int edad) {
        if (edad < 26) {
            return "JOVEN";
        }
        return edad < 60 ? "ADULTO" : "ADULTO_MAYOR";
    }

    public boolean esAdministrador() {
        return TIPO_ADMINISTRADOR.equals(tipoUsuario);
    }

    public boolean esProfesional() {
        return TIPO_PROFESIONAL.equals(tipoUsuario);
    }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public String getNacionalidad() { return nacionalidad; }
    public void setNacionalidad(String nacionalidad) { this.nacionalidad = nacionalidad; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getTipoUsuario() { return tipoUsuario; }
    public void setTipoUsuario(String tipoUsuario) { this.tipoUsuario = tipoUsuario; }

    public String getCategoriaEdad() { return categoriaEdad; }
    public void setCategoriaEdad(String categoriaEdad) { this.categoriaEdad = categoriaEdad; }

    @Override
    public String toString() {
        return idUsuario + " | " + nombre + " | " + edad + " | " + correo
                + " | " + tipoUsuario + " | " + categoriaEdad;
    }
}
