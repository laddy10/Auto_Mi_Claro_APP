package interactions.comunes;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.targets.Target;
import net.thucydides.core.annotations.Step;
import org.openqa.selenium.WebElement;
import utils.AndroidObject;

import static net.serenitybdd.screenplay.Tasks.instrumented;

/**
 * Escribe el OTP tecla por tecla (KeyEvents reales), como lo haría un usuario.
 *
 * Por qué no sendKeys: en los formularios web (React) dentro del WebView, sendKeys
 * asigna el valor de golpe, igual que pegar, y no dispara keydown/keyup/input. Por eso
 * el formulario no se entera del cambio y el botón "Validar" no se habilita.
 * pressKey inyecta un evento de teclado por dígito y el formulario lo valida.
 *
 * Tampoco usa Enter (deja el valor en el reporte) ni hideKeyboard (en algunos
 * dispositivos, como el Vivo, lanza "The software keyboard cannot be hidden").
 */
public class EscribirOtp implements Interaction {

    private static final long PAUSA_ENTRE_TECLAS_MS = 150;
    private static final int INTENTOS = 2;

    private final String codigo;
    private final Target campo;

    public EscribirOtp(String codigo, Target campo) {
        this.codigo = codigo;
        this.campo = campo;
    }

    public static EscribirOtp enCampo(String codigo, Target campo) {
        return instrumented(EscribirOtp.class, codigo, campo);
    }

    @Override
    @Step("{0} ingresa el código OTP recibido por SMS")
    public <T extends Actor> void performAs(T actor) {
        AndroidDriver<?> driver = AndroidObject.androidDriver(actor);
        WebElement elemento = campo.resolveFor(actor).getWrappedElement();

        for (int intento = 1; intento <= INTENTOS; intento++) {
            elemento.click(); // da el foco al campo y abre el teclado
            borrarContenido(driver, elemento);
            teclear(driver, codigo);

            if (valorDelCampo(elemento).equals(codigo)) {
                return;
            }
            System.out.println("[OTP] El campo no quedó con el código completo, reintento " + intento);
        }
        throw new IllegalStateException("No se pudo escribir el código OTP en " + campo);
    }

    /** Borra con la tecla DEL para que el formulario también reciba el evento. */
    private void borrarContenido(AndroidDriver<?> driver, WebElement elemento) {
        int largo = valorDelCampo(elemento).length();
        if (largo == 0) {
            return;
        }
        driver.pressKey(new KeyEvent(AndroidKey.MOVE_END));
        for (int i = 0; i < largo; i++) {
            driver.pressKey(new KeyEvent(AndroidKey.DEL));
        }
    }

    private void teclear(AndroidDriver<?> driver, String texto) {
        for (char digito : texto.toCharArray()) {
            driver.pressKey(new KeyEvent(AndroidKey.valueOf("DIGIT_" + digito)));
            dormir(PAUSA_ENTRE_TECLAS_MS);
        }
    }

    private String valorDelCampo(WebElement elemento) {
        String texto = elemento.getText();
        return texto == null ? "" : texto.replaceAll("\\D", "");
    }

    private static void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}