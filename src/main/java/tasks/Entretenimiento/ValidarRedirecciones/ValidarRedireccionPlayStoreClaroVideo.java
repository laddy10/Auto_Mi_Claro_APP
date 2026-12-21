package tasks.Entretenimiento.ValidarRedirecciones;

import static net.serenitybdd.screenplay.Tasks.instrumented;
import static userinterfaces.EntretenimientoPage.*;

import interactions.Click.ClickTextoQueContengaX;
import interactions.validations.ValidarTexto;
import interactions.wait.WaitFor;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.questions.Presence;
import net.serenitybdd.screenplay.targets.Target;
import utils.EvidenciaUtils;

public class ValidarRedireccionPlayStoreClaroVideo implements Task {

  private static final String paso = "Validar redirección a la Play Store";

  @Override
  public <T extends Actor> void performAs(T actor) {
    /* // Obtener el driver original de Appium desde el facade de Serenity
    WebDriverFacade facade = (WebDriverFacade) BrowseTheWeb.as(actor).getDriver();
    AndroidDriver driver = (AndroidDriver) facade.getProxiedDriver();

    // Activar la app Play Store
    driver.activateApp("com.android.vending");*/

    // Esperar unos segundos para que la Play Store cargue
    WaitFor.aTime(30000);

    // Validar textos visibles en Play Store
    actor.attemptsTo(ValidarTexto.validarTexto("Claro video"));

    if (isVisible(actor, TXT_ACCEPT)) {
      actor.attemptsTo(ClickTextoQueContengaX.elTextoContiene("ACCEPT ALL"));
    }

    if (isVisible(actor, TXT_DESINSTALAR)) {
      actor.attemptsTo(ValidarTexto.validarTexto("Desinstalar"));
    } else if (isVisible(actor, TXT_ABRIR)) {
      actor.attemptsTo(ValidarTexto.validarTexto("ABRIR"));
    } else if (isVisible(actor, TXT_INSTALAR)) {
    actor.attemptsTo(ValidarTexto.validarTexto("Instalar"),
            ClickTextoQueContengaX.elTextoContiene("Instalar"));
  } else if (isVisible(actor, TXT_ACTUALIZAR)) {
    actor.attemptsTo(ValidarTexto.validarTexto("ACTUALIZAR"),
            ClickTextoQueContengaX.elTextoContiene("ACTUALIZAR"));
    }
    EvidenciaUtils.registrarCaptura(paso);
  }

  private <T extends Actor> boolean isVisible(T actor, Target element) {
    return !Presence.of(element).viewedBy(actor).resolveAll().isEmpty();
  }

  public static Performable validar() {
    return instrumented(ValidarRedireccionPlayStoreClaroVideo.class);
  }
}
