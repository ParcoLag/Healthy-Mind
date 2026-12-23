<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="healthymind.modelo.EvaluacionTest, healthymind.modelo.EvaluacionPregunta, healthymind.modelo.EvaluacionOpcion" %>
<% String tituloPagina = "Evaluación"; %>
<%@ include file="cabecera.jsp" %>
<%
    EvaluacionTest test = (EvaluacionTest) request.getAttribute("test");
    String error = (String) request.getAttribute("error");
%>
<a class="volver" href="<%= ctx %>/evaluaciones"><i class="bi bi-arrow-left"></i>Volver a evaluaciones</a>
<h1 class="h4 fw-bold mt-2"><%= HtmlUtil.escapar(test.getNombre()) %></h1>
<p class="text-secondary"><%= HtmlUtil.escapar(test.getInstrucciones()) %></p>

<% if (error != null) { %><div class="alert alert-danger"><%= HtmlUtil.escapar(error) %></div><% } %>

<form action="<%= ctx %>/evaluaciones/test" method="post">
    <input type="hidden" name="id" value="<%= test.getIdTest() %>">
    <% for (EvaluacionPregunta p : test.getPreguntas()) { %>
    <div class="card tarjeta mb-3"><div class="card-body">
        <p class="fw-bold mb-2"><%= p.getOrden() %>. <%= HtmlUtil.escapar(p.getTexto()) %></p>
        <% for (EvaluacionOpcion o : test.getOpciones()) {
               String idCampo = "p" + p.getIdPregunta() + "_" + o.getValor(); %>
        <div class="form-check form-check-inline">
            <input class="form-check-input" type="radio" name="p<%= p.getIdPregunta() %>" id="<%= idCampo %>"
                   value="<%= o.getValor() %>" required>
            <label class="form-check-label" for="<%= idCampo %>"><%= HtmlUtil.escapar(o.getTexto()) %></label>
        </div>
        <% } %>
    </div></div>
    <% } %>

    <div class="card tarjeta mb-3"><div class="card-body">
        <div class="form-check">
            <input class="form-check-input" type="checkbox" name="acepto" id="acepto" required>
            <label class="form-check-label" for="acepto">Entiendo que este cuestionario no es un diagnóstico y que mis
                resultados podrán ser vistos por los profesionales de HealthyMind.</label>
        </div>
    </div></div>
    <button type="submit" class="btn btn-primary"><i class="bi bi-check2-circle me-1"></i>Ver mi resultado</button>
</form>
<p class="text-secondary small mt-3"><%= HtmlUtil.escapar(test.getFuente()) %></p>
<%@ include file="pie.jsp" %>
