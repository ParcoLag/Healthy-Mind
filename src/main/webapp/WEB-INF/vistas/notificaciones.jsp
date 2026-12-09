<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.text.SimpleDateFormat, healthymind.modelo.Notificacion" %>
<% String tituloPagina = "Notificaciones"; %>
<%@ include file="cabecera.jsp" %>
<%
    List<Notificacion> lista = (List<Notificacion>) request.getAttribute("notificaciones");
    SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");
%>
<div class="d-flex align-items-center mb-3">
    <h1 class="h4 fw-bold mb-0">Notificaciones</h1>
    <form action="<%= ctx %>/notificaciones" method="post" class="ms-auto m-0">
        <button type="submit" class="btn btn-outline-secondary btn-sm">Marcar todas como leídas</button>
    </form>
</div>
<% if (lista.isEmpty()) { %>
    <div class="alert alert-info">No tienes notificaciones.</div>
<% } else { %>
<div class="list-group">
    <% for (Notificacion n : lista) { %>
    <div class="list-group-item d-flex justify-content-between <%= n.isLeida() ? "" : "list-group-item-info" %>">
        <span><%= n.isLeida() ? "" : "<strong>Nueva · </strong>" %><%= HtmlUtil.escapar(n.getMensaje()) %></span>
        <small class="text-secondary"><%= formato.format(n.getFecha()) %></small>
    </div>
    <% } %>
</div>
<% } %>
<%@ include file="pie.jsp" %>
