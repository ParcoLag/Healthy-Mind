package healthymind.servlet;

import healthymind.dao.NotificacionDAO;
import healthymind.modelo.Usuario;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Lista las notificaciones del usuario; con POST las marca como leídas. */
@WebServlet("/notificaciones")
public class NotificacionesServlet extends HttpServlet {

    private final NotificacionDAO notificacionDAO = new NotificacionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Usuario usuario = SesionUtil.usuarioActual(request);
        request.setAttribute("notificaciones", notificacionDAO.listar(usuario.getIdUsuario()));
        request.getRequestDispatcher("/WEB-INF/vistas/notificaciones.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Usuario usuario = SesionUtil.usuarioActual(request);
        notificacionDAO.marcarTodasLeidas(usuario.getIdUsuario());
        response.sendRedirect(request.getContextPath() + "/notificaciones");
    }
}
