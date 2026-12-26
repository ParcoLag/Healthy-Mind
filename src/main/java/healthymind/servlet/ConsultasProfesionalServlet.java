package healthymind.servlet;

import healthymind.dao.ConsultaDAO;
import healthymind.dao.NotificacionDAO;
import healthymind.dao.UsuarioDAO;
import healthymind.modelo.Usuario;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/profesional/consultas")
public class ConsultasProfesionalServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/vistas/consultas-profesional.jsp";

    private final ConsultaDAO consultaDAO = new ConsultaDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final NotificacionDAO notificacionDAO = new NotificacionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario profesional = SesionUtil.usuarioActual(request);
        String parametro = request.getParameter("paciente");
        if (parametro == null || parametro.isBlank()) {
            request.setAttribute("conversaciones", consultaDAO.resumenConversaciones(profesional.getIdUsuario()));
            request.getRequestDispatcher(VISTA).forward(request, response);
            return;
        }

        Usuario paciente = buscarPaciente(request);
        if (paciente == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "El paciente no existe.");
            return;
        }
        if (!usuarioDAO.esPacienteDe(profesional.getIdUsuario(), paciente.getIdUsuario())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Este paciente no está asignado a tu cuenta.");
            return;
        }
        cargar(request, paciente);
        consultaDAO.marcarLeidos(paciente.getIdUsuario(), false);
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        Usuario profesional = SesionUtil.usuarioActual(request);
        Usuario paciente = buscarPaciente(request);
        if (paciente == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "El paciente no existe.");
            return;
        }
        if (!usuarioDAO.esPacienteDe(profesional.getIdUsuario(), paciente.getIdUsuario())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Este paciente no está asignado a tu cuenta.");
            return;
        }

        String mensaje = request.getParameter("mensaje") == null ? "" : request.getParameter("mensaje").trim();
        String error = null;
        if (mensaje.length() < 2 || mensaje.length() > 1000) {
            error = "El mensaje debe tener entre 2 y 1000 caracteres.";
        } else if (!consultaDAO.crear(paciente.getIdUsuario(), profesional.getIdUsuario(), mensaje)) {
            error = "No se pudo enviar la respuesta. Intenta de nuevo.";
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("mensajeEscrito", mensaje);
            cargar(request, paciente);
            request.getRequestDispatcher(VISTA).forward(request, response);
            return;
        }

        notificacionDAO.crear(paciente.getIdUsuario(),
                profesional.getNombre() + " respondió tu consulta.");
        response.sendRedirect(request.getContextPath() + "/profesional/consultas?paciente="
                + paciente.getIdUsuario());
    }

    private Usuario buscarPaciente(HttpServletRequest request) {
        int id;
        try {
            id = Integer.parseInt(request.getParameter("paciente") == null ? "0"
                    : request.getParameter("paciente").trim());
        } catch (NumberFormatException e) {
            return null;
        }
        Usuario u = usuarioDAO.buscarPorId(id);
        return u != null && Usuario.TIPO_PACIENTE.equals(u.getTipoUsuario()) ? u : null;
    }

    private void cargar(HttpServletRequest request, Usuario paciente) {
        request.setAttribute("paciente", paciente);
        request.setAttribute("mensajes", consultaDAO.listar(paciente.getIdUsuario(), 100));
    }
}
