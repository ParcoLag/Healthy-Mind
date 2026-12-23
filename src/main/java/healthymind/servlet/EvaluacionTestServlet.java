package healthymind.servlet;

import healthymind.dao.EvaluacionDAO;
import healthymind.modelo.EvaluacionPregunta;
import healthymind.modelo.EvaluacionTest;
import healthymind.modelo.Usuario;
import healthymind.servicio.EvaluacionServicio;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/evaluaciones/test")
public class EvaluacionTestServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/vistas/evaluacion-test.jsp";

    private final EvaluacionDAO evaluacionDAO = new EvaluacionDAO();
    private final EvaluacionServicio evaluacionServicio = new EvaluacionServicio();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuario = SesionUtil.usuarioActual(request);
        if (!Usuario.TIPO_PACIENTE.equals(usuario.getTipoUsuario())) {
            response.sendRedirect(request.getContextPath() + "/profesional/pacientes");
            return;
        }
        EvaluacionTest test = evaluacionDAO.buscarTest(entero(request.getParameter("id")));
        if (test == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "La evaluación no existe.");
            return;
        }
        request.setAttribute("test", test);
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        Usuario usuario = SesionUtil.usuarioActual(request);
        if (!Usuario.TIPO_PACIENTE.equals(usuario.getTipoUsuario())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Solo los pacientes responden evaluaciones.");
            return;
        }
        EvaluacionTest test = evaluacionDAO.buscarTest(entero(request.getParameter("id")));
        if (test == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "La evaluación no existe.");
            return;
        }

        String error = null;
        EvaluacionServicio.Calculo calculo = null;
        if (request.getParameter("acepto") == null) {
            error = "Debes confirmar que entiendes que este resultado no es un diagnóstico.";
        } else {
            Map<Integer, Integer> respuestas = new HashMap<>();
            for (EvaluacionPregunta p : test.getPreguntas()) {
                String valor = request.getParameter("p" + p.getIdPregunta());
                if (valor != null) {
                    try {
                        respuestas.put(p.getIdPregunta(), Integer.parseInt(valor.trim()));
                    } catch (NumberFormatException e) {
                        respuestas.put(p.getIdPregunta(), Integer.MIN_VALUE);
                    }
                }
            }
            calculo = evaluacionServicio.calcular(test, respuestas);
            if (calculo == null) {
                error = "Responde todas las preguntas antes de enviar.";
            } else {
                int id = evaluacionDAO.guardarResultado(usuario.getIdUsuario(), test.getIdTest(),
                        calculo.puntaje, calculo.puntajeMax, calculo.nivel, calculo.alerta, respuestas);
                if (id == 0) {
                    error = "No se pudo guardar el resultado. Intenta de nuevo.";
                } else {
                    response.sendRedirect(request.getContextPath() + "/evaluaciones/resultado?id=" + id);
                    return;
                }
            }
        }

        request.setAttribute("error", error);
        request.setAttribute("test", test);
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    private int entero(String texto) {
        try {
            return Integer.parseInt(texto == null ? "0" : texto.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
