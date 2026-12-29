package interactions.comunes;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.targets.Target;
import net.thucydides.core.annotations.Step;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

import static net.serenitybdd.screenplay.Tasks.instrumented;

/**
 * Toca el botón que envía el OTP, UNA sola vez.
 *
 * Por qué no Click.on: al completar el código, el formulario web se redibuja para habilitar el
 * botón. Si eso pasa entre que Serenity lo ubica y lo toca, lanza StaleElementReferenceException,
 * el código no se envía y queda un OTP solicitado sin usar (varios pueden bloquear la cuenta).
 *
 * Aquí se vuelve a ubicar el botón en cada intento. Solo se reintenta cuando el toque NO salió
 * (elemento obsoleto, ausente o deshabilitado). Si el toque salió, no se repite nunca: un segundo
 * envío podría contar como intento fallido.
 */
public class ConfirmarOtp implements Interaction {

    private static final long TIEMPO_MAX_MS = 20_000;
    private static final long PAUSA_MS = 500;

    private final Target boton;
    private final Target campo;
    private final String codigo;

    public ConfirmarOtp(Target boton, Target campo, String codigo) {
        this.boton = boton;
        this.campo = campo;
        this.codigo = codigo;
    }

    public static ConfirmarOtp con(Target boton, Target campo, String codigo) {
        return instrumented(ConfirmarOtp.class, boton, campo, codigo);
    }

    @Override
    @Step("{0} envía el código OTP")
    public <T extends Actor> void performAs(T actor) {
        long limite = System.currentTimeMillis() + TIEMPO_MAX_MS;
        String motivo;
        do {
            motivo = intentar(actor);
            if (motivo == null) {
                System.out.println("[OTP] Botón de confirmar tocado una vez");
                return;
            }
            System.out.println("[OTP] Aún no se envía el código: " + motivo);
            dormir(PAUSA_MS);
        } while (System.currentTimeMillis() < limite);
        throw new AssertionError("El código OTP NO se envió después de " + TIEMPO_MAX_MS / 1000
                + " s: " + motivo);
    }

    /** null si el botón se tocó; si no, la razón por la que el toque no salió. */
    private String intentar(Actor actor) {
        try {
            if (!digitos(campo.resolveFor(actor).getWrappedElement()).equals(codigo)) {
                return "el campo no contiene el código completo";
            }
            WebElement elemento = boton.resolveFor(actor).getWrappedElement();
            if (!elemento.isEnabled()) {
                return "el botón está deshabilitado";
            }
            elemento.click();
            return null;
        } catch (StaleElementReferenceException e) {
            return "el formulario se redibujó antes del toque";
        } catch (NoSuchElementException e) {
            return "el campo o el botón no están en pantalla";
        }
    }

    private static String digitos(WebElement elemento) {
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