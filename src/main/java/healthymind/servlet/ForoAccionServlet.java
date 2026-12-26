package healthymind.servlet;

import healthymind.dao.ForoDAO;
import healthymind.dao.NotificacionDAO;
import healthymind.modelo.Comentario;
import healthymind.modelo.Foro;
import healthymind.modelo.Usuario;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/foro/accion")
public class ForoAccionServlet extends HttpServlet {

    private final ForoDAO foroDAO = new ForoDAO();
    private final NotificacionDAO notificacionDAO = new NotificacionDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        Usuario usuario = SesionUtil.usuarioActual(request);
        String accion = request.getParameter("accion") == null ? "" : request.getParameter("accion");
        String base = request.getContextPath();

        Foro tema = foroDAO.buscar(entero(request.getParameter("idForo")));
        if (tema == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "El tema no existe.");
            return;
        }
        String volver = base + "/foro/ver?id=" + tema.getIdForo();
        boolean esModerador = usuario.esProfesional();

        switch (accion) {
            case "comentar":
                comentar(request, response, usuario, tema, volver);
                return;

            case "cerrar":
            case "abrir":
                if (!esModerador) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Solo los profesionales moderan temas.");
                    return;
                }
                foroDAO.cambiarEstado(tema.getIdForo(), "cerrar".equals(accion) ? Foro.CERRADO : Foro.ABIERTO);
                response.sendRedirect(volver);
                return;

            case "eliminarTema":
                if (!esModerador && tema.getIdUsuario() != usuario.getIdUsuario()) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "No puedes eliminar este tema.");
                    return;
                }
                foroDAO.eliminar(tema.getIdForo());
                response.sendRedirect(base + "/foro?ok=tema");
                return;

            case "eliminarComentario":
                Comentario comentario = foroDAO.buscarComentario(entero(request.getParameter("idComentario")));
                if (comentario == null || comentario.getIdForo() != tema.getIdForo()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "El comentario no existe.");
                    return;
                }
                if (!esModerador && comentario.getIdUsuario() != usuario.getIdUsuario()) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "No puedes eliminar este comentario.");
                    return;
                }
                foroDAO.eliminarComentario(comentario.getIdComentario());
                response.sendRedirect(volver);
                return;

            default:
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción no válida.");
        }
    }

    private void comentar(HttpServletRequest request, HttpServletResponse response, Usuario usuario,
                          Foro tema, String volver) throws IOException {

        String contenido = request.getParameter("contenido") == null ? "" : request.getParameter("contenido").trim();

        if (tema.isCerrado()) {
            response.sendRedirect(volver + "&err=cerrado");
            return;
        }
        if (contenido.isEmpty() || contenido.length() > 1000) {
            response.sendRedirect(volver + "&err=comentario");
            return;
        }
        if (foroDAO.agregarComentario(tema.getIdForo(), usuario.getIdUsuario(), contenido)
                && tema.getIdUsuario() != usuario.getIdUsuario()) {
            notificacionDAO.crear(tema.getIdUsuario(),
                    usuario.getNombre() + " comentó en tu tema: " + tema.getTitulo());
        }
        response.sendRedirect(volver);
    }

    private int entero(String texto) {
        try {
            return Integer.parseInt(texto == null ? "0" : texto.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
