package utils;

import interactions.Scroll.Scroll;
import interactions.wait.WaitFor;
import io.appium.java_client.android.AndroidDriver;
import java.util.List;
import java.util.concurrent.TimeUnit;
import net.serenitybdd.screenplay.Actor;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * Utilidad para hacer clic en botones ("Ver detalle del paquete" / "Comprar") anclados a una
 * tarjeta de paquete específica usando textos distintivos (precio, GB, descripción).
 */
public class PaqueteCardHelper {

  private PaqueteCardHelper() {}

  /** Hace clic en "Ver detalle del paquete" perteneciente a la tarjeta identificada por anclas. */
  public static boolean clicVerDetalleDePaquete(Actor actor, String... anclas) {
    return clicBotonEnTarjeta(actor, "Ver detalle", anclas);
  }

  /** Hace clic en "Comprar" perteneciente a la tarjeta identificada por anclas. */
  public static boolean clicComprarDePaquete(Actor actor, String... anclas) {
    return clicBotonEnTarjeta(actor, "Comprar", anclas);
  }

  private static boolean clicBotonEnTarjeta(Actor actor, String textoBoton, String... anclas) {
    if (anclas == null || anclas.length == 0) {
      return false;
    }

    StringBuilder condAnclas = new StringBuilder();
    for (int i = 0; i < anclas.length; i++) {
      if (i > 0) {
        condAnclas.append(" or ");
      }
      condAnclas.append("contains(@text, '").append(anclas[i]).append("')");
    }

    String xpath =
        "//*["
            + condAnclas
            + "]/following::*[contains(@text, '"
            + textoBoton
            + "') or @text='"
            + textoBoton
            + "']";

    AndroidDriver driver = AndroidObject.androidDriver(actor);
    for (int intento = 0; intento < 3; intento++) {
      try {
        driver.manage().timeouts().implicitlyWait(2, TimeUnit.SECONDS);
        List<WebElement> botones = driver.findElements(By.xpath(xpath));
        for (WebElement boton : botones) {
          if (boton.isDisplayed()) {
            boton.click();
            return true;
          }
        }
      } catch (Exception ignored) {
      } finally {
        try {
          driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
        } catch (Exception ignored) {
        }
      }

      if (intento < 2) {
        actor.attemptsTo(Scroll.scrollMediaVista(), WaitFor.aTime(800));
      }
    }
    return false;
  }
}
