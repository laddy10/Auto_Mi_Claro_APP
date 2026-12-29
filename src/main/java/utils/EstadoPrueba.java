package utils;

public class EstadoPrueba {
  public static boolean fallo = false;
  public static String pasoFallido = "";
  public static String descripcionError = "";

  /** Razón por la que el escenario no aplica en esta corrida; vacío si se ejecuta normalmente. */
  public static String motivoOmision = "";

  public static long inicio = 0L;
  public static long fin = 0L;

  public static boolean omitido() {
    return motivoOmision != null && !motivoOmision.isEmpty();
  }

  /**
   * Guarda el mensaje del error la PRIMERA vez que ocurre en el escenario (la causa raíz). Las
   * llamadas posteriores no lo sobrescriben, para no perder el error original con fallos en
   * cascada.
   */
  public static void capturarError(String msg) {
    if ((descripcionError == null || descripcionError.isEmpty())
            && msg != null
            && !msg.trim().isEmpty()) {
      descripcionError = msg.trim();
    }
  }

  public static void reset() {
    fallo = false;
    pasoFallido = null;
    descripcionError = "";
    motivoOmision = "";
    inicio = System.currentTimeMillis();
    fin = 0;
  }
}