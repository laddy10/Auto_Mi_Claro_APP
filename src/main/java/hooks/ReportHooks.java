package hooks;

import cucumber.api.Scenario;
import cucumber.api.java.After;
import cucumber.api.java.Before;
import java.util.ArrayList;
import java.util.List;
import listeners.ErrorStepListener;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.actors.OnlineCast;
import net.thucydides.core.steps.StepEventBus;
import utils.CuentaManager;
import utils.EstadoPrueba;
import utils.WordAppium;

/**
 * Hooks consolidados de Cucumber.
 *
 * <p>Responsabilidades: inicializar actores de Serenity, registrar ErrorStepListener, generar
 * reportes Word y tracking de pasos/estado.
 */
public class ReportHooks {

  private static final List<String> pasosEjecutados = new ArrayList<>();
  private static String lineaUsada = "Sin datos";
  private static String ultimoPaso = "";
  private static boolean listenerRegistrado = false;

  public static void registrarPaso(String paso) {
    pasosEjecutados.add(paso);
    ultimoPaso = paso;
  }

  public static void setLinea(String linea) {
    lineaUsada = linea;
  }

  @Before(order = 0)
  public void initScenario(Scenario scenario) {
    System.out.println("\n══════════════════════════════════════════════════════");
    System.out.println("🚀 Iniciando escenario: " + scenario.getName());
    System.out.println("══════════════════════════════════════════════════════");

    EstadoPrueba.inicio = System.currentTimeMillis();
    pasosEjecutados.clear();
    EstadoPrueba.fallo = false;
    EstadoPrueba.pasoFallido = "";
    EstadoPrueba.descripcionError = ""; // 🔹 limpiar el error del escenario anterior
    EstadoPrueba.motivoOmision = "";

    if (!listenerRegistrado) {
      try {
        ErrorStepListener errorListener = new ErrorStepListener();
        StepEventBus.getEventBus().registerListener(errorListener);
        listenerRegistrado = true;
        System.out.println("✅ [LISTENER] ErrorStepListener registrado correctamente");
      } catch (Exception e) {
        System.err.println("❌ [LISTENER] Error al registrar listener: " + e.getMessage());
        e.printStackTrace();
      }
    }

    OnStage.setTheStage(new OnlineCast());
  }

  @After(order = 1)
  public void generarReporteFinal(Scenario scenario) {
    EstadoPrueba.fin = System.currentTimeMillis();

    if (scenario.isFailed()) {
      EstadoPrueba.fallo = true;
      EstadoPrueba.pasoFallido = !pasosEjecutados.isEmpty() ? ultimoPaso : "Paso no identificado";
    }

    long duracionTotal = (EstadoPrueba.fin - EstadoPrueba.inicio) / 1000;
    long minutos = duracionTotal / 60;
    long segundos = duracionTotal % 60;
    String duracionFormato = minutos + " min " + segundos + " seg";

    String estadoFinal =
            scenario.isFailed() ? "FAILED" : EstadoPrueba.omitido() ? "SKIPPED" : "PASSED";
    String pasoFallido = scenario.isFailed() ? EstadoPrueba.pasoFallido : null;

    // 🟢 NUEVO: tag del caso (primero que empiece por @SA, sin el '@'); si no hay, el primero.
    String idEscenario = obtenerTagCaso(scenario);

    // 🟢 NUEVO: número real de la línea con la que se corre (cuenta activa en real-user.json).
    String lineaPlan;
    try {
      lineaPlan = CuentaManager.getCuentaActiva().getNumero();
    } catch (Exception e) {
      lineaPlan = "Sin datos";
    }
    if (lineaPlan == null || lineaPlan.trim().isEmpty()) {
      lineaPlan = "Sin datos";
    }

    WordAppium.generarReporte(
            scenario.getName(),
            pasosEjecutados.toArray(new String[0]),
            lineaUsada,
            duracionFormato,
            pasoFallido,
            estadoFinal,
            idEscenario, // 🟢 NUEVO
            lineaPlan); // 🟢 NUEVO

    System.out.println("══════════════════════════════════════════════════════");
    System.out.println("🏁 Escenario finalizado: " + scenario.getName());
    String icono =
            scenario.isFailed() ? "❌ " : EstadoPrueba.omitido() ? "⏭️ " : "✅ ";
    System.out.println("   Estado: " + icono + estadoFinal);
    if (EstadoPrueba.omitido()) {
      System.out.println("   Motivo: " + EstadoPrueba.motivoOmision);
    }
    System.out.println("   Duración: " + duracionFormato);
    System.out.println("══════════════════════════════════════════════════════\n");

    // Limpiar estado para el siguiente escenario
    pasosEjecutados.clear();
    EstadoPrueba.fallo = false;
    EstadoPrueba.pasoFallido = "";
    EstadoPrueba.descripcionError = "";
    EstadoPrueba.motivoOmision = "";
  }

  /** Devuelve el tag del caso, sin '@'. Prioriza los que empiezan por SA; si no, el primero. */
  private static String obtenerTagCaso(Scenario scenario) {
    if (scenario == null || scenario.getSourceTagNames() == null) {
      return "Sin tag";
    }
    String primero = null;
    for (String tag : scenario.getSourceTagNames()) {
      String limpio = tag.startsWith("@") ? tag.substring(1) : tag;
      if (primero == null) {
        primero = limpio;
      }
      if (limpio.toUpperCase().startsWith("SA")) {
        return limpio; // p.ej. SA004
      }
    }
    return (primero != null) ? primero : "Sin tag";
  }
}