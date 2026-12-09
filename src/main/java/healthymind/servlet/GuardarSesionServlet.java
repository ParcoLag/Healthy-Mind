package healthymind.servlet;

import healthymind.modelo.Usuario;
import healthymind.servicio.JuegoServicio;
import healthymind.util.SesionUtil;

import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/**
 * Recibe el resultado de una partida (lo envía el JavaScript del juego),
 * lo guarda y responde en JSON con el puntaje, la comparación, la racha y los logros.
 */
@WebServlet("/juegos/guardar")
public class GuardarSesionServlet extends HttpServlet {

    private final JuegoServicio servicio = new JuegoServicio();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        Usuario usuario = SesionUtil.usuarioActual(request);

        try {
            Map<String, Object> resultado = servicio.registrar(usuario,
                    request.getParameter("juego"),
                    entero(request.getParameter("intentos")),
                    entero(request.getParameter("ciclos")),
                    entero(request.getParameter("duracion")));
            response.getWriter().write(gson.toJson(resultado));

        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        } catch (IllegalStateException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        }
    }

    // Convierte texto a número; si falta o no es número devuelve 0
    private int entero(String texto) {
        try {
            return Integer.parseInt(texto == null ? "0" : texto.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
