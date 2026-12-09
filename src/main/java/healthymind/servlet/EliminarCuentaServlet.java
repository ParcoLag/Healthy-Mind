package healthymind.servlet;

import healthymind.dao.UsuarioDAO;
import healthymind.modelo.Usuario;
import healthymind.seguridad.PasswordUtil;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * El usuario elimina su propia cuenta (HU-04).
 * Pide la contraseña como confirmación. Sus datos asociados (actividades, logros,
 * notificaciones...) se borran por las claves foráneas con ON DELETE CASCADE.
 */
@WebServlet("/perfil/eliminar")
public class EliminarCuentaServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        Usuario actual = SesionUtil.usuarioActual(request);
        String clave = request.getParameter("claveEliminar") == null ? "" : request.getParameter("claveEliminar");

        String error = null;
        Usuario guardado = usuarioDAO.buscarPorCorreo(actual.getCorreo());

        if (guardado == null || !PasswordUtil.verificar(clave, guardado.getContrasena())) {
            error = "La contraseña no es correcta. No se eliminó la cuenta.";
        } else if (actual.esAdministrador() && usuarioDAO.contarPorTipo(Usuario.TIPO_ADMINISTRADOR) <= 1) {
            error = "Eres el único administrador: crea otro antes de eliminar tu cuenta.";
        } else if (!usuarioDAO.eliminar(actual.getIdUsuario())) {
            error = "No se pudo eliminar la cuenta. Intenta de nuevo.";
        }

        if (error != null) {
            request.setAttribute("errorEliminar", error);
            request.getRequestDispatcher("/WEB-INF/vistas/perfil.jsp").forward(request, response);
            return;
        }

        request.getSession().invalidate();
        response.sendRedirect(request.getContextPath() + "/login?eliminada=1");
    }
}
