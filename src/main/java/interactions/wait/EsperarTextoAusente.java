package interactions.wait;

import io.appium.java_client.MobileBy;
import io.appium.java_client.android.AndroidDriver;
import net.serenitybdd.screenplay.Actor;
import utils.AndroidObject;

import java.util.concurrent.TimeUnit;

/**
 * Comprueba que un texto deja de estar en pantalla (por ejemplo, que un popup se cerró).
 * No usa WaitUntil + isNotVisible: en Serenity 2.0.x lanza NullPointerException cuando
 * el elemento ya no existe, que es justo el caso esperado.
 */
public final class EsperarTextoAusente {

    private static final long IMPLICIT_WAIT_SERENITY_MS = 10_000;
    private static final long INTERVALO_MS = 500;

    private EsperarTextoAusente() {
    }

    /** true si el texto desaparece antes del timeout; false si sigue visible. */
    public static boolean desaparecio(Actor actor, String texto, int timeoutSegundos) {
        AndroidDriver<?> driver = AndroidObject.androidDriver(actor);
        driver.manage().timeouts().implicitlyWait(0, TimeUnit.MILLISECONDS);
        try {
            long limite = System.currentTimeMillis() + timeoutSegundos * 1000L;
            do {
                if (driver.findElements(MobileBy.AndroidUIAutomator(
                        "new UiSelector().textContains(\"" + texto + "\")")).isEmpty()) {
                    return true;
                }
                dormir(INTERVALO_MS);
            } while (System.currentTimeMillis() < limite);
            return false;
        } finally {
            driver.manage().timeouts().implicitlyWait(IMPLICIT_WAIT_SERENITY_MS, TimeUnit.MILLISECONDS);
        }
    }

    private static void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}