package healthymind.util;

/**
 * Utilidades para mostrar texto de forma segura en páginas HTML.
 */
public final class HtmlUtil {

    /** Clase de utilidades: no se instancia. */
    private HtmlUtil() {
    }

    /**
     * Reemplaza los caracteres especiales de HTML para evitar que un dato
     * escrito por el usuario se ejecute como código (ataque XSS).
     *
     * @param texto texto original (puede ser null)
     * @return texto seguro para insertar dentro de una página HTML
     */
    public static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
