package tasks.PagosYConsultas;

import interactions.Scroll.Scroll;
import interactions.wait.WaitFor;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Click;
import tasks.Comunes.IngresarOtpSms;
import tasks.Comunes.ValidarComprobanteTransaccion;

import static net.serenitybdd.screenplay.Tasks.instrumented;
import static userinterfaces.EscudoClaroPage.*;
import static userinterfaces.RoamingPage.*;
import static userinterfaces.ValidacionIdentidadPage.BTN_SOLICITAR_DE_NUEVO;
import static userinterfaces.ValidacionIdentidadPage.TXT_PIN_OTP;

public class ValidarOTP implements Task {

    @Override
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(
                Click.on(RD_TELEFONO),
                WaitFor.aTime(2000),
                Click.on(RD_6448),
                Scroll.scrollUnaVista(),
                Click.on(BTN_ENVIAR_PIN), // solicita el SMS

                IngresarOtpSms.enCampo(TXT_PIN_OTP)
                        .conTextoClave("Codigo OTP")              // SMS
                        .oPorCorreoCon("PIN de validación")       // correo de Gmail
                        .reenviandoCon(BTN_SOLICITAR_DE_NUEVO)
                        .confirmandoCon(BTN_VALIDAR)
        );
    }

    public static Performable validarOTP() {
        return instrumented(ValidarOTP.class);
    }
}