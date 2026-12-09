package healthymind.servlet;

import healthymind.dao.ActividadDAO;
import healthymind.modelo.Usuario;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Catálogo de actividades leído desde la base de datos.
 * GET muestra la lista; POST permite comenzar o completar una actividad.
 */
@WebServlet("/actividades")
public class ActividadesServlet extends HttpServlet {

    private final ActividadDAO actividadDAO = new ActividadDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuario = SesionUtil.usuarioActual(request);
        request.setAttribute("actividades", actividadDAO.listarParaUsuario(usuario.getIdUsuario()));
        request.getRequestDispatcher("/WEB-INF/vistas/actividades.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuario = SesionUtil.usuarioActual(request);
        String accion = request.getParameter("accion");
        int idActividad;
        try {
            idActividad = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Actividad no válida.");
            return;
        }

        if ("comenzar".equals(accion)) {
            actividadDAO.comenzar(usuario.getIdUsuario(), idActividad);
        } else if ("completar".equals(accion)) {
            actividadDAO.completar(usuario.getIdUsuario(), idActividad);
        }
        response.sendRedirect(request.getContextPath() + "/actividades");
    }
}
