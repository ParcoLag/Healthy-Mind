package healthymind.servlet;

import healthymind.dao.ForoDAO;
import healthymind.modelo.Usuario;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/foro")
public class ForoServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/vistas/foro.jsp";

    private final ForoDAO foroDAO = new ForoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("temas", foroDAO.listar());
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        Usuario usuario = SesionUtil.usuarioActual(request);
        String titulo = valor(request.getParameter("titulo"));
        String descripcion = valor(request.getParameter("descripcion"));

        String error = null;
        if (titulo.length() < 3 || titulo.length() > 150) {
            error = "El título debe tener entre 3 y 150 caracteres.";
        } else if (descripcion.isEmpty() || descripcion.length() > 2000) {
            error = "Escribe la descripción del tema (máximo 2000 caracteres).";
        }

        int idNuevo = 0;
        if (error == null) {
            idNuevo = foroDAO.crear(titulo, descripcion, usuario.getIdUsuario());
            if (idNuevo == 0) {
                error = "No se pudo crear el tema. Intenta de nuevo.";
            }
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("tituloEscrito", titulo);
            request.setAttribute("descripcionEscrita", descripcion);
            request.setAttribute("temas", foroDAO.listar());
            request.getRequestDispatcher(VISTA).forward(request, response);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/foro/ver?id=" + idNuevo);
    }

    private String valor(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
