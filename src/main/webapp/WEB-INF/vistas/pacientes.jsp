<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.text.SimpleDateFormat, healthymind.modelo.ResumenPaciente" %>
<% String tituloPagina = "Pacientes"; %>
<%@ include file="cabecera.jsp" %>
<%
    List<ResumenPaciente> pacientes = (List<ResumenPaciente>) request.getAttribute("pacientes");
    String busqueda = (String) request.getAttribute("busqueda");
    SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");
%>
<h1 class="h4 fw-bold">Pacientes</h1>
<p class="text-secondary">Revisa el avance de cada paciente y deja tu retroalimentación.</p>

<form class="row g-2 mb-3" action="<%= ctx %>/profesional/pacientes" method="get">
    <div class="col-md-8">
        <input type="search" class="form-control" name="q" placeholder="Buscar por nombre o correo"
               value="<%= HtmlUtil.escapar(busqueda) %>">
    </div>
    <div class="col-md-4 d-grid"><button class="btn btn-outline-primary" type="submit">Buscar</button></div>
</form>

<div class="card tarjeta"><div class="table-responsive">
<table class="table align-middle mb-0">
    <thead>
        <tr><th>Paciente</th><th>Categoría</th><th class="text-end">Sesiones</th><th>Última sesión</th><th></th></tr>
    </thead>
    <tbody>
    <% for (ResumenPaciente p : pacientes) { %>
        <tr>
            <td><div class="fw-bold"><%= HtmlUtil.escapar(p.getNombre()) %></div>
                <small class="text-secondary"><%= HtmlUtil.escapar(p.getCorreo()) %></small></td>
            <td><%= HtmlUtil.escapar(p.getCategoriaEdad() == null ? "" : p.getCategoriaEdad().replace("_", " ")) %></td>
            <td class="text-end"><%= p.getTotalSesiones() %></td>
            <td><%= p.getUltimaSesion() == null ? "Sin sesiones" : formato.format(p.getUltimaSesion()) %></td>
            <td class="text-end"><a class="btn btn-sm btn-primary" href="<%= ctx %>/profesional/paciente?id=<%= p.getIdUsuario() %>">Ver resultados</a></td>
        </tr>
    <% } %>
    <% if (pacientes.isEmpty()) { %>
        <tr><td colspan="5" class="text-center text-secondary py-4">No hay pacientes para mostrar.</td></tr>
    <% } %>
    </tbody>
</table></div></div>
<%@ include file="pie.jsp" %>
