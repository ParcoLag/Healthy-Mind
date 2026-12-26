package healthymind.servlet;

import healthymind.dao.EvaluacionDAO;
import healthymind.dao.UsuarioDAO;
import healthymind.modelo.ResultadoEvaluacion;
import healthymind.modelo.Usuario;
import healthymind.servicio.EvaluacionServicio;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/evaluaciones/resultado")
public class EvaluacionResultadoServlet extends HttpServlet {

    private final EvaluacionDAO evaluacionDAO = new EvaluacionDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final EvaluacionServicio evaluacionServicio = new EvaluacionServicio();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuario = SesionUtil.usuarioActual(request);
        int id;
        try {
            id = Integer.parseInt(request.getParameter("id") == null ? "0" : request.getParameter("id").trim());
        } catch (NumberFormatException e) {
            id = 0;
        }
        ResultadoEvaluacion resultado = evaluacionDAO.buscarResultado(id);
        if (resultado == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "El resultado no existe.");
            return;
        }

        boolean esDelUsuario = resultado.getIdUsuario() == usuario.getIdUsuario();
        boolean esPersonal = usuario.esProfesional()
                && usuarioDAO.esPacienteDe(usuario.getIdUsuario(), resultado.getIdUsuario());
        if (!esDelUsuario && !esPersonal) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "No puedes ver este resultado.");
            return;
        }

        request.setAttribute("resultado", resultado);
        request.setAttribute("explicacion", evaluacionServicio.explicacion(resultado.getCodigoTest(), resultado.getNivel()));
        request.setAttribute("requiereAtencion",
                evaluacionServicio.requiereAtencion(resultado.getCodigoTest(), resultado.getNivel()));
        request.setAttribute("esDelUsuario", esDelUsuario);
        request.getRequestDispatcher("/WEB-INF/vistas/evaluacion-resultado.jsp").forward(request, response);
    }
}
