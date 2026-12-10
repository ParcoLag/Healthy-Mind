<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% String tituloPagina = "Respiración guiada"; %>
<%@ include file="cabecera.jsp" %>
<style>
    .zona { display: flex; flex-direction: column; align-items: center; padding: 2.5rem 0; }
    .circulo { width: 160px; height: 160px; border-radius: 50%; background: #1f6f5c; opacity: .85;
               transform: scale(1); }
    .instruccion { font-size: 1.5rem; font-weight: 700; margin-top: 3rem; }
</style>

<h1 class="h4 fw-bold">Respiración guiada</h1>
<p class="text-secondary">Sigue el círculo: inhala 4 segundos, mantén 4 y exhala 6. Cada ciclo dura 14 segundos.</p>

<div id="respiracion" data-ctx="<%= ctx %>" class="card tarjeta p-3" style="max-width: 460px;">
    <div class="d-flex align-items-center gap-2">
        <label for="ciclos" class="form-label mb-0">Ciclos:</label>
        <select id="ciclos" class="form-select form-select-sm" style="width: 90px;">
            <option value="3">3</option>
            <option value="5" selected>5</option>
            <option value="8">8</option>
        </select>
        <span class="ms-auto text-secondary small">Ciclo: <strong id="ciclo">-</strong></span>
    </div>
    <div class="zona">
        <div id="circulo" class="circulo"></div>
        <div id="instruccion" class="instruccion">Listo para empezar</div>
    </div>
    <div class="text-center">
        <button id="iniciar" type="button" class="btn btn-primary">Comenzar</button>
        <button id="detener" type="button" class="btn btn-outline-secondary d-none">Detener</button>
    </div>
</div>

<div id="resultado" class="card tarjeta bienvenida p-4 mt-4 d-none" style="max-width: 460px;"></div>
<a class="btn btn-link mt-3 px-0" href="<%= ctx %>/progreso">Ver mi progreso</a>

<script src="<%= ctx %>/js/juegos.js"></script>
<script src="<%= ctx %>/js/respiracion.js"></script>
<%@ include file="pie.jsp" %>
