package healthymind.modelo;

/** Resumen de un juego para el usuario: última sesión frente a la anterior. */
public class Comparativa {

    private String juego;
    private int total;            // sesiones jugadas
    private int mejor;            // mejor puntaje
    private int ultimo;           // puntaje de la última sesión
    private Integer anterior;     // puntaje de la sesión anterior (null si solo hay una)

    public String getJuego() { return juego; }
    public void setJuego(String juego) { this.juego = juego; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public int getMejor() { return mejor; }
    public void setMejor(int mejor) { this.mejor = mejor; }

    public int getUltimo() { return ultimo; }
    public void setUltimo(int ultimo) { this.ultimo = ultimo; }

    public Integer getAnterior() { return anterior; }
    public void setAnterior(Integer anterior) { this.anterior = anterior; }
}
