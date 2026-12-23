package healthymind.servicio;

import healthymind.modelo.EvaluacionOpcion;
import healthymind.modelo.EvaluacionPregunta;
import healthymind.modelo.EvaluacionTest;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class EvaluacionServicio {

    public static final String PHQ9 = "PHQ9";
    public static final String GAD7 = "GAD7";
    public static final String ROSENBERG = "ROSENBERG";

    public static class Calculo {
        public final int puntaje;
        public final int puntajeMax;
        public final String nivel;
        public final boolean alerta;

        Calculo(int puntaje, int puntajeMax, String nivel, boolean alerta) {
            this.puntaje = puntaje;
            this.puntajeMax = puntajeMax;
            this.nivel = nivel;
            this.alerta = alerta;
        }
    }

    public Calculo calcular(EvaluacionTest test, Map<Integer, Integer> respuestas) {
        if (test.getPreguntas().isEmpty() || test.getOpciones().isEmpty()) {
            return null;
        }
        Set<Integer> validos = new HashSet<>();
        int minimo = Integer.MAX_VALUE;
        int maximo = Integer.MIN_VALUE;
        for (EvaluacionOpcion o : test.getOpciones()) {
            validos.add(o.getValor());
            minimo = Math.min(minimo, o.getValor());
            maximo = Math.max(maximo, o.getValor());
        }

        int puntaje = 0;
        boolean alerta = false;
        for (EvaluacionPregunta p : test.getPreguntas()) {
            Integer valor = respuestas.get(p.getIdPregunta());
            if (valor == null || !validos.contains(valor)) {
                return null;
            }
            puntaje += p.isInversa() ? (maximo + minimo - valor) : valor;
            if (PHQ9.equals(test.getCodigo()) && p.getOrden() == 9 && valor > 0) {
                alerta = true;
            }
        }
        int puntajeMax = test.getPreguntas().size() * maximo;
        return new Calculo(puntaje, puntajeMax, nivel(test.getCodigo(), puntaje), alerta);
    }

    public String nivel(String codigo, int puntaje) {
        if (PHQ9.equals(codigo)) {
            if (puntaje <= 4) return "Mínimo";
            if (puntaje <= 9) return "Leve";
            if (puntaje <= 14) return "Moderado";
            if (puntaje <= 19) return "Moderadamente severo";
            return "Severo";
        }
        if (GAD7.equals(codigo)) {
            if (puntaje <= 4) return "Mínima";
            if (puntaje <= 9) return "Leve";
            if (puntaje <= 14) return "Moderada";
            return "Severa";
        }
        if (ROSENBERG.equals(codigo)) {
            if (puntaje >= 30) return "Elevada";
            if (puntaje >= 26) return "Media";
            return "Baja";
        }
        return "Sin clasificar";
    }

    public String explicacion(String codigo, String nivel) {
        if (PHQ9.equals(codigo) || GAD7.equals(codigo)) {
            String tema = PHQ9.equals(codigo) ? "de tristeza o bajo estado de ánimo" : "de ansiedad";
            switch (nivel) {
                case "Mínimo":
                case "Mínima":
                    return "Tu puntaje sugiere que casi no has tenido síntomas " + tema + " en las últimas 2 semanas.";
                case "Leve":
                    return "Tu puntaje sugiere síntomas leves " + tema + ". Puede ayudarte mantener rutinas de descanso y actividad, y hablar con alguien de confianza.";
                case "Moderado":
                case "Moderada":
                    return "Tu puntaje sugiere síntomas moderados " + tema + ". Te recomendamos hablar con un profesional de la salud.";
                default:
                    return "Tu puntaje sugiere síntomas importantes " + tema + ". Es recomendable que consultes con un profesional de la salud lo antes posible.";
            }
        }
        if (ROSENBERG.equals(codigo)) {
            switch (nivel) {
                case "Elevada":
                    return "Tu puntaje sugiere una valoración de ti mismo(a) alta y saludable.";
                case "Media":
                    return "Tu puntaje sugiere una valoración de ti mismo(a) media. Es un buen punto para seguir fortaleciéndola.";
                default:
                    return "Tu puntaje sugiere una valoración de ti mismo(a) baja. Conversarlo con un profesional puede ayudarte.";
            }
        }
        return "";
    }

    public boolean requiereAtencion(String codigo, String nivel) {
        if (ROSENBERG.equals(codigo)) {
            return "Baja".equals(nivel);
        }
        return "Moderado".equals(nivel) || "Moderada".equals(nivel)
                || "Moderadamente severo".equals(nivel) || "Severo".equals(nivel) || "Severa".equals(nivel);
    }
}
