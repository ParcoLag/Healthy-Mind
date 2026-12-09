/* HealthyMind - Memoria de parejas */
(function () {
  var tablero = document.getElementById('tablero');
  var ctx = tablero.dataset.ctx;
  var pares = Number(tablero.dataset.pares);
  var simbolos = ['🌿', '🌸', '☀️', '🌊', '🦋', '🍀', '⭐', '🌙'].slice(0, pares);

  var lblIntentos = document.getElementById('intentos');
  var lblTiempo = document.getElementById('tiempo');
  var panel = document.getElementById('resultado');
  var btnReiniciar = document.getElementById('reiniciar');

  var primera, segunda, bloqueado, intentos, aciertos, inicio, reloj;

  function mezclar(arr) {
    for (var i = arr.length - 1; i > 0; i--) {
      var j = Math.floor(Math.random() * (i + 1));
      var t = arr[i]; arr[i] = arr[j]; arr[j] = t;
    }
    return arr;
  }

  function segundos() { return Math.max(1, Math.round((Date.now() - inicio) / 1000)); }

  function nuevaPartida() {
    clearInterval(reloj);
    primera = segunda = null; bloqueado = false; intentos = 0; aciertos = 0; inicio = null;
    lblIntentos.textContent = '0'; lblTiempo.textContent = '0';
    panel.classList.add('d-none');
    tablero.innerHTML = '';

    mezclar(simbolos.concat(simbolos)).forEach(function (simbolo) {
      var col = document.createElement('div');
      col.className = 'col';
      var carta = document.createElement('button');
      carta.type = 'button';
      carta.className = 'carta';
      carta.dataset.simbolo = simbolo;
      carta.setAttribute('aria-label', 'Carta boca abajo');
      carta.addEventListener('click', function () { voltear(carta); });
      col.appendChild(carta);
      tablero.appendChild(col);
    });
  }

  function mostrar(carta) {
    carta.classList.add('abierta');
    carta.textContent = carta.dataset.simbolo;
    carta.setAttribute('aria-label', 'Carta ' + carta.dataset.simbolo);
  }

  function ocultar(carta) {
    carta.classList.remove('abierta');
    carta.textContent = '';
    carta.setAttribute('aria-label', 'Carta boca abajo');
  }

  function voltear(carta) {
    if (bloqueado || carta.classList.contains('abierta')) { return; }
    if (!inicio) {
      inicio = Date.now();
      reloj = setInterval(function () { lblTiempo.textContent = segundos(); }, 500);
    }
    mostrar(carta);
    if (!primera) { primera = carta; return; }

    segunda = carta;
    intentos++;
    lblIntentos.textContent = intentos;

    if (primera.dataset.simbolo === segunda.dataset.simbolo) {
      primera.classList.add('acertada'); segunda.classList.add('acertada');
      primera = segunda = null;
      aciertos++;
      if (aciertos === pares) { terminar(); }
    } else {
      bloqueado = true;
      setTimeout(function () {
        ocultar(primera); ocultar(segunda);
        primera = segunda = null; bloqueado = false;
      }, 800);
    }
  }

  function terminar() {
    clearInterval(reloj);
    var duracion = segundos();
    lblTiempo.textContent = duracion;
    panel.textContent = 'Guardando tu resultado...';
    panel.classList.remove('d-none');
    HM.guardar(ctx, { juego: 'MEMORIA', intentos: intentos, duracion: duracion })
      .then(function (r) { HM.mostrarResultado(panel, r); })
      .catch(function (e) { panel.textContent = 'Error: ' + e.message; });
  }

  btnReiniciar.addEventListener('click', nuevaPartida);
  nuevaPartida();
})();
