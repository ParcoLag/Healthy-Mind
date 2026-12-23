package healthymind.modelo;

import java.sql.Timestamp;

public class ActividadPaciente {

    private int actividadesCompletadas;
    private int actividadesEnProgreso;
    private int sesionesJuego;
    private Timestamp ultimaSesion;
    private int temasForo;
    private int comentariosForo;
    private int mensajesConsulta;
    private Timestamp ultimaConsulta;
    private int retroalimentaciones;
    private int evaluaciones;
    private Timestamp ultimaEvaluacion;

    public int getActividadesCompletadas() { return actividadesCompletadas; }
    public void setActividadesCompletadas(int actividadesCompletadas) { this.actividadesCompletadas = actividadesCompletadas; }

    public int getActividadesEnProgreso() { return actividadesEnProgreso; }
    public void setActividadesEnProgreso(int actividadesEnProgreso) { this.actividadesEnProgreso = actividadesEnProgreso; }

    public int getSesionesJuego() { return sesionesJuego; }
    public void setSesionesJuego(int sesionesJuego) { this.sesionesJuego = sesionesJuego; }

    public Timestamp getUltimaSesion() { return ultimaSesion; }
    public void setUltimaSesion(Timestamp ultimaSesion) { this.ultimaSesion = ultimaSesion; }

    public int getTemasForo() { return temasForo; }
    public void setTemasForo(int temasForo) { this.temasForo = temasForo; }

    public int getComentariosForo() { return comentariosForo; }
    public void setComentariosForo(int comentariosForo) { this.comentariosForo = comentariosForo; }

    public int getMensajesConsulta() { return mensajesConsulta; }
    public void setMensajesConsulta(int mensajesConsulta) { this.mensajesConsulta = mensajesConsulta; }

    public Timestamp getUltimaConsulta() { return ultimaConsulta; }
    public void setUltimaConsulta(Timestamp ultimaConsulta) { this.ultimaConsulta = ultimaConsulta; }

    public int getRetroalimentaciones() { return retroalimentaciones; }
    public void setRetroalimentaciones(int retroalimentaciones) { this.retroalimentaciones = retroalimentaciones; }

    public int getEvaluaciones() { return evaluaciones; }
    public void setEvaluaciones(int evaluaciones) { this.evaluaciones = evaluaciones; }

    public Timestamp getUltimaEvaluacion() { return ultimaEvaluacion; }
    public void setUltimaEvaluacion(Timestamp ultimaEvaluacion) { this.ultimaEvaluacion = ultimaEvaluacion; }
}
