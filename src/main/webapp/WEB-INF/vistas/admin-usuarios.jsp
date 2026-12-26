<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, healthymind.modelo.Usuario" %>
<% String tituloPagina = "Administrar usuarios"; %>
<%@ include file="cabecera.jsp" %>
<%
    List<Usuario> usuarios = (List<Usuario>) request.getAttribute("usuarios");
    List<String> roles = (List<String>) request.getAttribute("roles");
    String busqueda = (String) request.getAttribute("busqueda");
    String rolFiltro = (String) request.getAttribute("rolFiltro");
    List<Usuario> profesionales = (List<Usuario>) request.getAttribute("profesionales");
    Map<Integer, Integer> asignaciones = (Map<Integer, Integer>) request.getAttribute("asignaciones");
    String ok = request.getParameter("ok");
    String err = request.getParameter("err");
%>
<h1 class="h4 fw-bold mb-3">Administrar usuarios</h1>

<% if ("rol".equals(ok)) { %><div class="alert alert-success">El rol se actualizó.</div><% } %>
<% if ("asignacion".equals(ok)) { %><div class="alert alert-success">La asignación se actualizó.</div><% } %>
<% if ("asignar".equals(err)) { %><div class="alert alert-danger">No se pudo asignar. Solo los pacientes pueden tener un profesional asignado.</div><% } %>
<% if ("eliminado".equals(ok)) { %><div class="alert alert-success">El usuario se eliminó.</div><% } %>
<% if ("propio".equals(err)) { %><div class="alert alert-warning">No puedes modificar ni eliminar tu propia cuenta desde aquí.</div><% } %>
<% if ("ultimo".equals(err)) { %><div class="alert alert-warning">Debe quedar al menos un administrador.</div><% } %>
<% if ("noexiste".equals(err) || "rol".equals(err)) { %><div class="alert alert-danger">No se pudo completar la acción.</div><% } %>

<form class="row g-2 mb-3" action="<%= ctx %>/admin/usuarios" method="get">
    <div class="col-md-5">
        <input type="search" class="form-control" name="q" placeholder="Buscar por nombre o correo"
               value="<%= HtmlUtil.escapar(busqueda) %>">
    </div>
    <div class="col-md-4">
        <select class="form-select" name="rol">
            <option value="">Todos los roles</option>
            <% for (String r : roles) { %>
            <option value="<%= r %>" <%= r.equals(rolFiltro) ? "selected" : "" %>><%= r %></option>
            <% } %>
        </select>
    </div>
    <div class="col-md-3 d-grid"><button class="btn btn-outline-primary" type="submit">Filtrar</button></div>
</form>

<div class="card tarjeta"><div class="table-responsive">
<table class="table align-middle mb-0">
    <thead>
        <tr><th>Nombre</th><th>Correo</th><th>Edad</th><th>Categoría</th><th>Rol</th><th>Profesional asignado</th><th class="text-end">Acciones</th></tr>
    </thead>
    <tbody>
    <% for (Usuario u : usuarios) {
           boolean esYo = u.getIdUsuario() == usuarioSesion.getIdUsuario(); %>
        <tr>
            <td><%= HtmlUtil.escapar(u.getNombre()) %><% if (esYo) { %> <span class="badge text-bg-light border">Tú</span><% } %></td>
            <td><%= HtmlUtil.escapar(u.getCorreo()) %></td>
            <td><%= u.getEdad() %></td>
            <td><%= HtmlUtil.escapar(u.getCategoriaEdad() == null ? "" : u.getCategoriaEdad().replace("_", " ")) %></td>
            <td>
                <% if (esYo) { %>
                    <%= HtmlUtil.escapar(u.getTipoUsuario()) %>
                <% } else { %>
                <form action="<%= ctx %>/admin/usuarios" method="post" class="d-flex gap-1 m-0">
                    <input type="hidden" name="accion" value="rol">
                    <input type="hidden" name="id" value="<%= u.getIdUsuario() %>">
                    <select class="form-select form-select-sm" name="nuevoRol" style="min-width: 150px;">
                        <% for (String r : roles) { %>
                        <option value="<%= r %>" <%= r.equals(u.getTipoUsuario()) ? "selected" : "" %>><%= r %></option>
                        <% } %>
                    </select>
                    <button class="btn btn-sm btn-outline-primary" type="submit">Guardar</button>
                </form>
                <% } %>
            </td>
            <td>
                <% if (Usuario.TIPO_PACIENTE.equals(u.getTipoUsuario())) {
                       Integer asignado = asignaciones.get(u.getIdUsuario()); %>
                <form action="<%= ctx %>/admin/usuarios" method="post" class="d-flex gap-1 m-0">
                    <input type="hidden" name="accion" value="asignar">
                    <input type="hidden" name="id" value="<%= u.getIdUsuario() %>">
                    <select class="form-select form-select-sm" name="idProfesional" style="min-width: 170px;">
                        <option value="0" <%= asignado == null ? "selected" : "" %>>Sin asignar</option>
                        <% for (Usuario p : profesionales) { %>
                        <option value="<%= p.getIdUsuario() %>" <%= asignado != null && asignado == p.getIdUsuario() ? "selected" : "" %>><%= HtmlUtil.escapar(p.getNombre()) %></option>
                        <% } %>
                    </select>
                    <button class="btn btn-sm btn-outline-primary" type="submit">Asignar</button>
                </form>
                <% } else { %><span class="text-secondary">—</span><% } %>
            </td>
            <td class="text-end">
                <% if (!esYo) { %>
                <form action="<%= ctx %>/admin/usuarios" method="post" class="m-0"
                      onsubmit="return confirm('¿Eliminar a este usuario y todos sus datos?');">
                    <input type="hidden" name="accion" value="eliminar">
                    <input type="hidden" name="id" value="<%= u.getIdUsuario() %>">
                    <button class="btn btn-sm btn-outline-danger" type="submit">Eliminar</button>
                </form>
                <% } %>
            </td>
        </tr>
    <% } %>
    <% if (usuarios.isEmpty()) { %>
        <tr><td colspan="7" class="text-center text-secondary py-4">No hay usuarios con ese filtro.</td></tr>
    <% } %>
    </tbody>
</table></div></div>
<p class="text-secondary small mt-2"><%= usuarios.size() %> usuarios mostrados.</p>
<%@ include file="pie.jsp" %>
