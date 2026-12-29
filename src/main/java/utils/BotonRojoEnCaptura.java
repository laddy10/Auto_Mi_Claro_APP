package utils;

import java.awt.image.BufferedImage;

/**
 * Ubica en un screenshot el botón rojo ancho y centrado de los carruseles de Claro. Sirve cuando el
 * WebView no expone el botón a UiAutomator2 (sin texto ni bounds).
 */
public final class BotonRojoEnCaptura {

    /** Solo se busca en la parte baja de la pantalla. */
    private static final double INICIO_BUSQUEDA = 0.60;
    /** Rojo mínimo por fila; el texto blanco del botón interrumpe la fila, por eso no es 100 %. */
    private static final double ROJO_MIN_POR_FILA = 0.40;
    private static final double ALTO_MIN = 0.06;
    private static final double ALTO_MAX = 0.20;
    private static final double DESCENTRADO_MAX = 0.05;

    private BotonRojoEnCaptura() {}

    /**
     * Centro {x, y} del botón en píxeles del screenshot, o null si no está. Se descarta si a los lados
     * hay fondo blanco: el carrusel es una foto, y la pantalla siguiente (fondo blanco) tiene su
     * propio botón rojo, que no se debe tocar.
     */
    public static int[] centro(BufferedImage img) {
        int ancho = img.getWidth();
        int inicio = -1;
        for (int y = (int) (img.getHeight() * INICIO_BUSQUEDA); y <= img.getHeight(); y++) {
            boolean filaRoja = y < img.getHeight() && esFilaDeBoton(img, y);
            if (filaRoja && inicio < 0) {
                inicio = y;
            } else if (!filaRoja && inicio >= 0) {
                int alto = y - inicio;
                int centroY = inicio + alto / 2;
                if (alto >= ancho * ALTO_MIN && alto <= ancho * ALTO_MAX && !fondoBlanco(img, centroY)) {
                    return new int[] {ancho / 2, centroY};
                }
                inicio = -1;
            }
        }
        return null;
    }

    private static boolean esFilaDeBoton(BufferedImage img, int y) {
        int ancho = img.getWidth();
        int rojos = 0;
        int primero = -1;
        int ultimo = -1;
        for (int x = 0; x < ancho; x++) {
            if (esRojo(img.getRGB(x, y))) {
                rojos++;
                primero = primero < 0 ? x : primero;
                ultimo = x;
            }
        }
        return rojos >= ancho * ROJO_MIN_POR_FILA
                && Math.abs((primero + ultimo) / 2.0 - ancho / 2.0) <= ancho * DESCENTRADO_MAX;
    }

    private static boolean fondoBlanco(BufferedImage img, int y) {
        return esBlanco(img.getRGB((int) (img.getWidth() * 0.02), y))
                && esBlanco(img.getRGB((int) (img.getWidth() * 0.98), y));
    }

    private static boolean esRojo(int rgb) {
        return ((rgb >> 16) & 0xFF) >= 190 && ((rgb >> 8) & 0xFF) <= 80 && (rgb & 0xFF) <= 80;
    }

    private static boolean esBlanco(int rgb) {
        return ((rgb >> 16) & 0xFF) >= 235 && ((rgb >> 8) & 0xFF) >= 235 && (rgb & 0xFF) >= 235;
    }
}