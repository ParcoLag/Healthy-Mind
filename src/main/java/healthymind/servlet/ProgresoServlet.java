package healthymind.servlet;

import healthymind.dao.JuegoDAO;
import healthymind.dao.LogroDAO;
import healthymind.dao.RetroalimentacionDAO;
import healthymind.modelo.Comparativa;
import healthymind.modelo.Usuario;
import healthymind.servicio.JuegoServicio;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/progreso")
public class ProgresoServlet extends HttpServlet {

    private final JuegoDAO juegoDAO = new JuegoDAO();
    private final LogroDAO logroDAO = new LogroDAO();
    private final RetroalimentacionDAO retroalimentacionDAO = new RetroalimentacionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuario = SesionUtil.usuarioActual(request);
        int id = usuario.getIdUsuario();

        List<Comparativa> comparativas = new ArrayList<>();
        for (String juego : List.of(JuegoServicio.MEMORIA, JuegoServicio.RESPIRACION)) {
            Comparativa c = juegoDAO.comparativa(id, juego);
            if (c != null) {
                comparativas.add(c);
            }
        }

        request.setAttribute("racha", JuegoServicio.calcularRacha(juegoDAO.diasConActividad(id)));
        request.setAttribute("totalSesiones", juegoDAO.contarSesiones(id));
        request.setAttribute("comparativas", comparativas);
        request.setAttribute("historial", juegoDAO.historial(id, 20));
        request.setAttribute("logros", logroDAO.listarConEstado(id));
        request.setAttribute("retroalimentaciones", retroalimentacionDAO.listarPorPaciente(id, 10));
        request.getRequestDispatcher("/WEB-INF/vistas/progreso.jsp").forward(request, response);
    }
}
