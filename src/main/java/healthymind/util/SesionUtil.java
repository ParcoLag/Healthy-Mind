package healthymind.util;

import healthymind.modelo.Usuario;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class SesionUtil {

    public static final String ATRIBUTO = "usuario";

    private SesionUtil() {
    }

    public static Usuario usuarioActual(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        return sesion == null ? null : (Usuario) sesion.getAttribute(ATRIBUTO);
    }
}
