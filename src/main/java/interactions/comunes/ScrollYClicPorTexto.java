package interactions.comunes;

import io.appium.java_client.MobileBy;
import io.appium.java_client.TouchAction;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.touch.WaitOptions;
import io.appium.java_client.touch.offset.PointOption;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.thucydides.core.annotations.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import utils.AndroidObject;

import java.time.Duration;

import static net.serenitybdd.screenplay.Tasks.instrumented;

/**
 * Hace scroll hasta el elemento con el texto exacto y lo toca.
 * Si el elemento está apenas asomado al borde (como "Finalizar" en el comprobante,
 * que solo muestra 17 px), hace un swipe extra para que quede completo antes del clic.
 */
public class ScrollYClicPorTexto implements Interaction {

    private static final int ALTO_MINIMO_PX = 80;
    private static final int MAX_SWIPES = 3;

    private final String texto;

    public ScrollYClicPorTexto(String texto) {
        this.texto = texto;
    }

    public static ScrollYClicPorTexto enTexto(String texto) {
        return instrumented(ScrollYClicPorTexto.class, texto);
    }

    @Override
    @Step("{0} toca '#texto'")
    public <T extends Actor> void performAs(T actor) {
        AndroidDriver<?> driver = AndroidObject.androidDriver(actor);
        By porTexto = MobileBy.AndroidUIAutomator("new UiScrollable(new UiSelector().scrollable(true))"
                + ".scrollIntoView(new UiSelector().text(\"" + texto + "\"))");

        WebElement elemento = driver.findElement(porTexto);
        for (int i = 0; i < MAX_SWIPES && elemento.getRect().getHeight() < ALTO_MINIMO_PX; i++) {
            deslizarHaciaArriba(driver);
            elemento = driver.findElement(MobileBy.AndroidUIAutomator(
                    "new UiSelector().text(\"" + texto + "\")"));
        }
        elemento.click();
    }

    @SuppressWarnings("rawtypes")
    private static void deslizarHaciaArriba(AndroidDriver<?> driver) {
        Dimension pantalla = driver.manage().window().getSize();
        int x = pantalla.getWidth() / 2;
        new TouchAction(driver)
                .press(PointOption.point(x, (int) (pantalla.getHeight() * 0.70)))
                .waitAction(WaitOptions.waitOptions(Duration.ofMillis(600)))
                .moveTo(PointOption.point(x, (int) (pantalla.getHeight() * 0.40)))
                .release()
                .perform();
    }
}