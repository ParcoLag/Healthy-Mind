package healthymind.servlet;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import healthymind.dao.ForoDAO;
import healthymind.dao.NotificacionDAO;
import healthymind.modelo.Comentario;
import healthymind.modelo.Foro;
import healthymind.modelo.Usuario;
import healthymind.util.ApiUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/foros/*")
public class ForosApiServlet extends HttpServlet {

    private final ForoDAO foroDAO = new ForoDAO();
    private final NotificacionDAO notificacionDAO = new NotificacionDAO();

    private JsonObject aJson(Foro foro) {
        JsonObject objeto = new JsonObject();
        objeto.addProperty("idForo", foro.getIdForo());
        objeto.addProperty("titulo", foro.getTitulo());
        objeto.addProperty("descripcion", foro.getDescripcion());
        objeto.addProperty("estado", foro.getEstado());
        objeto.addProperty("autor", foro.getAutor());
        objeto.addProperty("fechaCreacion", String.valueOf(foro.getFechaCreacion()));
        objeto.addProperty("totalComentarios", foro.getTotalComentarios());
        return objeto;
    }

    private JsonObject aJson(Comentario comentario) {
        JsonObject objeto = new JsonObject();
        objeto.addProperty("idComentario", comentario.getIdComentario());
        objeto.addProperty("contenido", comentario.getContenido());
        objeto.addProperty("autor", comentario.getAutor());
        objeto.addProperty("tipoAutor", comentario.getTipoAutor());
        objeto.addProperty("fecha", String.valueOf(comentario.getFecha()));
        return objeto;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (ApiUtil.autenticado(request, response) == null) {
            return;
        }

        String[] partes = ApiUtil.segmentos(request);

        if (partes.length == 0) {
            JsonArray resultado = new JsonArray();
            for (Foro foro : foroDAO.listar()) {
                resultado.add(aJson(foro));
            }
            ApiUtil.enviar(response, 200, resultado);
            return;
        }

        int id = partes.length == 1 ? ApiUtil.identificador(partes[0]) : -1;
        if (id < 1) {
            ApiUtil.error(response, 400, "El identificador del tema no es válido.");
            return;
        }

        Foro foro = foroDAO.buscar(id);
        if (foro == null) {
            ApiUtil.error(response, 404, "El tema no existe.");
            return;
        }

        JsonObject resultado = aJson(foro);
        JsonArray comentarios = new JsonArray();
        for (Comentario comentario : foroDAO.comentarios(id)) {
            comentarios.add(aJson(comentario));
        }
        resultado.add("comentarios", comentarios);
        ApiUtil.enviar(response, 200, resultado);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuario = ApiUtil.autenticado(request, response);
        if (usuario == null) {
            return;
        }

        String[] partes = ApiUtil.segmentos(request);

        if (partes.length == 0) {
            crearTema(request, response, usuario);
            return;
        }

        int id = partes.length == 2 ? ApiUtil.identificador(partes[0]) : -1;
        if (id < 1 || !partes[1].equals("comentarios")) {
            ApiUtil.error(response, 404, "Ruta no encontrada. Usa /api/foros o /api/foros/{id}/comentarios.");
            return;
        }
        comentar(request, response, usuario, id);
    }

    private void crearTema(HttpServletRequest request, HttpServletResponse response, Usuario usuario)
            throws IOException {

        JsonObject datos = ApiUtil.leerJson(request, response);
        if (datos == null) {
            return;
        }

        String titulo = ApiUtil.texto(datos, "titulo");
        String descripcion = ApiUtil.texto(datos, "descripcion");

        if (titulo == null || titulo.length() < 3 || titulo.length() > 150) {
            ApiUtil.error(response, 400, "El título debe tener entre 3 y 150 caracteres.");
            return;
        }
        if (descripcion == null || descripcion.isEmpty() || descripcion.length() > 2000) {
            ApiUtil.error(response, 400, "La descripción es obligatoria (máximo 2000 caracteres).");
            return;
        }

        int idNuevo = foroDAO.crear(titulo, descripcion, usuario.getIdUsuario());
        if (idNuevo == 0) {
            ApiUtil.error(response, 500, "No se pudo crear el tema.");
            return;
        }

        JsonObject resultado = new JsonObject();
        resultado.addProperty("idForo", idNuevo);
        resultado.addProperty("mensaje", "Tema creado.");
        ApiUtil.enviar(response, 201, resultado);
    }

    private void comentar(HttpServletRequest request, HttpServletResponse response, Usuario usuario, int idForo)
            throws IOException {

        Foro foro = foroDAO.buscar(idForo);
        if (foro == null) {
            ApiUtil.error(response, 404, "El tema no existe.");
            return;
        }

        JsonObject datos = ApiUtil.leerJson(request, response);
        if (datos == null) {
            return;
        }

        String contenido = ApiUtil.texto(datos, "contenido");
        if (contenido == null || contenido.isEmpty() || contenido.length() > 1000) {
            ApiUtil.error(response, 400, "El contenido es obligatorio (máximo 1000 caracteres).");
            return;
        }
        if (foro.isCerrado()) {
            ApiUtil.error(response, 409, "El tema está cerrado y no admite comentarios.");
            return;
        }
        if (!foroDAO.agregarComentario(idForo, usuario.getIdUsuario(), contenido)) {
            ApiUtil.error(response, 500, "No se pudo guardar el comentario.");
            return;
        }
        if (foro.getIdUsuario() != usuario.getIdUsuario()) {
            notificacionDAO.crear(foro.getIdUsuario(),
                    usuario.getNombre() + " comentó en tu tema: " + foro.getTitulo());
        }
        ApiUtil.mensaje(response, 201, "Comentario agregado.");
    }
}
