package healthymind.util;

import healthymind.modelo.Usuario;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Utilidades para leer al usuario que inició sesión.
 */
public final class SesionUtil {

    /** Nombre con el que se guarda el usuario en la sesión. */
    public static final String ATRIBUTO = "usuario";

    private SesionUtil() {
    }

    /** @return el usuario con sesión iniciada, o null si no hay sesión */
    public static Usuario usuarioActual(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        return sesion == null ? null : (Usuario) sesion.getAttribute(ATRIBUTO);
    }
}
