package healthymind.servlet;

import healthymind.dao.ConsultaDAO;
import healthymind.modelo.Usuario;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/consultas")
public class ConsultasServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/vistas/consultas.jsp";

    private final ConsultaDAO consultaDAO = new ConsultaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuario = SesionUtil.usuarioActual(request);
        if (!Usuario.TIPO_PACIENTE.equals(usuario.getTipoUsuario())) {
            response.sendRedirect(request.getContextPath() + "/profesional/consultas");
            return;
        }
        cargar(request, usuario);
        consultaDAO.marcarLeidos(usuario.getIdUsuario(), true);
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        Usuario usuario = SesionUtil.usuarioActual(request);
        if (!Usuario.TIPO_PACIENTE.equals(usuario.getTipoUsuario())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Solo los pacientes envían consultas.");
            return;
        }

        String mensaje = request.getParameter("mensaje") == null ? "" : request.getParameter("mensaje").trim();
        String error = null;
        if (mensaje.length() < 2 || mensaje.length() > 1000) {
            error = "El mensaje debe tener entre 2 y 1000 caracteres.";
        } else if (!consultaDAO.crear(usuario.getIdUsuario(), usuario.getIdUsuario(), mensaje)) {
            error = "No se pudo enviar la consulta. Intenta de nuevo.";
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("mensajeEscrito", mensaje);
            cargar(request, usuario);
            request.getRequestDispatcher(VISTA).forward(request, response);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/consultas");
    }

    private void cargar(HttpServletRequest request, Usuario usuario) {
        request.setAttribute("mensajes", consultaDAO.listar(usuario.getIdUsuario(), 100));
    }
}
