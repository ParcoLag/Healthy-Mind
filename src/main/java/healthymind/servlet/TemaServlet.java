package healthymind.servlet;

import healthymind.dao.ForoDAO;
import healthymind.modelo.Foro;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/foro/ver")
public class TemaServlet extends HttpServlet {

    private final ForoDAO foroDAO = new ForoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/foro");
            return;
        }

        Foro tema = foroDAO.buscar(id);
        if (tema == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "El tema no existe.");
            return;
        }
        request.setAttribute("tema", tema);
        request.setAttribute("comentarios", foroDAO.comentarios(id));
        request.getRequestDispatcher("/WEB-INF/vistas/tema.jsp").forward(request, response);
    }
}
