package healthymind.servlet;

import healthymind.dao.NotificacionDAO;
import healthymind.dao.UsuarioDAO;
import healthymind.modelo.Usuario;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/admin/usuarios")
public class AdminUsuariosServlet extends HttpServlet {

    private static final List<String> ROLES = List.of(
            Usuario.TIPO_PACIENTE, Usuario.TIPO_PROFESIONAL, Usuario.TIPO_ADMINISTRADOR);

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final NotificacionDAO notificacionDAO = new NotificacionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String busqueda = request.getParameter("q") == null ? "" : request.getParameter("q").trim().toLowerCase();
        String rol = request.getParameter("rol") == null ? "" : request.getParameter("rol");

        List<Usuario> filtrados = new ArrayList<>();
        for (Usuario u : usuarioDAO.listar()) {
            boolean coincideTexto = busqueda.isEmpty()
                    || u.getNombre().toLowerCase().contains(busqueda)
                    || u.getCorreo().toLowerCase().contains(busqueda);
            boolean coincideRol = rol.isEmpty() || rol.equals(u.getTipoUsuario());
            if (coincideTexto && coincideRol) {
                filtrados.add(u);
            }
        }

        request.setAttribute("usuarios", filtrados);
        request.setAttribute("busqueda", request.getParameter("q") == null ? "" : request.getParameter("q").trim());
        request.setAttribute("rolFiltro", rol);
        List<Usuario> profesionales = new ArrayList<>();
        for (Usuario u : usuarioDAO.listar()) {
            if (u.esProfesional()) {
                profesionales.add(u);
            }
        }
        request.setAttribute("profesionales", profesionales);
        request.setAttribute("asignaciones", usuarioDAO.asignaciones());
        request.setAttribute("roles", ROLES);
        request.getRequestDispatcher("/WEB-INF/vistas/admin-usuarios.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        Usuario actual = SesionUtil.usuarioActual(request);
        String accion = request.getParameter("accion") == null ? "" : request.getParameter("accion");
        String base = request.getContextPath() + "/admin/usuarios";

        int id;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendRedirect(base + "?err=noexiste");
            return;
        }

        Usuario objetivo = usuarioDAO.buscarPorId(id);
        if (objetivo == null) {
            response.sendRedirect(base + "?err=noexiste");
            return;
        }
        if (objetivo.getIdUsuario() == actual.getIdUsuario()) {
            response.sendRedirect(base + "?err=propio");
            return;
        }

        boolean esUltimoAdmin = objetivo.esAdministrador()
                && usuarioDAO.contarPorTipo(Usuario.TIPO_ADMINISTRADOR) <= 1;

        if ("rol".equals(accion)) {
            String nuevoRol = request.getParameter("nuevoRol");
            if (nuevoRol == null || !ROLES.contains(nuevoRol)) {
                response.sendRedirect(base + "?err=rol");
                return;
            }
            if (esUltimoAdmin && !Usuario.TIPO_ADMINISTRADOR.equals(nuevoRol)) {
                response.sendRedirect(base + "?err=ultimo");
                return;
            }
            if (!nuevoRol.equals(objetivo.getTipoUsuario()) && usuarioDAO.actualizarTipo(id, nuevoRol)) {
                notificacionDAO.crear(id, "Tu rol en HealthyMind cambió a " + nuevoRol
                        + ". Vuelve a iniciar sesión para ver los cambios.");
            }
            response.sendRedirect(base + "?ok=rol");

        } else if ("asignar".equals(accion)) {
            int idProfesional;
            try {
                idProfesional = Integer.parseInt(request.getParameter("idProfesional"));
            } catch (NumberFormatException e) {
                idProfesional = 0;
            }
            if (!objetivo.getTipoUsuario().equals(Usuario.TIPO_PACIENTE)) {
                response.sendRedirect(base + "?err=asignar");
                return;
            }
            if (idProfesional == 0) {
                usuarioDAO.quitarAsignacion(id);
                response.sendRedirect(base + "?ok=asignacion");
                return;
            }
            Usuario profesional = usuarioDAO.buscarPorId(idProfesional);
            if (profesional == null || !profesional.esProfesional() || !usuarioDAO.asignarPaciente(id, idProfesional, actual.getIdUsuario())) {
                response.sendRedirect(base + "?err=asignar");
                return;
            }
            notificacionDAO.crear(id, "Se te asignó a " + profesional.getNombre() + " como profesional de acompañamiento.");
            response.sendRedirect(base + "?ok=asignacion");

        } else if ("eliminar".equals(accion)) {
            if (esUltimoAdmin) {
                response.sendRedirect(base + "?err=ultimo");
                return;
            }
            usuarioDAO.eliminar(id);
            response.sendRedirect(base + "?ok=eliminado");

        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción no válida.");
        }
    }
}
