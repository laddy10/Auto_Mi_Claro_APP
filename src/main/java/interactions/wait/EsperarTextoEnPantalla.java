package interactions.wait;

import io.appium.java_client.MobileBy;
import io.appium.java_client.android.AndroidDriver;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.thucydides.core.annotations.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import utils.AndroidObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static net.serenitybdd.screenplay.Tasks.instrumented;

/**
 * Espera a que aparezca en pantalla alguno de los textos indicados (textContains).
 * Si no aparece, falla mostrando los textos que SÍ había en pantalla, para saber
 * de inmediato si la app mostró un error, otra pantalla o seguía cargando.
 */
public class EsperarTextoEnPantalla implements Interaction {

    public static final String TEXTO_ENCONTRADO = "TEXTO_ENCONTRADO";
    private static final long IMPLICIT_WAIT_SERENITY_MS = 10_000;
    private static final long INTERVALO_MS = 1_000;

    private final int timeoutSegundos;
    private final String[] textos;

    public EsperarTextoEnPantalla(int timeoutSegundos, String[] textos) {
        this.timeoutSegundos = timeoutSegundos;
        this.textos = textos;
    }

    public static EsperarTextoEnPantalla alguno(int timeoutSegundos, String... textos) {
        return instrumented(EsperarTextoEnPantalla.class, timeoutSegundos, textos);
    }

    @Override
    @Step("{0} espera el resultado en pantalla")
    public <T extends Actor> void performAs(T actor) {
        AndroidDriver<?> driver = AndroidObject.androidDriver(actor);
        driver.manage().timeouts().implicitlyWait(0, TimeUnit.MILLISECONDS);
        try {
            long limite = System.currentTimeMillis() + timeoutSegundos * 1000L;
            do {
                for (String texto : textos) {
                    if (!driver.findElements(MobileBy.AndroidUIAutomator(
                            "new UiSelector().textContains(\"" + texto + "\")")).isEmpty()) {
                        actor.remember(TEXTO_ENCONTRADO, texto);
                        return;
                    }
                }
                dormir(INTERVALO_MS);
            } while (System.currentTimeMillis() < limite);

            throw new AssertionError("No apareció ninguno de los textos esperados " + String.join(" / ", textos)
                    + " en " + timeoutSegundos + " s. Textos visibles: " + textosVisibles(driver));
        } finally {
            driver.manage().timeouts().implicitlyWait(IMPLICIT_WAIT_SERENITY_MS, TimeUnit.MILLISECONDS);
        }
    }

    private static String textosVisibles(AndroidDriver<?> driver) {
        List<String> textos = new ArrayList<>();
        for (WebElement e : driver.findElements(By.xpath("//*[string-length(@text) > 0]"))) {
            try {
                textos.add(e.getText().trim());
            } catch (Exception ignorada) {
                // elemento obsoleto
            }
        }
        return textos.isEmpty() ? "(ninguno)" : String.join(" | ", textos);
    }

    private static void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}