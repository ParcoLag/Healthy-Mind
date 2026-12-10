package healthymind.servlet;

import com.google.gson.JsonObject;

import healthymind.dao.UsuarioDAO;
import healthymind.modelo.Usuario;
import healthymind.seguridad.PasswordUtil;
import healthymind.util.ApiUtil;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet({"/api/login", "/api/logout"})
public class ApiSesionServlet extends HttpServlet {

    private static final int MINUTOS_SESION = 30;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if ("/api/logout".equals(request.getServletPath())) {
            HttpSession sesion = request.getSession(false);
            if (sesion != null) {
                sesion.invalidate();
            }
            ApiUtil.mensaje(response, 200, "Sesión cerrada.");
            return;
        }

        JsonObject datos = ApiUtil.leerJson(request, response);
        if (datos == null) {
            return;
        }

        String correo = ApiUtil.texto(datos, "correo");
        String contrasena = datos.has("contrasena") && datos.get("contrasena").isJsonPrimitive()
                ? datos.get("contrasena").getAsString() : null;

        if (correo == null || correo.isEmpty() || contrasena == null || contrasena.isEmpty()) {
            ApiUtil.error(response, 400, "Los campos correo y contrasena son obligatorios.");
            return;
        }
        if (!ApiUtil.CORREO.matcher(correo).matches()) {
            ApiUtil.error(response, 400, "El formato del correo no es válido.");
            return;
        }

        Usuario usuario = usuarioDAO.buscarPorCorreo(correo.toLowerCase());
        if (usuario == null || !PasswordUtil.verificar(contrasena, usuario.getContrasena())) {
            ApiUtil.error(response, 401, "Correo o contraseña incorrectos.");
            return;
        }

        usuario.setContrasena(null);
        HttpSession sesion = request.getSession(true);
        request.changeSessionId();
        sesion.setAttribute(SesionUtil.ATRIBUTO, usuario);
        sesion.setMaxInactiveInterval(MINUTOS_SESION * 60);

        JsonObject resultado = UsuariosApiServlet.aJson(usuario);
        resultado.addProperty("mensaje", "Sesión iniciada.");
        ApiUtil.enviar(response, 200, resultado);
    }
}
