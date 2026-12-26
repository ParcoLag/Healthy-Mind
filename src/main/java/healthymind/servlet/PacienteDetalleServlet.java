package healthymind.servlet;

import healthymind.dao.EvaluacionDAO;
import healthymind.dao.JuegoDAO;
import healthymind.dao.LogroDAO;
import healthymind.dao.NotificacionDAO;
import healthymind.dao.ActividadPacienteDAO;
import healthymind.dao.RetroalimentacionDAO;
import healthymind.dao.UsuarioDAO;
import healthymind.modelo.Comparativa;
import healthymind.modelo.Logro;
import healthymind.modelo.SesionJuego;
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

@WebServlet("/profesional/paciente")
public class PacienteDetalleServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/vistas/paciente.jsp";

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final JuegoDAO juegoDAO = new JuegoDAO();
    private final LogroDAO logroDAO = new LogroDAO();
    private final RetroalimentacionDAO retroalimentacionDAO = new RetroalimentacionDAO();
    private final NotificacionDAO notificacionDAO = new NotificacionDAO();
    private final EvaluacionDAO evaluacionDAO = new EvaluacionDAO();
    private final ActividadPacienteDAO actividadPacienteDAO = new ActividadPacienteDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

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
        cargarDatos(request, paciente);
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
        int idSesion = entero(request.getParameter("idSesion"));

        String error = null;
        if (mensaje.length() < 5 || mensaje.length() > 1000) {
            error = "El mensaje debe tener entre 5 y 1000 caracteres.";
        } else if (idSesion > 0 && !sesionDelPaciente(paciente.getIdUsuario(), idSesion)) {
            error = "La sesión elegida no pertenece a este paciente.";
        }

        if (error == null && !retroalimentacionDAO.crear(profesional.getIdUsuario(),
                paciente.getIdUsuario(), idSesion, mensaje)) {
            error = "No se pudo guardar la retroalimentación. Intenta de nuevo.";
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("mensajeEscrito", mensaje);
            cargarDatos(request, paciente);
            request.getRequestDispatcher(VISTA).forward(request, response);
            return;
        }

        notificacionDAO.crear(paciente.getIdUsuario(),
                profesional.getNombre() + " dejó retroalimentación sobre tu progreso.");
        response.sendRedirect(request.getContextPath() + "/profesional/paciente?id="
                + paciente.getIdUsuario() + "&ok=1");
    }

    private Usuario buscarPaciente(HttpServletRequest request) {
        Usuario u = usuarioDAO.buscarPorId(entero(request.getParameter("id")));
        return u != null && Usuario.TIPO_PACIENTE.equals(u.getTipoUsuario()) ? u : null;
    }

    private boolean sesionDelPaciente(int idPaciente, int idSesion) {
        for (SesionJuego s : juegoDAO.historial(idPaciente, 200)) {
            if (s.getIdSesion() == idSesion) {
                return true;
            }
        }
        return false;
    }

    private void cargarDatos(HttpServletRequest request, Usuario paciente) {
        int id = paciente.getIdUsuario();
        List<Comparativa> comparativas = new ArrayList<>();
        for (String juego : List.of(JuegoServicio.MEMORIA, JuegoServicio.RESPIRACION)) {
            Comparativa c = juegoDAO.comparativa(id, juego);
            if (c != null) {
                comparativas.add(c);
            }
        }
        List<Logro> logros = logroDAO.listarConEstado(id);
        int desbloqueados = 0;
        for (Logro l : logros) {
            if (l.isDesbloqueado()) {
                desbloqueados++;
            }
        }
        request.setAttribute("paciente", paciente);
        request.setAttribute("racha", JuegoServicio.calcularRacha(juegoDAO.diasConActividad(id)));
        request.setAttribute("totalSesiones", juegoDAO.contarSesiones(id));
        request.setAttribute("logrosDesbloqueados", desbloqueados);
        request.setAttribute("comparativas", comparativas);
        request.setAttribute("historial", juegoDAO.historial(id, 30));
        request.setAttribute("retroalimentaciones", retroalimentacionDAO.listarPorPaciente(id, 20));
        request.setAttribute("resumen", actividadPacienteDAO.resumen(id));
        request.setAttribute("ultimasEvaluaciones", evaluacionDAO.ultimosPorTest(id));
    }

    private int entero(String texto) {
        try {
            return Integer.parseInt(texto == null ? "0" : texto.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
