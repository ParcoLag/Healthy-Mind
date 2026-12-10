package healthymind.servlet;

import healthymind.dao.RecuperacionDAO;
import healthymind.dao.UsuarioDAO;
import healthymind.modelo.Usuario;
import healthymind.util.TokenUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/recuperar")
public class RecuperarServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/vistas/recuperar.jsp";
    private static final int MINUTOS_VALIDEZ = 15;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final RecuperacionDAO recuperacionDAO = new RecuperacionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String correo = request.getParameter("correo") == null ? "" : request.getParameter("correo").trim().toLowerCase();

        if (!correo.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            request.setAttribute("error", "Escribe un correo electrónico válido.");
            request.setAttribute("correo", correo);
            request.getRequestDispatcher(VISTA).forward(request, response);
            return;
        }

        Usuario usuario = usuarioDAO.buscarPorCorreo(correo);
        if (usuario != null) {
            String token = TokenUtil.generar();
            if (recuperacionDAO.crear(usuario.getIdUsuario(), TokenUtil.hash(token), MINUTOS_VALIDEZ)) {
                String enlace = request.getScheme() + "://" + request.getServerName() + ":"
                        + request.getServerPort() + request.getContextPath() + "/restablecer?token=" + token;
                System.out.println("[Recuperación de contraseña] " + correo + " -> " + enlace);
                if ("true".equalsIgnoreCase(System.getenv("RECUPERACION_DEMO"))) {
                    request.setAttribute("enlaceDemo", enlace);
                }
            }
        }

        request.setAttribute("enviado", true);
        request.setAttribute("minutos", MINUTOS_VALIDEZ);
        request.getRequestDispatcher(VISTA).forward(request, response);
    }
}
