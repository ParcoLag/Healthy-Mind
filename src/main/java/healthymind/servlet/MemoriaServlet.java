package healthymind.servlet;

import healthymind.servicio.JuegoServicio;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/juegos/memoria")
public class MemoriaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("pares", JuegoServicio.PARES);
        request.getRequestDispatcher("/WEB-INF/vistas/memoria.jsp").forward(request, response);
    }
}
