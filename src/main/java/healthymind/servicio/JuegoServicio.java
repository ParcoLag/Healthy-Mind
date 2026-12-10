package healthymind.servicio;

import healthymind.dao.JuegoDAO;
import healthymind.dao.LogroDAO;
import healthymind.dao.NotificacionDAO;
import healthymind.modelo.Usuario;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JuegoServicio {

    public static final String MEMORIA = "Memoria de parejas";
    public static final String RESPIRACION = "Respiracion guiada";

    private final JuegoDAO juegoDAO = new JuegoDAO();
    private final LogroDAO logroDAO = new LogroDAO();
    private final NotificacionDAO notificacionDAO = new NotificacionDAO();

    public static final int PARES = 6;

    public static int calcularRacha(List<LocalDate> diasDesc) {
        if (diasDesc.isEmpty()) {
            return 0;
        }
        LocalDate hoy = LocalDate.now();
        LocalDate esperado;
        if (diasDesc.get(0).equals(hoy)) {
            esperado = hoy;
        } else if (diasDesc.get(0).equals(hoy.minusDays(1))) {
            esperado = hoy.minusDays(1);
        } else {
            return 0;
        }
        int racha = 0;
        for (LocalDate dia : diasDesc) {
            if (dia.equals(esperado)) {
                racha++;
                esperado = esperado.minusDays(1);
            } else if (dia.isBefore(esperado)) {
                break;
            }
        }
        return racha;
    }

    public Map<String, Object> registrar(Usuario usuario, String juego, int intentos, int ciclos, int duracion) {
        String titulo;
        int puntaje;
        String detalle;

        if ("MEMORIA".equals(juego)) {
            int pares = PARES;
            if (intentos < pares || intentos > 300 || duracion < pares || duracion > 3600) {
                throw new IllegalArgumentException("Los datos de la partida no son válidos.");
            }
            int errores = intentos - pares;
            int tiempoExtra = Math.max(0, duracion - pares * 5);
            puntaje = Math.max(0, 1000 - errores * 25 - tiempoExtra * 2);
            titulo = MEMORIA;
            detalle = pares + " pares, " + intentos + " intentos";
        } else if ("RESPIRACION".equals(juego)) {
            if (ciclos < 1 || ciclos > 20 || duracion < ciclos * 10 || duracion > 3600) {
                throw new IllegalArgumentException("Los datos de la sesión no son válidos.");
            }
            puntaje = ciclos * 100;
            titulo = RESPIRACION;
            detalle = ciclos + " ciclos de respiración";
        } else {
            throw new IllegalArgumentException("Juego desconocido.");
        }

        int idUsuario = usuario.getIdUsuario();
        int idActividad = juegoDAO.idActividadPorTitulo(titulo);
        if (idActividad == 0) {
            throw new IllegalStateException("La actividad '" + titulo + "' no existe. Ejecuta fase3.sql.");
        }

        int sesionesPrevias = juegoDAO.contarSesionesJuego(idUsuario, idActividad);
        int mejorAnterior = juegoDAO.mejorPuntaje(idUsuario, idActividad);
        int ultimoAnterior = juegoDAO.ultimoPuntaje(idUsuario, idActividad);

        if (!juegoDAO.guardarSesion(idUsuario, idActividad, puntaje, duracion, detalle)) {
            throw new IllegalStateException("No se pudo guardar la sesión.");
        }
        juegoDAO.marcarCompletada(idUsuario, idActividad);

        int racha = calcularRacha(juegoDAO.diasConActividad(idUsuario));
        boolean esRecord = sesionesPrevias > 0 && puntaje > mejorAnterior;

        List<String> nuevos = new ArrayList<>();
        desbloquear(idUsuario, "Primer paso", true, nuevos);
        desbloquear(idUsuario, "Constancia", racha >= 3, nuevos);
        desbloquear(idUsuario, "Mente agil", "MEMORIA".equals(juego) && puntaje >= 800, nuevos);
        desbloquear(idUsuario, "Respira hondo", "RESPIRACION".equals(juego) && ciclos >= 3, nuevos);
        desbloquear(idUsuario, "Superacion", esRecord, nuevos);
        desbloquear(idUsuario, "Explorador", juegoDAO.contarJuegosDistintos(idUsuario) >= 2, nuevos);

        if (esRecord) {
            notificacionDAO.crear(idUsuario, "¡Nuevo récord en " + titulo + ": " + puntaje + " puntos!");
        }

        Map<String, Object> r = new LinkedHashMap<>();
        r.put("puntaje", puntaje);
        r.put("detalle", detalle);
        r.put("esRecord", esRecord);
        r.put("primeraVez", sesionesPrevias == 0);
        r.put("mejorAnterior", mejorAnterior);
        r.put("anterior", ultimoAnterior);
        r.put("diferencia", ultimoAnterior < 0 ? 0 : puntaje - ultimoAnterior);
        r.put("racha", racha);
        r.put("logros", nuevos);
        return r;
    }

    private void desbloquear(int idUsuario, String logro, boolean condicion, List<String> nuevos) {
        if (condicion && logroDAO.desbloquear(idUsuario, logro)) {
            nuevos.add(logro);
            notificacionDAO.crear(idUsuario, "Desbloqueaste el logro: " + logro);
        }
    }
}
