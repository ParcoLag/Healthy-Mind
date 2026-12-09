package healthymind.servlet;

import healthymind.dao.UsuarioDAO;
import healthymind.modelo.Usuario;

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
 * Registro de usuarios (caso de uso "register in the app", HU-01 y HU-08).
 * GET muestra el formulario; POST valida los datos y crea la cuenta.
 */
@WebServlet("/registro")
public class RegistroServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/vistas/registro.jsp";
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

        // 1. Lectura de los datos del formulario
        Map<String, String> datos = new HashMap<>();
        for (String campo : List.of("nombre", "edad", "correo", "nacionalidad", "telefono", "categoria")) {
            datos.put(campo, valor(request.getParameter(campo)));
        }
        datos.put("correo", datos.get("correo").toLowerCase());
        String contrasena = valor(request.getParameter("contrasena"));
        String confirmar = valor(request.getParameter("confirmar"));

        // 2. Validaciones
        String error = validar(datos, contrasena, confirmar);
        if (error == null && usuarioDAO.buscarPorCorreo(datos.get("correo")) != null) {
            error = "Ya existe una cuenta con ese correo.";
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("datos", datos);
            request.getRequestDispatcher(VISTA).forward(request, response);
            return;
        }

        // 3. Guardado: todo usuario nuevo se crea con el rol PACIENTE
        int edad = Integer.parseInt(datos.get("edad"));
        Usuario usuario = new Usuario(datos.get("nombre"), edad, datos.get("correo"), contrasena,
                datos.get("nacionalidad"), datos.get("telefono"), Usuario.TIPO_PACIENTE);
        usuario.setCategoriaEdad(datos.get("categoria").isEmpty()
                ? Usuario.categoriaPorEdad(edad) : datos.get("categoria"));

        if (usuarioDAO.insertar(usuario)) {
            response.sendRedirect(request.getContextPath() + "/login?registrado=1");
        } else {
            request.setAttribute("error", "No se pudo crear la cuenta. Intenta de nuevo.");
            request.setAttribute("datos", datos);
            request.getRequestDispatcher(VISTA).forward(request, response);
        }
    }

    // Devuelve el mensaje del primer error encontrado, o null si todo es válido
    private String validar(Map<String, String> d, String contrasena, String confirmar) {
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
        if (contrasena.length() < CLAVE_MINIMA) {
            return "La contraseña debe tener al menos " + CLAVE_MINIMA + " caracteres.";
        }
        if (!contrasena.equals(confirmar)) {
            return "Las contraseñas no coinciden.";
        }
        if (!d.get("categoria").isEmpty() && !CATEGORIAS.contains(d.get("categoria"))) {
            return "La categoría de edad no es válida.";
        }
        return null;
    }

    private String valor(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
