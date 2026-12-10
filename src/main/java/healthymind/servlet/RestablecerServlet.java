package healthymind.servlet;

import healthymind.dao.NotificacionDAO;
import healthymind.dao.RecuperacionDAO;
import healthymind.dao.UsuarioDAO;
import healthymind.util.TokenUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/restablecer")
public class RestablecerServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/vistas/restablecer.jsp";
    private static final int CLAVE_MINIMA = 8;

    private final RecuperacionDAO recuperacionDAO = new RecuperacionDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final NotificacionDAO notificacionDAO = new NotificacionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String token = valor(request.getParameter("token"));
        boolean valido = !token.isEmpty() && recuperacionDAO.buscarUsuarioValido(TokenUtil.hash(token)) > 0;
        request.setAttribute("tokenValido", valido);
        request.setAttribute("token", token);
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String token = valor(request.getParameter("token"));
        String nueva = valor(request.getParameter("nueva"));
        String confirmar = valor(request.getParameter("confirmar"));

        String hash = TokenUtil.hash(token);
        int idUsuario = token.isEmpty() ? 0 : recuperacionDAO.buscarUsuarioValido(hash);

        if (idUsuario == 0) {
            request.setAttribute("tokenValido", false);
            request.getRequestDispatcher(VISTA).forward(request, response);
            return;
        }

        String error = null;
        if (nueva.length() < CLAVE_MINIMA) {
            error = "La contraseña debe tener al menos " + CLAVE_MINIMA + " caracteres.";
        } else if (!nueva.equals(confirmar)) {
            error = "La contraseña y su confirmación no coinciden.";
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("tokenValido", true);
            request.setAttribute("token", token);
            request.getRequestDispatcher(VISTA).forward(request, response);
            return;
        }

        if (!recuperacionDAO.marcarUsado(hash) || !usuarioDAO.actualizarContrasena(idUsuario, nueva)) {
            request.setAttribute("error", "No se pudo actualizar la contraseña. Solicita un enlace nuevo.");
            request.setAttribute("tokenValido", false);
            request.getRequestDispatcher(VISTA).forward(request, response);
            return;
        }

        notificacionDAO.crear(idUsuario, "Tu contraseña fue restablecida. Si no fuiste tú, avisa al administrador.");
        response.sendRedirect(request.getContextPath() + "/login?restablecida=1");
    }

    private String valor(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
