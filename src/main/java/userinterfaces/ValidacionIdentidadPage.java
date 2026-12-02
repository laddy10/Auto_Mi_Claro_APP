package userinterfaces;

import net.serenitybdd.screenplay.targets.Target;
import org.openqa.selenium.By;

/** Pantalla "Identificación de Cliente" (ID Claro) donde se ingresa el PIN recibido por SMS. */
public class ValidacionIdentidadPage {

    public static final Target TXT_PIN_OTP = Target.the("campo PIN OTP")
            .located(By.xpath("//android.widget.EditText[@resource-id='idPinOtp']"));

    public static final Target BTN_ENVIAR_PIN = Target.the("botón Enviar PIN")
            .located(By.xpath("//android.widget.Button[@resource-id='idBtnEnviarPin']"));

    public static final Target BTN_CANCELAR_PIN = Target.the("botón Cancelar")
            .located(By.xpath("//android.widget.Button[@resource-id='idBtnCancel']"));

    public static final Target BTN_SOLICITAR_DE_NUEVO = Target.the("enlace Solicitar de nuevo")
            .located(By.xpath("//*[@resource-id='idBtnReenviarPin']"));

    public static final Target TXT_TEMPORIZADOR_PIN = Target.the("temporizador del PIN")
            .located(By.xpath("//android.widget.TextView[@resource-id='txtTimerCron']"));

    public static final Target BTN_REGRESAR = Target.the("botón Regresar")
            .located(By.xpath("//android.widget.Button[@resource-id='idBtnCancelarSeguridad']"));

    private ValidacionIdentidadPage() {
    }
}
