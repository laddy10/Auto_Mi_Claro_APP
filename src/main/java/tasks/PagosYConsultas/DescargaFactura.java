package tasks.PagosYConsultas;

import static interactions.wait.WaitElement.isVisible;
import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static net.serenitybdd.screenplay.Tasks.instrumented;
import static userinterfaces.PagosYConsultasPage.*;
import static utils.Constants.*;

import interactions.Click.ClickElementByText;
import interactions.Click.ClickForzado;
import interactions.Click.ClickTextoQueContengaX;
import interactions.Scroll.ScrollHastaTexto;
import interactions.mobile.EscribirConTeclado;
import interactions.validations.ValidarCantidadFacturas;
import interactions.validations.ValidarTexto;
import interactions.validations.ValidarTextoQueContengaX;
import interactions.validations.ValidateInformationText;
import interactions.wait.WaitFor;
import interactions.wait.WaitForResponse;
import interactions.wait.WaitForTextContains;
import models.User;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Click;
import net.serenitybdd.screenplay.actions.Enter;
import net.serenitybdd.screenplay.questions.Presence;
import net.serenitybdd.screenplay.targets.Target;
import utils.EvidenciaUtils;
import utils.TestDataProvider;

public class DescargaFactura implements Task {
  private final User user = TestDataProvider.getRealUser();
  private static final String paso1 = "Seleccionar Descarga tu factura";
  private static final String paso2 = "Verificar número de celular";
  private static final String paso3 = "Validar 6 facturas disponibles";
  private static final String paso4 = "Descargar factura";
  private static final String paso5 = "Ingresar contraseña";
  private static final String paso6 = "Verificar factura descargada";

  @Override
  public <T extends Actor> void performAs(T actor) {

    EvidenciaUtils.registrarCaptura(paso1);

    // Seleccionar "Descarga tu factura"
    actor.attemptsTo(
        ScrollHastaTexto.conTexto(DESCARGA_TU_FACTURA),
        ClickTextoQueContengaX.elTextoContiene(DESCARGA_TU_FACTURA),
        WaitForResponse.withText(POSTPAGO));

    // Verificar número de celular en pantalla
    actor.attemptsTo(
        ValidarTexto.validarTexto(POSTPAGO),
        ValidarTexto.validarTexto(DESCARGA_TU_FACTURA),
        ValidarTextoQueContengaX.elTextoContiene(user.getNumero().replace(" ", "")));
    EvidenciaUtils.registrarCaptura(paso2);

    // Validar que se encuentren disponibles 6 facturas
    actor.attemptsTo(ValidarCantidadFacturas.disponibles(6));

    EvidenciaUtils.registrarCaptura(paso3);

    // Descargar factura (primera disponible)
    actor.attemptsTo(
        WaitFor.aTime(2000),
        Click.on(ICON_DESCARGAR_FACTURA),
        WaitFor.aTime(8000)
    );
    EvidenciaUtils.registrarCaptura(paso4);

    // Ingreso de contraseña
    actor.attemptsTo(
        ClickForzado.sobre(POPUP_CONTRASENA),
        //ValidarTexto.validarTexto(ESTE_ARCHIVO_ESTA_PROTEGIDO),
        Click.on(TXT_CONTRASENA_FACTURA),
        WaitFor.aTime(5000),
        EscribirConTeclado.nativo(user.getContrasena()));
        //Enter.theValue(user.getContrasena()).into(TXT_CONTRASENA_FACTURA));
    //  IngresarMontoConTecladoNumerico.elValor(user.getContrasena()));

    EvidenciaUtils.registrarCaptura(paso5);

    actor.attemptsTo(ClickElementByText.clickElementByText(ABRIR));

    if (isVisible(actor, TXT_CONTRASENA_FACTURA)) {
      actor.attemptsTo(
              WaitFor.aTime(6000),
              ClickForzado.sobre(POPUP_CONTRASENA),
              Click.on(TXT_CONTRASENA_FACTURA),
              WaitFor.aTime(5000),
              EscribirConTeclado.nativo(user.getContrasena()),
          ClickElementByText.clickElementByText(ABRIR));
    }

    // Verificar apertura de factura
    actor.attemptsTo(WaitFor.aTime(3000));

    actor.should(seeThat(ValidateInformationText.validateInformationText(URL_FACTURA_DESCARGADA)));

    EvidenciaUtils.registrarCaptura(paso6);
  }

  private <T extends Actor> boolean isVisible(T actor, Target element) {
    return !Presence.of(element).viewedBy(actor).resolveAll().isEmpty();
  }

  public static Performable descargarFactura() {
    return instrumented(DescargaFactura.class);
  }
}
