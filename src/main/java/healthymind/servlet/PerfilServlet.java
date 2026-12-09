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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Edición de los datos personales (HU-03).
 * Para guardar cambios el usuario debe volver a escribir su contraseña actual.
 * Opcionalmente puede definir una contraseña nueva.
 */
@WebServlet("/perfil")
public class PerfilServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/vistas/perfil.jsp";
    private static final int CLAVE_MINIMA = 8;
    private static final List<String> CATEGORIAS = List.of("JOVEN", "ADULTO", "ADULTO_MAYOR");

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        Usuario actual = SesionUtil.usuarioActual(request);

        // 1. Lectura de datos
        Map<String, String> datos = new HashMap<>();
        for (String campo : List.of("nombre", "edad", "correo", "nacionalidad", "telefono", "categoria")) {
            datos.put(campo, valor(request.getParameter(campo)));
        }
        datos.put("correo", datos.get("correo").toLowerCase());
        String claveActual = valor(request.getParameter("claveActual"));
        String claveNueva = valor(request.getParameter("claveNueva"));
        String confirmar = valor(request.getParameter("confirmar"));

        // 2. Validaciones de los campos
        String error = validar(datos, claveNueva, confirmar);

        // 3. Verificación de la contraseña actual (se pide siempre)
        if (error == null) {
            Usuario guardado = usuarioDAO.buscarPorCorreo(actual.getCorreo());
            if (claveActual.isEmpty() || guardado == null
                    || !PasswordUtil.verificar(claveActual, guardado.getContrasena())) {
                error = "Para guardar los cambios escribe tu contraseña actual correcta.";
            }
        }

        // 4. El correo nuevo no puede pertenecer a otra cuenta
        if (error == null && !datos.get("correo").equals(actual.getCorreo())) {
            Usuario otro = usuarioDAO.buscarPorCorreo(datos.get("correo"));
            if (otro != null && otro.getIdUsuario() != actual.getIdUsuario()) {
                error = "Ese correo ya pertenece a otra cuenta.";
            }
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("datos", datos);
            request.getRequestDispatcher(VISTA).forward(request, response);
            return;
        }

        // 5. Guardado (el rol no se puede cambiar desde aquí)
        int edad = Integer.parseInt(datos.get("edad"));
        Usuario nuevo = new Usuario();
        nuevo.setIdUsuario(actual.getIdUsuario());
        nuevo.setNombre(datos.get("nombre"));
        nuevo.setEdad(edad);
        nuevo.setCorreo(datos.get("correo"));
        nuevo.setNacionalidad(datos.get("nacionalidad"));
        nuevo.setTelefono(datos.get("telefono"));
        nuevo.setTipoUsuario(actual.getTipoUsuario());
        nuevo.setCategoriaEdad(datos.get("categoria").isEmpty()
                ? Usuario.categoriaPorEdad(edad) : datos.get("categoria"));

        boolean ok = usuarioDAO.actualizar(nuevo);
        if (ok && !claveNueva.isEmpty()) {
            ok = usuarioDAO.actualizarContrasena(actual.getIdUsuario(), claveNueva);
        }

        if (!ok) {
            request.setAttribute("error", "No se pudieron guardar los cambios. Intenta de nuevo.");
            request.setAttribute("datos", datos);
            request.getRequestDispatcher(VISTA).forward(request, response);
            return;
        }

        // 6. Se actualiza la sesión con los datos nuevos
        request.getSession().setAttribute(SesionUtil.ATRIBUTO, nuevo);
        response.sendRedirect(request.getContextPath() + "/perfil?guardado=1");
    }

    private String validar(Map<String, String> d, String claveNueva, String confirmar) {
        if (d.get("nombre").isEmpty() || d.get("nombre").length() > 100) {
            return "El nombre es obligatorio (máximo 100 caracteres).";
        }
        try {
            int edad = Integer.parseInt(d.get("edad"));
            if (edad < 1 || edad > 120) {
                return "La edad debe estar entre 1 y 120.";
            }
        } catch (NumberFormatException e) {
            return "La edad debe ser un número.";
        }
        if (!d.get("correo").matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$") || d.get("correo").length() > 150) {
            return "Escribe un correo electrónico válido.";
        }
        if (!d.get("categoria").isEmpty() && !CATEGORIAS.contains(d.get("categoria"))) {
            return "La categoría de edad no es válida.";
        }
        if (!claveNueva.isEmpty()) {
            if (claveNueva.length() < CLAVE_MINIMA) {
                return "La contraseña nueva debe tener al menos " + CLAVE_MINIMA + " caracteres.";
            }
            if (!claveNueva.equals(confirmar)) {
                return "La contraseña nueva y su confirmación no coinciden.";
            }
        }
        return null;
    }

    private String valor(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
