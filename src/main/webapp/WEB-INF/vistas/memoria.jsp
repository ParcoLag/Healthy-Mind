<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% String tituloPagina = "Memoria de parejas"; %>
<%@ include file="cabecera.jsp" %>
<% int pares = (Integer) request.getAttribute("pares"); %>
<style>
    .carta { width: 100%; aspect-ratio: 1; font-size: 2rem; border: 2px solid #cdebdd; border-radius: .9rem;
             background: #eef8f2; cursor: pointer; transition: transform .15s; }
    .carta:hover { transform: scale(1.03); }
    .carta.abierta { background: #fff; border-color: #1f6f5c; }
    .carta.acertada { background: #d6e8f8; border-color: #3c8dd9; cursor: default; }
</style>

<h1 class="h4 fw-bold">Memoria de parejas</h1>
<p class="text-secondary">Voltea las cartas y encuentra todas las parejas con el menor número de intentos.
    Hay <strong><%= pares %> parejas</strong> por encontrar.</p>

<div class="d-flex gap-4 mb-3">
    <div>Intentos: <strong id="intentos">0</strong></div>
    <div>Tiempo: <strong id="tiempo">0</strong> s</div>
    <button id="reiniciar" type="button" class="btn btn-outline-secondary btn-sm ms-auto">Reiniciar</button>
</div>

<div style="max-width: 460px;">
    <div id="tablero" class="row row-cols-4 g-2" data-ctx="<%= ctx %>" data-pares="<%= pares %>"></div>
</div>

<div id="resultado" class="card tarjeta bienvenida p-4 mt-4 d-none" style="max-width: 460px;"></div>
<a class="btn btn-link mt-3 px-0" href="<%= ctx %>/progreso">Ver mi progreso</a>

<script src="<%= ctx %>/js/juegos.js"></script>
<script src="<%= ctx %>/js/memoria.js"></script>
<%@ include file="pie.jsp" %>
