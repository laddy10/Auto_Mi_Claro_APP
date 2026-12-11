package tasks.Prepago.RecargasyPaquetes;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static net.serenitybdd.screenplay.Tasks.instrumented;
import static net.serenitybdd.screenplay.actors.OnStage.theActorInTheSpotlight;
import static userinterfaces.PagosYConsultasPage.CHECK_ACEPTAR_TERMINOS_CONDICIONES2;
import static userinterfaces.PagosyConsultasPrePage.PAG_TERMINOS_Y_CONDICIONES;
import static utils.Constants.ABRIR_DOCUMENTO;
import static utils.Constants.RESUMEN_COMPRA;
import static utils.Constants.TERMINOS_Y_CONDICIONES_RECARGAS;

import interactions.Click.ClickTextoQueContengaX;
import interactions.Scroll.Scroll;
import interactions.comunes.Atras;
import interactions.validations.ValidarElemento;
import interactions.wait.WaitFor;
import interactions.wait.WaitForResponse;
import io.appium.java_client.TouchAction;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.touch.offset.PointOption;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Click;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import utils.AndroidObject;
import utils.CapturaDePantallaMovil;
import utils.EvidenciaUtils;

public class TerminosYCondicionesPaquetes extends AndroidObject implements Task {

  private static final By XPATH_LINK_EXACTO =
      By.xpath("//*[@text='términos y condiciones' or @text='Términos y condiciones']");
  private static final By XPATH_LINK_CONTAINS =
      By.xpath(
          "//*[contains(@text, 'términos y condiciones') or contains(@text, 'Términos y condiciones')]");
  private static final By XPATH_PAGINA_PDF =
      By.xpath("(//android.widget.ImageView[@resource-id='com.clarocolombia.miclaro:id/page'])[1]");
  private static final By XPATH_ABRIR_DOCUMENTO =
      By.xpath("//*[contains(@text, '" + ABRIR_DOCUMENTO + "')]");

  @Override
  public <T extends Actor> void performAs(T actor) {
    EvidenciaUtils.registrarCaptura("Ingresar a términos y condiciones");

    abrirDocumentoTerminos(actor);

    theActorInTheSpotlight()
        .should(seeThat(ValidarElemento.esVisible(PAG_TERMINOS_Y_CONDICIONES)));

    CapturaDePantallaMovil.tomarCapturaPantalla("captura_pantalla");
    EvidenciaUtils.registrarCaptura("Visualización documento de términos y condiciones");

    actor.attemptsTo(Scroll.scrollUnaVista());

    CapturaDePantallaMovil.tomarCapturaPantalla("captura_pantalla");
    EvidenciaUtils.registrarCaptura("Scroll en términos y condiciones");

    actor.attemptsTo(
        Atras.irAtras(),
        WaitForResponse.withText(RESUMEN_COMPRA),
        WaitFor.aTime(1000),
        Click.on(CHECK_ACEPTAR_TERMINOS_CONDICIONES2));

    CapturaDePantallaMovil.tomarCapturaPantalla("captura_pantalla");
    EvidenciaUtils.registrarCaptura("Aceptar términos y condiciones en resumen de compra");
  }

  private void abrirDocumentoTerminos(Actor actor) {
    AndroidDriver driver = androidDriver(actor);

    for (int intento = 1; intento <= 3; intento++) {
      if (intento == 1) {
        WebElement link = encontrarLinkTerminos(driver);
        if (link != null) {
          link.click();
        } else {
          actor.attemptsTo(ClickTextoQueContengaX.elTextoContiene(TERMINOS_Y_CONDICIONES_RECARGAS));
        }
      } else {
        WebElement link = encontrarLinkTerminos(driver);
        if (link != null) {
          tapSobreLinkTerminos(driver, link);
        } else {
          actor.attemptsTo(ClickTextoQueContengaX.elTextoContiene(TERMINOS_Y_CONDICIONES_RECARGAS));
        }
      }

      if (esperarDocumentoTerminos(driver, 10)) {
        break;
      }
    }
  }

  private WebElement encontrarLinkTerminos(AndroidDriver driver) {
    WebElement candidato = ultimoVisible(driver, XPATH_LINK_EXACTO);
    if (candidato != null) {
      return candidato;
    }
    return ultimoVisible(driver, XPATH_LINK_CONTAINS);
  }

  private WebElement ultimoVisible(AndroidDriver driver, By locator) {
    try {
      List<WebElement> elementos = driver.findElements(locator);
      for (int i = elementos.size() - 1; i >= 0; i--) {
        WebElement el = elementos.get(i);
        if (el.isDisplayed()) {
          return el;
        }
      }
    } catch (Exception ignored) {
    }
    return null;
  }

  private void tapSobreLinkTerminos(AndroidDriver driver, WebElement link) {
    try {
      Point loc = link.getLocation();
      Dimension size = link.getSize();
      int tapX = loc.getX() + (int) (size.getWidth() * 0.75);
      int tapY = loc.getY() + (size.getHeight() / 2);

      PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
      Sequence tap = new Sequence(finger, 1);
      tap.addAction(
          finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), tapX, tapY));
      tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
      tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
      driver.perform(Collections.singletonList(tap));
    } catch (Exception e) {
      try {
        Point loc = link.getLocation();
        Dimension size = link.getSize();
        int tapX = loc.getX() + (int) (size.getWidth() * 0.75);
        int tapY = loc.getY() + (size.getHeight() / 2);
        new TouchAction<>(driver).tap(PointOption.point(tapX, tapY)).perform();
      } catch (Exception ex) {
        try {
          link.click();
        } catch (Exception ignored) {
        }
      }
    }
  }

  private boolean esperarDocumentoTerminos(AndroidDriver driver, int timeoutSegundos) {
    try {
      driver.manage().timeouts().implicitlyWait(1, TimeUnit.SECONDS);
      for (int i = 0; i < timeoutSegundos; i++) {
        if (ultimoVisible(driver, XPATH_PAGINA_PDF) != null) {
          return true;
        }
        if (ultimoVisible(driver, XPATH_ABRIR_DOCUMENTO) != null) {
          for (int j = 0; j < 15; j++) {
            if (ultimoVisible(driver, XPATH_PAGINA_PDF) != null) {
              return true;
            }
            try {
              Thread.sleep(1000);
            } catch (InterruptedException ignored) {
            }
          }
          return ultimoVisible(driver, XPATH_PAGINA_PDF) != null;
        }
        try {
          Thread.sleep(1000);
        } catch (InterruptedException ignored) {
        }
      }
    } catch (Exception ignored) {
    } finally {
      driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
    }
    return false;
  }

  public static Performable validarTerminosYAceptar() {
    return instrumented(TerminosYCondicionesPaquetes.class);
  }

  public static Performable termiYCondPaquetesTodoIncluidoConRedes() {
    return instrumented(TerminosYCondicionesPaquetes.class);
  }
}
