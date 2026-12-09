package healthymind.servlet;

import healthymind.modelo.Usuario;
import healthymind.servicio.JuegoServicio;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Juego "Memoria de parejas": la dificultad (pares de cartas) depende de la categoría de edad. */
@WebServlet("/juegos/memoria")
public class MemoriaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Usuario usuario = SesionUtil.usuarioActual(request);
        request.setAttribute("pares", JuegoServicio.paresPorCategoria(usuario.getCategoriaEdad()));
        request.getRequestDispatcher("/WEB-INF/vistas/memoria.jsp").forward(request, response);
    }
}
