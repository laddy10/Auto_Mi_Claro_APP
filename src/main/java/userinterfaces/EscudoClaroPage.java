package userinterfaces;

import net.serenitybdd.screenplay.targets.Target;
import org.openqa.selenium.By;

public class EscudoClaroPage {
    public static final Target TXT_ACEPTO_TERMINOS4 = Target.the("texto Acepto términos y condiciones")
            .located(By.xpath("//android.widget.TextView[@text=\"Acepto los\"]"));

    public static final Target BTN_ACTIVAR_ESCUDO = Target.the("Botón activar en escudo claro")
            .located(By.xpath("//android.widget.Button[@text=\"Activar\"]"));

    public static final Target RD_TELEFONO = Target.the("Radiobutton teléfono")
            .located(By.xpath("//android.widget.RadioButton[@resource-id=\"tipoContacto:0\"]"));

    public static final Target RD_6448 = Target.the("Radiobutton teléfono terminado en 6448")
            .located(By.xpath("//android.view.View[@resource-id=\"pngl2\"]/android.view.View[5]/android.widget.TextView"));

    public static final Target RD_8443 = Target.the("Radiobutton teléfono terminado en 8443")
            .located(By.xpath("//android.view.View[@resource-id=\"pngl2\"]/android.view.View[9]/android.widget.TextView"));


    public static final Target BTN_ENVIAR_PIN = Target.the("Botón Enviar pin")
            .located(By.xpath("//android.widget.Button[@resource-id=\"idBtnEnviarPin\"]"));

    public static final Target BTN_VALIDAR = Target.the("Botón Validar")
            .located(By.xpath("//android.widget.Button[@resource-id=\"idBtnEnviarSeguridad\"]"));

    public static final Target LNK_CANCELAR_SERVICIO = Target.the("Link cancelar servicio")
            .located(By.xpath("//android.widget.TextView[@text=\"Cancelar tu servicio\"]"));

    public static final Target BTN_SI_CANCELAR = Target.the("Botón Sí, cancelar")
            .located(By.xpath("//android.widget.Button[@text=\"Sí, cancelar\"]"));
}
