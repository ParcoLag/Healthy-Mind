package healthymind.servlet;

import healthymind.dao.EvaluacionDAO;
import healthymind.modelo.Usuario;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/evaluaciones")
public class EvaluacionesServlet extends HttpServlet {

    private final EvaluacionDAO evaluacionDAO = new EvaluacionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuario = SesionUtil.usuarioActual(request);
        if (!Usuario.TIPO_PACIENTE.equals(usuario.getTipoUsuario())) {
            response.sendRedirect(request.getContextPath() + "/profesional/pacientes");
            return;
        }
        request.setAttribute("tests", evaluacionDAO.listarTests());
        request.setAttribute("resultados", evaluacionDAO.listarResultados(usuario.getIdUsuario(), 30));
        request.getRequestDispatcher("/WEB-INF/vistas/evaluaciones.jsp").forward(request, response);
    }
}
