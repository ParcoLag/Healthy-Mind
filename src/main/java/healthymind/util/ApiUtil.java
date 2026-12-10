package healthymind.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import healthymind.modelo.Usuario;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.regex.Pattern;

public final class ApiUtil {

    public static final Pattern CORREO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final int MAXIMO_CUERPO = 20_000;

    private ApiUtil() {
    }

    public static void enviar(HttpServletResponse response, int estado, JsonElement cuerpo) throws IOException {
        response.setStatus(estado);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(cuerpo.toString());
    }

    public static void error(HttpServletResponse response, int estado, String mensaje) throws IOException {
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("error", mensaje);
        enviar(response, estado, cuerpo);
    }

    public static void mensaje(HttpServletResponse response, int estado, String mensaje) throws IOException {
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("mensaje", mensaje);
        enviar(response, estado, cuerpo);
    }

    public static JsonObject leerJson(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String tipo = request.getContentType();
        if (tipo == null || !tipo.toLowerCase().startsWith("application/json")) {
            error(response, 415, "El contenido debe ser application/json.");
            return null;
        }

        StringBuilder cuerpo = new StringBuilder();
        try (BufferedReader lector = request.getReader()) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                cuerpo.append(linea);
                if (cuerpo.length() > MAXIMO_CUERPO) {
                    error(response, 413, "La solicitud es demasiado grande.");
                    return null;
                }
            }
        }

        try {
            return JsonParser.parseString(cuerpo.toString()).getAsJsonObject();
        } catch (JsonParseException | IllegalStateException e) {
            error(response, 400, "El JSON enviado no es válido.");
            return null;
        }
    }

    public static String texto(JsonObject datos, String campo) {
        if (!datos.has(campo) || !datos.get(campo).isJsonPrimitive()
                || !datos.get(campo).getAsJsonPrimitive().isString()) {
            return null;
        }
        return datos.get(campo).getAsString().trim();
    }

    public static Integer entero(JsonObject datos, String campo) {
        if (!datos.has(campo) || !datos.get(campo).isJsonPrimitive()
                || !datos.get(campo).getAsJsonPrimitive().isNumber()) {
            return null;
        }
        String valor = datos.get(campo).getAsString();
        if (!valor.matches("-?\\d{1,9}")) {
            return null;
        }
        return Integer.valueOf(valor);
    }

    public static Usuario autenticado(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Usuario usuario = SesionUtil.usuarioActual(request);
        if (usuario == null) {
            error(response, 401, "Debes iniciar sesión en /api/login.");
        }
        return usuario;
    }

    public static String[] segmentos(HttpServletRequest request) {
        String ruta = request.getPathInfo();
        if (ruta == null || ruta.equals("/")) {
            return new String[0];
        }
        return ruta.substring(1).split("/", -1);
    }

    public static int identificador(String texto) {
        if (texto == null || !texto.matches("\\d{1,9}")) {
            return -1;
        }
        return Integer.parseInt(texto);
    }
}
