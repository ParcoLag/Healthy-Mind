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

/**
 * Filtro de seguridad: revisa cada petición antes de llegar a su servlet.
 * - Rutas públicas: login, registro, estilos y el registro por API (POST).
 * - Resto de rutas: exigen sesión iniciada.
 * - Rutas de administración: exigen el rol ADMINISTRADOR.
 */
@WebFilter("/*")
public class AutenticacionFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        boolean esPost = "POST".equalsIgnoreCase(request.getMethod());

        // 1. Rutas públicas: pasan sin sesión
        if (esPublica(ruta, esPost)) {
            chain.doFilter(req, res);
            return;
        }

        // 2. Sin sesión: se envía al login
        Usuario usuario = SesionUtil.usuarioActual(request);
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // 3. Rutas de administración: solo para el administrador
        if (requiereAdministrador(ruta) && !usuario.esAdministrador()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Acceso permitido solo para administradores.");
            return;
        }

        chain.doFilter(req, res);
    }

    // Rutas que no necesitan haber iniciado sesión
    private boolean esPublica(String ruta, boolean esPost) {
        return ruta.equals("/") || ruta.equals("/index.jsp")
                || ruta.equals("/login") || ruta.equals("/registro")
                || ruta.equals("/prueba-api.html")
                || ruta.startsWith("/css/") || ruta.startsWith("/js/")
                || (ruta.startsWith("/api/") && esPost);   // registro por API
    }

    // Rutas reservadas al administrador
    private boolean requiereAdministrador(String ruta) {
        return ruta.equals("/listar") || ruta.equals("/eliminar")
                || ruta.equals("/usuarios.jsp") || ruta.startsWith("/api/");
    }
}
