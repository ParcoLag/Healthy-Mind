package healthymind.servlet;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import healthymind.dao.ActividadDAO;
import healthymind.modelo.Actividad;
import healthymind.modelo.Usuario;
import healthymind.util.ApiUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/actividades/*")
public class ActividadesApiServlet extends HttpServlet {

    private final ActividadDAO actividadDAO = new ActividadDAO();

    private JsonObject aJson(Actividad actividad) {
        JsonObject objeto = new JsonObject();
        objeto.addProperty("idActividad", actividad.getIdActividad());
        objeto.addProperty("titulo", actividad.getTitulo());
        objeto.addProperty("descripcion", actividad.getDescripcion());
        objeto.addProperty("tiempo", actividad.getTiempo());
        objeto.addProperty("categoria", actividad.getCategoria());
        objeto.addProperty("estadoUsuario", actividad.getEstadoUsuario());
        return objeto;
    }

    private Actividad buscar(int idUsuario, int idActividad) {
        for (Actividad actividad : actividadDAO.listarParaUsuario(idUsuario)) {
            if (actividad.getIdActividad() == idActividad) {
                return actividad;
            }
        }
        return null;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuario = ApiUtil.autenticado(request, response);
        if (usuario == null) {
            return;
        }

        String[] partes = ApiUtil.segmentos(request);

        if (partes.length == 0) {
            JsonArray resultado = new JsonArray();
            for (Actividad actividad : actividadDAO.listarParaUsuario(usuario.getIdUsuario())) {
                resultado.add(aJson(actividad));
            }
            ApiUtil.enviar(response, 200, resultado);
            return;
        }

        int id = partes.length == 1 ? ApiUtil.identificador(partes[0]) : -1;
        if (id < 1) {
            ApiUtil.error(response, 400, "El identificador de la actividad no es válido.");
            return;
        }

        Actividad actividad = buscar(usuario.getIdUsuario(), id);
        if (actividad == null) {
            ApiUtil.error(response, 404, "La actividad no existe.");
            return;
        }
        ApiUtil.enviar(response, 200, aJson(actividad));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuario = ApiUtil.autenticado(request, response);
        if (usuario == null) {
            return;
        }

        String[] partes = ApiUtil.segmentos(request);
        int id = partes.length == 2 ? ApiUtil.identificador(partes[0]) : -1;
        String accion = partes.length == 2 ? partes[1] : "";

        if (id < 1 || !(accion.equals("comenzar") || accion.equals("completar"))) {
            ApiUtil.error(response, 404, "Ruta no encontrada. Usa /api/actividades/{id}/comenzar o /completar.");
            return;
        }

        Actividad actividad = buscar(usuario.getIdUsuario(), id);
        if (actividad == null) {
            ApiUtil.error(response, 404, "La actividad no existe.");
            return;
        }

        if (accion.equals("comenzar")) {
            if (!actividadDAO.comenzar(usuario.getIdUsuario(), id)) {
                ApiUtil.error(response, 409, "La actividad ya fue iniciada.");
                return;
            }
            ApiUtil.mensaje(response, 201, "Actividad iniciada.");
            return;
        }

        if (!actividadDAO.completar(usuario.getIdUsuario(), id)) {
            ApiUtil.error(response, 409, "Solo puedes completar una actividad que esté en progreso.");
            return;
        }
        ApiUtil.mensaje(response, 200, "Actividad completada.");
    }
}
