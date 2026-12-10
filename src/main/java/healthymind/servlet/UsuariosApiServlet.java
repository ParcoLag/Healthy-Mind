package healthymind.servlet;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import healthymind.dao.UsuarioDAO;
import healthymind.modelo.Usuario;
import healthymind.util.ApiUtil;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/api/usuarios/*")
public class UsuariosApiServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public static JsonObject aJson(Usuario usuario) {
        JsonObject objeto = new JsonObject();
        objeto.addProperty("idUsuario", usuario.getIdUsuario());
        objeto.addProperty("nombre", usuario.getNombre());
        objeto.addProperty("edad", usuario.getEdad());
        objeto.addProperty("correo", usuario.getCorreo());
        objeto.addProperty("nacionalidad", usuario.getNacionalidad());
        objeto.addProperty("telefono", usuario.getTelefono());
        objeto.addProperty("tipoUsuario", usuario.getTipoUsuario());
        objeto.addProperty("categoriaEdad", usuario.getCategoriaEdad());
        return objeto;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario actual = ApiUtil.autenticado(request, response);
        if (actual == null) {
            return;
        }

        String[] partes = ApiUtil.segmentos(request);

        if (partes.length == 0) {
            if (!actual.esAdministrador()) {
                ApiUtil.error(response, 403, "Solo un administrador puede listar los usuarios.");
                return;
            }
            JsonArray resultado = new JsonArray();
            for (Usuario usuario : usuarioDAO.listar()) {
                resultado.add(aJson(usuario));
            }
            ApiUtil.enviar(response, 200, resultado);
            return;
        }

        Usuario objetivo = obtenerObjetivo(partes, actual, response);
        if (objetivo != null) {
            ApiUtil.enviar(response, 200, aJson(objetivo));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (ApiUtil.segmentos(request).length != 0) {
            ApiUtil.error(response, 404, "Ruta no encontrada.");
            return;
        }

        JsonObject datos = ApiUtil.leerJson(request, response);
        if (datos == null) {
            return;
        }

        String correo = ApiUtil.texto(datos, "correo");
        String contrasena = datos.has("contrasena") && datos.get("contrasena").isJsonPrimitive()
                && datos.get("contrasena").getAsJsonPrimitive().isString()
                ? datos.get("contrasena").getAsString() : null;

        Usuario usuario = new Usuario();
        String error = validarPerfil(datos, usuario);

        if (error == null) {
            if (correo == null || correo.isEmpty() || contrasena == null || contrasena.isEmpty()) {
                error = "Los campos correo y contrasena son obligatorios.";
            } else if (correo.length() > 254 || !ApiUtil.CORREO.matcher(correo).matches()) {
                error = "El formato del correo no es válido.";
            } else if (contrasena.length() < 12 || contrasena.length() > 128) {
                error = "La contraseña debe tener entre 12 y 128 caracteres.";
            }
        }

        if (error != null) {
            ApiUtil.error(response, 400, error);
            return;
        }

        correo = correo.toLowerCase();
        if (usuarioDAO.buscarPorCorreo(correo) != null) {
            ApiUtil.error(response, 409, "Ya existe una cuenta con ese correo.");
            return;
        }

        usuario.setCorreo(correo);
        usuario.setContrasena(contrasena);
        usuario.setTipoUsuario(Usuario.TIPO_PACIENTE);

        if (!usuarioDAO.insertar(usuario)) {
            ApiUtil.error(response, 500, "No se pudo registrar el usuario.");
            return;
        }

        Usuario creado = usuarioDAO.buscarPorCorreo(correo);
        JsonObject resultado = creado == null ? new JsonObject() : aJson(creado);
        resultado.addProperty("mensaje", "Usuario registrado correctamente.");
        ApiUtil.enviar(response, 201, resultado);
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario actual = ApiUtil.autenticado(request, response);
        if (actual == null) {
            return;
        }

        Usuario objetivo = obtenerObjetivo(ApiUtil.segmentos(request), actual, response);
        if (objetivo == null) {
            return;
        }

        JsonObject datos = ApiUtil.leerJson(request, response);
        if (datos == null) {
            return;
        }

        String error = validarPerfil(datos, objetivo);

        String tipo = ApiUtil.texto(datos, "tipoUsuario");
        if (error == null && tipo != null) {
            if (!actual.esAdministrador()) {
                ApiUtil.error(response, 403, "Solo un administrador puede cambiar el rol.");
                return;
            }
            if (!tipo.equals(Usuario.TIPO_PACIENTE) && !tipo.equals(Usuario.TIPO_PROFESIONAL)
                    && !tipo.equals(Usuario.TIPO_ADMINISTRADOR)) {
                error = "El tipoUsuario debe ser PACIENTE, PROFESIONAL o ADMINISTRADOR.";
            } else if (objetivo.esAdministrador() && !tipo.equals(Usuario.TIPO_ADMINISTRADOR)
                    && usuarioDAO.contarPorTipo(Usuario.TIPO_ADMINISTRADOR) <= 1) {
                ApiUtil.error(response, 409, "No se puede quitar el rol al único administrador.");
                return;
            } else {
                objetivo.setTipoUsuario(tipo);
            }
        }

        if (error != null) {
            ApiUtil.error(response, 400, error);
            return;
        }

        if (!usuarioDAO.actualizar(objetivo)) {
            ApiUtil.error(response, 500, "No se pudo actualizar el usuario.");
            return;
        }

        if (objetivo.getIdUsuario() == actual.getIdUsuario()) {
            objetivo.setContrasena(null);
            request.getSession().setAttribute(SesionUtil.ATRIBUTO, objetivo);
        }
        ApiUtil.enviar(response, 200, aJson(objetivo));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario actual = ApiUtil.autenticado(request, response);
        if (actual == null) {
            return;
        }

        Usuario objetivo = obtenerObjetivo(ApiUtil.segmentos(request), actual, response);
        if (objetivo == null) {
            return;
        }

        if (objetivo.esAdministrador() && usuarioDAO.contarPorTipo(Usuario.TIPO_ADMINISTRADOR) <= 1) {
            ApiUtil.error(response, 409, "No se puede eliminar al único administrador.");
            return;
        }

        if (!usuarioDAO.eliminar(objetivo.getIdUsuario())) {
            ApiUtil.error(response, 500, "No se pudo eliminar el usuario.");
            return;
        }

        if (objetivo.getIdUsuario() == actual.getIdUsuario()) {
            HttpSession sesion = request.getSession(false);
            if (sesion != null) {
                sesion.invalidate();
            }
        }
        ApiUtil.mensaje(response, 200, "Usuario eliminado.");
    }

    private Usuario obtenerObjetivo(String[] partes, Usuario actual, HttpServletResponse response)
            throws IOException {

        int id = partes.length == 1 ? ApiUtil.identificador(partes[0]) : -1;
        if (id < 1) {
            ApiUtil.error(response, 400, "El identificador del usuario no es válido.");
            return null;
        }
        if (!actual.esAdministrador() && actual.getIdUsuario() != id) {
            ApiUtil.error(response, 403, "Solo puedes consultar o modificar tu propio usuario.");
            return null;
        }
        Usuario objetivo = usuarioDAO.buscarPorId(id);
        if (objetivo == null) {
            ApiUtil.error(response, 404, "El usuario no existe.");
        }
        return objetivo;
    }

    private String validarPerfil(JsonObject datos, Usuario destino) {
        String nombre = ApiUtil.texto(datos, "nombre");
        String nacionalidad = ApiUtil.texto(datos, "nacionalidad");
        String telefono = ApiUtil.texto(datos, "telefono");
        Integer edad = ApiUtil.entero(datos, "edad");

        if (nombre == null || nombre.isEmpty() || nacionalidad == null || nacionalidad.isEmpty()
                || telefono == null || telefono.isEmpty() || edad == null) {
            return "nombre, edad, nacionalidad y telefono son obligatorios (la edad debe ser un entero).";
        }
        if (edad < 1 || edad > 120) {
            return "La edad debe estar entre 1 y 120.";
        }
        if (nombre.length() > 100 || nacionalidad.length() > 100 || telefono.length() > 30) {
            return "Uno o más campos superan la longitud permitida.";
        }

        destino.setNombre(nombre);
        destino.setEdad(edad);
        destino.setNacionalidad(nacionalidad);
        destino.setTelefono(telefono);
        return null;
    }
}
