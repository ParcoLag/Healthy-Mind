<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.text.SimpleDateFormat, healthymind.modelo.Foro" %>
<% String tituloPagina = "Foro"; %>
<%@ include file="cabecera.jsp" %>
<%
    List<Foro> temas = (List<Foro>) request.getAttribute("temas");
    String error = (String) request.getAttribute("error");
    String tituloEscrito = (String) request.getAttribute("tituloEscrito");
    String descripcionEscrita = (String) request.getAttribute("descripcionEscrita");
    boolean temaEliminado = "tema".equals(request.getParameter("ok"));
    SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");
%>
<div class="d-flex align-items-center mb-3">
    <div>
        <h1 class="h4 fw-bold mb-0">Foro</h1>
        <p class="text-secondary mb-0">Comparte tus experiencias y apoya a otras personas.</p>
    </div>
    <button class="btn btn-primary ms-auto" type="button" data-bs-toggle="collapse" data-bs-target="#nuevoTema"
            aria-expanded="<%= error != null %>">Nuevo tema</button>
</div>

<% if (temaEliminado) { %><div class="alert alert-success">El tema se eliminó.</div><% } %>

<div class="collapse <%= error != null ? "show" : "" %> mb-4" id="nuevoTema">
    <div class="card tarjeta"><div class="card-body p-4">
        <% if (error != null) { %><div class="alert alert-danger"><%= HtmlUtil.escapar(error) %></div><% } %>
        <form action="<%= ctx %>/foro" method="post">
            <div class="mb-3">
                <label for="titulo" class="form-label">Título</label>
                <input type="text" class="form-control" id="titulo" name="titulo" maxlength="150"
                       value="<%= HtmlUtil.escapar(tituloEscrito) %>" required>
            </div>
            <div class="mb-3">
                <label for="descripcion" class="form-label">¿De qué quieres hablar?</label>
                <textarea class="form-control" id="descripcion" name="descripcion" rows="4" maxlength="2000"
                          required><%= HtmlUtil.escapar(descripcionEscrita) %></textarea>
            </div>
            <button type="submit" class="btn btn-primary">Publicar tema</button>
        </form>
    </div></div>
</div>

<% if (temas.isEmpty()) { %>
    <div class="alert alert-info">Todavía no hay temas. ¡Crea el primero!</div>
<% } %>

<div class="list-group">
<% for (Foro t : temas) { %>
    <a class="list-group-item list-group-item-action py-3" href="<%= ctx %>/foro/ver?id=<%= t.getIdForo() %>">
        <div class="d-flex justify-content-between">
            <span class="fw-bold"><%= HtmlUtil.escapar(t.getTitulo()) %>
                <% if (t.isCerrado()) { %><span class="badge text-bg-secondary ms-1">Cerrado</span><% } %></span>
            <span class="badge text-bg-light border"><%= t.getTotalComentarios() %> comentarios</span>
        </div>
        <small class="text-secondary">por <%= HtmlUtil.escapar(t.getAutor()) %> · <%= formato.format(t.getFechaCreacion()) %></small>
    </a>
<% } %>
</div>
<%@ include file="pie.jsp" %>
