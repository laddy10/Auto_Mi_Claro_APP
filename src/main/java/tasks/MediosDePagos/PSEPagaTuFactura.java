package tasks.MediosDePagos;

import static net.serenitybdd.screenplay.Tasks.instrumented;
import static net.serenitybdd.screenplay.actors.OnStage.theActorInTheSpotlight;
import static userinterfaces.MediosPagoPage.*;
import static userinterfaces.PagosyConsultasPrePage.BTN_CERRAR_POPUP;
import static utils.Constants.*;

import interactions.Click.ClickTextoQueContengaX;
import interactions.Scroll.Scroll;
import interactions.Scroll.ScrollHastaTexto;
import interactions.validations.ValidarTexto;
import interactions.wait.WaitElement;
import interactions.wait.WaitFor;
import interactions.wait.WaitForResponse;
import io.appium.java_client.MobileBy;
import io.appium.java_client.android.AndroidDriver;
import models.User;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Click;
import net.serenitybdd.screenplay.actions.Enter;
import net.serenitybdd.screenplay.questions.Presence;
import net.serenitybdd.screenplay.targets.Target;
import org.openqa.selenium.By;
import utils.AndroidObject;
import utils.EvidenciaUtils;
import utils.TestDataProvider;

import java.util.concurrent.TimeUnit;

public class PSEPagaTuFactura implements Task {

  private static final User user = TestDataProvider.getRealUser();
  private static final String paso1 = "Validar y completar formulario inicial";

  @Override
  public <T extends Actor> void performAs(T actor) {

    EvidenciaUtils.registrarCaptura(paso1);

    actor.attemptsTo(
        ValidarTexto.validarTexto(PAGO_PSE),
        Click.on(DOPDOWN_ENTIDAD_BANCARIA),
        WaitFor.aTime(2000),
        ScrollHastaTexto.conTexto(BANCO_DAVIVIENDA),
        ClickTextoQueContengaX.elTextoContiene(BANCO_DAVIVIENDA),
        WaitFor.aTime(4000),
        WaitElement.isVisible(TXT_ESCRIBE_CORREO_PSE),
        Enter.theValue(user.getEmail()).into(TXT_ESCRIBE_CORREO_PSE),
        Scroll.scrollUnaVista(),
        ClickTextoQueContengaX.elTextoContiene(IR_A_PSE),
            WaitForResponse.withText(PAGOS_EN_LINEA),
            ValidarTexto.validarTexto(PAGOS_EN_LINEA));
    }

  public static Performable validarRedireccionPSEPagaTuFactura() {
    return instrumented(PSEPagaTuFactura.class);
  }
}
