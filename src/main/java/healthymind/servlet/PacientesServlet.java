package healthymind.servlet;

import healthymind.dao.RetroalimentacionDAO;
import healthymind.modelo.ResumenPaciente;
import healthymind.modelo.Usuario;
import healthymind.util.SesionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/profesional/pacientes")
public class PacientesServlet extends HttpServlet {

    private final RetroalimentacionDAO retroalimentacionDAO = new RetroalimentacionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario profesional = SesionUtil.usuarioActual(request);
        String escrita = request.getParameter("q") == null ? "" : request.getParameter("q").trim();
        String busqueda = escrita.toLowerCase();

        List<ResumenPaciente> filtrados = new ArrayList<>();
        for (ResumenPaciente p : retroalimentacionDAO.resumenPacientes(profesional.getIdUsuario())) {
            if (busqueda.isEmpty() || p.getNombre().toLowerCase().contains(busqueda)
                    || p.getCorreo().toLowerCase().contains(busqueda)) {
                filtrados.add(p);
            }
        }
        request.setAttribute("pacientes", filtrados);
        request.setAttribute("busqueda", escrita);
        request.getRequestDispatcher("/WEB-INF/vistas/pacientes.jsp").forward(request, response);
    }
}
