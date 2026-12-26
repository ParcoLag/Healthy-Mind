<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.text.SimpleDateFormat, healthymind.modelo.Foro, healthymind.modelo.Comentario" %>
<% String tituloPagina = "Tema del foro"; %>
<%@ include file="cabecera.jsp" %>
<%!
    private String conSaltos(String texto) {
        return HtmlUtil.escapar(texto).replace("\n", "<br>");
    }
%>
<%
    Foro tema = (Foro) request.getAttribute("tema");
    List<Comentario> comentarios = (List<Comentario>) request.getAttribute("comentarios");
    String err = request.getParameter("err");
    boolean esModerador = usuarioSesion.esProfesional();
    boolean esAutorTema = tema.getIdUsuario() == usuarioSesion.getIdUsuario();
    SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");
%>
<a class="volver" href="<%= ctx %>/foro"><i class="bi bi-arrow-left"></i>Volver al foro</a>

<div class="card tarjeta mt-2 mb-4"><div class="card-body p-4">
    <div class="d-flex justify-content-between align-items-start">
        <h1 class="h4 fw-bold"><%= HtmlUtil.escapar(tema.getTitulo()) %>
            <% if (tema.isCerrado()) { %><span class="badge text-bg-secondary ms-1">Cerrado</span><% } %></h1>
        <% if (esModerador || esAutorTema) { %>
        <div class="d-flex gap-2">
            <% if (esModerador) { %>
            <form action="<%= ctx %>/foro/accion" method="post" class="m-0">
                <input type="hidden" name="idForo" value="<%= tema.getIdForo() %>">
                <input type="hidden" name="accion" value="<%= tema.isCerrado() ? "abrir" : "cerrar" %>">
                <button class="btn btn-outline-secondary btn-sm" type="submit"><%= tema.isCerrado() ? "Reabrir" : "Cerrar" %></button>
            </form>
            <% } %>
            <form action="<%= ctx %>/foro/accion" method="post" class="m-0"
                  onsubmit="return confirm('¿Eliminar este tema y todos sus comentarios?');">
                <input type="hidden" name="idForo" value="<%= tema.getIdForo() %>">
                <input type="hidden" name="accion" value="eliminarTema">
                <button class="btn btn-outline-danger btn-sm" type="submit">Eliminar</button>
            </form>
        </div>
        <% } %>
    </div>
    <p class="text-secondary small">por <%= HtmlUtil.escapar(tema.getAutor()) %> · <%= formato.format(tema.getFechaCreacion()) %></p>
    <p class="mb-0"><%= conSaltos(tema.getDescripcion()) %></p>
</div></div>

<h2 class="h5 fw-bold"><%= comentarios.size() %> comentarios</h2>

<% if (comentarios.isEmpty()) { %><p class="text-secondary">Aún no hay comentarios.</p><% } %>

<% for (Comentario c : comentarios) {
       boolean puedeBorrar = esModerador || c.getIdUsuario() == usuarioSesion.getIdUsuario(); %>
    <div class="card tarjeta mb-2"><div class="card-body py-3">
        <div class="d-flex justify-content-between">
            <div>
                <strong><%= HtmlUtil.escapar(c.getAutor()) %></strong>
                <% if ("PROFESIONAL".equals(c.getTipoAutor())) { %><span class="badge text-bg-info">Profesional</span><% } %>
                <% if ("ADMINISTRADOR".equals(c.getTipoAutor())) { %><span class="badge text-bg-dark">Administrador</span><% } %>
                <small class="text-secondary ms-2"><%= formato.format(c.getFecha()) %></small>
            </div>
            <% if (puedeBorrar) { %>
            <form action="<%= ctx %>/foro/accion" method="post" class="m-0"
                  onsubmit="return confirm('¿Eliminar este comentario?');">
                <input type="hidden" name="idForo" value="<%= tema.getIdForo() %>">
                <input type="hidden" name="idComentario" value="<%= c.getIdComentario() %>">
                <input type="hidden" name="accion" value="eliminarComentario">
                <button class="btn btn-link btn-sm text-danger p-0" type="submit">Eliminar</button>
            </form>
            <% } %>
        </div>
        <div class="mt-1"><%= conSaltos(c.getContenido()) %></div>
    </div></div>
<% } %>

<div class="card tarjeta mt-4"><div class="card-body p-4">
    <% if ("comentario".equals(err)) { %><div class="alert alert-danger">Escribe un comentario de máximo 1000 caracteres.</div><% } %>
    <% if ("cerrado".equals(err)) { %><div class="alert alert-warning">Este tema está cerrado y ya no admite comentarios.</div><% } %>
    <% if (tema.isCerrado()) { %>
        <p class="text-secondary mb-0">Este tema está cerrado: no se pueden agregar comentarios.</p>
    <% } else { %>
    <form action="<%= ctx %>/foro/accion" method="post">
        <input type="hidden" name="idForo" value="<%= tema.getIdForo() %>">
        <input type="hidden" name="accion" value="comentar">
        <div class="mb-3">
            <label for="contenido" class="form-label">Tu comentario</label>
            <textarea class="form-control" id="contenido" name="contenido" rows="3" maxlength="1000" required></textarea>
        </div>
        <button type="submit" class="btn btn-primary">Comentar</button>
    </form>
    <% } %>
</div></div>
<%@ include file="pie.jsp" %>
