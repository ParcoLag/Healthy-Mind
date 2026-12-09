package healthymind.servlet;

import healthymind.dao.UsuarioDAO;
import healthymind.modelo.Usuario;
import healthymind.seguridad.PasswordUtil;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Inicio de sesión (caso de uso "logging in the app", HU-02).
 * GET muestra el formulario; POST verifica las credenciales.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/vistas/login.jsp";
    private static final int MINUTOS_SESION = 30;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (SesionUtil.usuarioActual(request) != null) {
            response.sendRedirect(request.getContextPath() + "/inicio");
            return;
        }
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String correo = valor(request.getParameter("correo")).toLowerCase();
        String contrasena = valor(request.getParameter("contrasena"));

        String error = null;
        Usuario usuario = null;

        if (correo.isEmpty() || contrasena.isEmpty()) {
            error = "Escribe tu correo y tu contraseña.";
        } else {
            usuario = usuarioDAO.buscarPorCorreo(correo);
            if (usuario == null) {
                error = "Cuenta inexistente. Verifica el correo o regístrate.";
            } else if (!PasswordUtil.verificar(contrasena, usuario.getContrasena())) {
                error = "Contraseña incorrecta.";
            }
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("correo", correo);
            request.getRequestDispatcher(VISTA).forward(request, response);
            return;
        }

        // Credenciales correctas: se crea una sesión nueva (evita fijación de sesión)
        usuario.setContrasena(null);           // el hash no se guarda en la sesión
        HttpSession sesion = request.getSession(true);
        request.changeSessionId();
        sesion.setAttribute(SesionUtil.ATRIBUTO, usuario);
        sesion.setMaxInactiveInterval(MINUTOS_SESION * 60);

        response.sendRedirect(request.getContextPath() + "/inicio");
    }

    private String valor(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
