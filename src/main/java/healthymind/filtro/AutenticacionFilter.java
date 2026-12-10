package healthymind.filtro;

import healthymind.modelo.Usuario;
import healthymind.util.SesionUtil;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebFilter("/*")
public class AutenticacionFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        boolean esPost = "POST".equalsIgnoreCase(request.getMethod());

        if (esPublica(ruta, esPost)) {
            chain.doFilter(req, res);
            return;
        }

        Usuario usuario = SesionUtil.usuarioActual(request);
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (requiereAdministrador(ruta) && !usuario.esAdministrador()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Acceso permitido solo para administradores.");
            return;
        }

        if (requiereProfesional(ruta) && !usuario.esProfesional() && !usuario.esAdministrador()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Acceso permitido solo para profesionales.");
            return;
        }

        chain.doFilter(req, res);
    }

    private boolean esPublica(String ruta, boolean esPost) {
        return ruta.equals("/") || ruta.equals("/index.jsp")
                || ruta.equals("/login") || ruta.equals("/registro")
                || ruta.equals("/recuperar") || ruta.equals("/restablecer")
                || ruta.equals("/prueba-api.html")
                || ruta.startsWith("/css/") || ruta.startsWith("/js/")
                || (ruta.startsWith("/api/") && esPost);
    }

    private boolean requiereAdministrador(String ruta) {
        return ruta.equals("/listar") || ruta.equals("/eliminar")
                || ruta.equals("/usuarios.jsp") || ruta.startsWith("/api/")
                || ruta.startsWith("/admin/");
    }

    private boolean requiereProfesional(String ruta) {
        return ruta.startsWith("/profesional/");
    }
}
