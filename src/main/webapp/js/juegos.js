/* HealthyMind - utilidades comunes de los juegos */
window.HM = {
  /** Envía el resultado al servidor y devuelve la respuesta JSON. */
  guardar: function (ctx, datos) {
    return fetch(ctx + '/juegos/guardar', {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
      body: new URLSearchParams(datos).toString()
    }).then(function (r) {
      return r.json().then(function (j) {
        if (!r.ok) { throw new Error(j.error || 'No se pudo guardar el resultado.'); }
        return j;
      });
    });
  },

  /** Muestra el resultado dentro de un contenedor (usa textContent: sin HTML inyectado). */
  mostrarResultado: function (cont, r) {
    cont.innerHTML = '';
    function linea(texto, clase) {
      var p = document.createElement('p');
      p.className = clase || 'mb-1';
      p.textContent = texto;
      cont.appendChild(p);
    }
    var titulo = document.createElement('h2');
    titulo.className = 'h4 fw-bold';
    titulo.textContent = r.puntaje + ' puntos';
    cont.appendChild(titulo);
    linea(r.detalle, 'text-secondary');

    if (r.primeraVez) {
      linea('¡Primera vez en este juego! Ya tienes un punto de partida.');
    } else if (r.esRecord) {
      linea('🏆 ¡Nuevo récord personal! (el anterior era ' + r.mejorAnterior + ')', 'mb-1 fw-bold text-success');
    } else if (r.anterior >= 0) {
      var d = r.diferencia;
      linea('Frente a tu sesión anterior (' + r.anterior + '): ' + (d > 0 ? '+' : '') + d + ' puntos.');
    }
    linea('🔥 Racha: ' + r.racha + (r.racha === 1 ? ' día' : ' días') + ' seguidos.');

    (r.logros || []).forEach(function (l) {
      linea('⭐ Logro desbloqueado: ' + l, 'mb-1 fw-bold');
    });
    cont.classList.remove('d-none');
  }
};
