package healthymind.servlet;

import healthymind.dao.UsuarioDAO;
import healthymind.modelo.Usuario;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * Servlet que registra un usuario nuevo en la base de datos.
 * Recibe los datos del formulario registro.html mediante el método POST.
 */
@WebServlet("/registrar")
public class RegistrarUsuarioServlet extends HttpServlet {

    /** Tipo de usuario que se asigna a quien se registra desde el formulario. */
    private static final String TIPO_POR_DEFECTO = "PACIENTE";

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    /**
     * POST: recibe los datos del formulario, los guarda y muestra el resultado.
     *
     * @param request  petición con los datos del formulario
     * @param response respuesta HTML con el resultado del registro
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");

        // 1. Lectura de los parámetros del formulario
        String nombre = request.getParameter("nombre");
        String correo = request.getParameter("correo");
        String contrasena = request.getParameter("contrasena");
        String nacionalidad = request.getParameter("nacionalidad");
        String telefono = request.getParameter("telefono");

        // 2. Validación y guardado en la base de datos
        boolean exito = false;
        String mensaje;
        try {
            int edad = Integer.parseInt(request.getParameter("edad"));
            Usuario usuario = new Usuario(nombre, edad, correo, contrasena,
                    nacionalidad, telefono, TIPO_POR_DEFECTO);

            exito = usuarioDAO.insertar(usuario);
            mensaje = exito
                    ? "Usuario registrado correctamente."
                    : "No se pudo registrar el usuario. Verifica que el correo no esté repetido.";
        } catch (NumberFormatException e) {
            mensaje = "La edad debe ser un número.";
        }

        // 3. Respuesta con estilos de Bootstrap
        String tipoAlerta = exito ? "success" : "danger";
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"es\"><head><meta charset=\"UTF-8\">");
        out.println("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">");
        out.println("<title>HealthyMind</title>");
        out.println("<link rel=\"stylesheet\" href=\"https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css\">");
        out.println("</head><body class=\"bg-light\"><main class=\"container py-5\" style=\"max-width: 560px;\">");
        out.println("<div class=\"alert alert-" + tipoAlerta + "\" role=\"alert\">" + mensaje + "</div>");
        out.println("<a href=\"registro.html\" class=\"btn btn-primary\">Registrar otro usuario</a> ");
        out.println("<a href=\"listar\" class=\"btn btn-outline-primary\">Ver usuarios</a>");
        out.println("</main></body></html>");
    }
}
