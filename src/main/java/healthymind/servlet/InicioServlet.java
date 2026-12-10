package healthymind.servlet;

import healthymind.dao.EstadisticaDAO;
import healthymind.dao.JuegoDAO;
import healthymind.modelo.Usuario;
import healthymind.servicio.JuegoServicio;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/inicio")
public class InicioServlet extends HttpServlet {

    private final EstadisticaDAO estadisticaDAO = new EstadisticaDAO();
    private final JuegoDAO juegoDAO = new JuegoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuario = SesionUtil.usuarioActual(request);
        request.setAttribute("completadas", estadisticaDAO.contarActividadesCompletadas(usuario.getIdUsuario()));
        request.setAttribute("logros", estadisticaDAO.contarLogros(usuario.getIdUsuario()));
        request.setAttribute("racha", JuegoServicio.calcularRacha(juegoDAO.diasConActividad(usuario.getIdUsuario())));
        request.getRequestDispatcher("/WEB-INF/vistas/inicio.jsp").forward(request, response);
    }
}
