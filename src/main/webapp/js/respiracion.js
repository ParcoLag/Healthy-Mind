/* HealthyMind - Respiración guiada: inhala 4 s, mantén 4 s, exhala 6 s */
(function () {
  var cont = document.getElementById('respiracion');
  var ctx = cont.dataset.ctx;
  var circulo = document.getElementById('circulo');
  var texto = document.getElementById('instruccion');
  var contador = document.getElementById('ciclo');
  var selCiclos = document.getElementById('ciclos');
  var btnIniciar = document.getElementById('iniciar');
  var btnDetener = document.getElementById('detener');
  var panel = document.getElementById('resultado');

  var FASES = [
    { texto: 'Inhala', seg: 4, escala: 1.6 },
    { texto: 'Mantén', seg: 4, escala: 1.6 },
    { texto: 'Exhala', seg: 6, escala: 1 }
  ];
  var temporizador = null, activo = false;

  function fase(total, cicloActual, indice, inicio) {
    if (!activo) { return; }
    var f = FASES[indice];
    texto.textContent = f.texto;
    circulo.style.transition = 'transform ' + f.seg + 's ease-in-out';
    circulo.style.transform = 'scale(' + f.escala + ')';

    temporizador = setTimeout(function () {
      if (indice < FASES.length - 1) {
        fase(total, cicloActual, indice + 1, inicio);
      } else if (cicloActual < total) {
        contador.textContent = (cicloActual + 1) + ' de ' + total;
        fase(total, cicloActual + 1, 0, inicio);
      } else {
        terminar(total, inicio);
      }
    }, f.seg * 1000);
  }

  function terminar(total, inicio) {
    activo = false;
    btnDetener.classList.add('d-none');
    btnIniciar.classList.remove('d-none');
    selCiclos.disabled = false;
    texto.textContent = '¡Bien hecho!';
    circulo.style.transform = 'scale(1)';
    var duracion = Math.round((Date.now() - inicio) / 1000);

    panel.textContent = 'Guardando tu resultado...';
    panel.classList.remove('d-none');
    HM.guardar(ctx, { juego: 'RESPIRACION', ciclos: total, duracion: duracion })
      .then(function (r) { HM.mostrarResultado(panel, r); })
      .catch(function (e) { panel.textContent = 'Error: ' + e.message; });
  }

  btnIniciar.addEventListener('click', function () {
    var total = Number(selCiclos.value);
    activo = true;
    panel.classList.add('d-none');
    selCiclos.disabled = true;
    btnIniciar.classList.add('d-none');
    btnDetener.classList.remove('d-none');
    contador.textContent = '1 de ' + total;
    fase(total, 1, 0, Date.now());
  });

  btnDetener.addEventListener('click', function () {
    activo = false;
    clearTimeout(temporizador);
    circulo.style.transition = 'transform 1s';
    circulo.style.transform = 'scale(1)';
    texto.textContent = 'Sesión detenida (no se guarda)';
    btnDetener.classList.add('d-none');
    btnIniciar.classList.remove('d-none');
    selCiclos.disabled = false;
  });
})();
