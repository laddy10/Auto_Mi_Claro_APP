package interactions;

import io.appium.java_client.MobileBy;
import io.appium.java_client.TouchAction;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.touch.offset.PointOption;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.thucydides.core.annotations.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import utils.AndroidObject;
import utils.BotonRojoEnCaptura;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static net.serenitybdd.screenplay.Tasks.instrumented;

/**
 * Toca el botón "Conoce más" del carrusel de Escudo (contenedor H5/Griver).
 *
 * El botón vive dentro de un WebView React que NO expone su árbol de
 * accesibilidad a UiAutomator2, por eso no aparece en el source ni por texto.
 * Primero se ubica el botón en el screenshot, se toca y se verifica que el carrusel se cerró;
 * si sigue ahí, se reintenta. Si no se ve en el screenshot, se usa la estrategia en cascada:
 *   1. UiAutomator (por si en otra versión/dispositivo sí expone texto o content-desc).
 *   2. Contexto WEBVIEW (solo si la app tiene WebContents debugging habilitado).
 *   3. Coordenadas relativas, ancladas al TextView vacío del indicador de páginas
 *      (bounds [0,1773][1080,1823]), que sí aparece en el source.
 */
public class TocarConoceMas implements Interaction {

    private static final int MAX_INTENTOS = 4;
    private static final long ESPERA_CIERRE_MS = 8_000;
    private static final long PAUSA_MS = 700;

    private static final String TEXTO_PARCIAL = "Conoce m"; // evita depender de la tilde
    private static final String NATIVE_APP = "NATIVE_APP";
    private static final long IMPLICIT_WAIT_SERENITY_MS = 10_000;

    /*
     * Medido sobre un dispositivo de 1080 px de ancho:
     *   centro del indicador de páginas  y ≈ 1798
     *   centro del botón "Conoce más"    y ≈ 2132
     * La distancia (≈334 px) se guarda relativa al ancho porque el layout del
     * WebView escala con el ancho de pantalla (px CSS × densidad).
     * Confírmala en el Inspector y ajústala si hace falta.
     */
    private static final double OFFSET_DESDE_INDICADOR = 334.0 / 1080.0;
    /* Respaldo si no se encuentra el indicador: posición dentro del WebView (2132 / 2173). */
    private static final double Y_RELATIVA_EN_WEBVIEW = 2132.0 / 2173.0;

    private static final By INDICADOR_PAGINAS = By.xpath(
            "//android.view.View[@resource-id='__react-content']//android.widget.TextView");
    private static final By WEBVIEW_RAIZ = By.xpath("(//android.webkit.WebView)[1]");

    public static TocarConoceMas boton() {
        return instrumented(TocarConoceMas.class);
    }

    @Override
    @Step("{0} toca el botón 'Conoce más' del carrusel de Escudo")
    public <T extends Actor> void performAs(T actor) {
        AndroidDriver<?> driver = AndroidObject.androidDriver(actor);
        driver.manage().timeouts().implicitlyWait(1, TimeUnit.SECONDS);
        try {
            if (porImagen(driver)) {
                return;
            }
            System.out.println("[ConoceMas] El botón no se ve en el screenshot; se usa la búsqueda por texto/coordenadas");
            if (porUiAutomator(driver)) {
                return;
            }
            if (porWebView(driver)) {
                return;
            }
            porCoordenadas(driver);
        } finally {
            driver.manage().timeouts().implicitlyWait(IMPLICIT_WAIT_SERENITY_MS, TimeUnit.MILLISECONDS);
        }
    }

    /** false si el botón nunca se vio en el screenshot; falla si se tocó y el carrusel no se cerró. */
    private boolean porImagen(AndroidDriver<?> driver) {
        for (int intento = 1; intento <= MAX_INTENTOS; intento++) {
            BufferedImage captura = capturar(driver);
            int[] centro = BotonRojoEnCaptura.centro(captura);
            if (centro == null) {
                return intento > 1; // en un reintento significa que el carrusel ya se cerró
            }
            // El screenshot y las coordenadas de Appium pueden tener distinta resolución
            double escala = (double) driver.manage().window().getSize().getWidth() / captura.getWidth();
            int x = (int) Math.round(centro[0] * escala);
            int y = (int) Math.round(centro[1] * escala);
            System.out.printf("[ConoceMas] Intento %d: tap en (%d,%d)%n", intento, x, y);
            tocar(driver, x, y);

            if (seCerro(driver)) {
                System.out.println("[ConoceMas] El carrusel se cerró");
                return true;
            }
        }
        throw new AssertionError("Se tocó 'Conoce más' " + MAX_INTENTOS
                + " veces y el carrusel de Escudo sigue en pantalla");
    }

    private boolean seCerro(AndroidDriver<?> driver) {
        long limite = System.currentTimeMillis() + ESPERA_CIERRE_MS;
        while (System.currentTimeMillis() < limite) {
            pausa(PAUSA_MS);
            if (BotonRojoEnCaptura.centro(capturar(driver)) == null) {
                return true;
            }
        }
        return false;
    }

    private static BufferedImage capturar(AndroidDriver<?> driver) {
        try {
            return ImageIO.read(new ByteArrayInputStream(driver.getScreenshotAs(OutputType.BYTES)));
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el screenshot del dispositivo", e);
        }
    }

    @SuppressWarnings("rawtypes")
    private static void tocar(AndroidDriver<?> driver, int x, int y) {
        new TouchAction(driver).tap(PointOption.point(x, y)).perform();
    }

    private static void pausa(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private boolean porUiAutomator(AndroidDriver<?> driver) {
        List<? extends WebElement> elementos = driver.findElements(MobileBy.AndroidUIAutomator(
                "new UiSelector().textContains(\"" + TEXTO_PARCIAL + "\")"));
        if (elementos.isEmpty()) {
            elementos = driver.findElements(MobileBy.AndroidUIAutomator(
                    "new UiSelector().descriptionContains(\"" + TEXTO_PARCIAL + "\")"));
        }
        if (elementos.isEmpty()) {
            return false;
        }
        elementos.get(0).click();
        return true;
    }

    private boolean porWebView(AndroidDriver<?> driver) {
        String contextoWeb = null;
        for (String contexto : driver.getContextHandles()) {
            if (contexto.startsWith("WEBVIEW")) {
                contextoWeb = contexto;
                break;
            }
        }
        if (contextoWeb == null) {
            return false;
        }
        try {
            driver.context(contextoWeb);
            // Nodo más interno que contiene el texto (evita hacer clic en un contenedor padre)
            List<? extends WebElement> elementos = driver.findElements(By.xpath(
                    "//*[contains(normalize-space(.),'" + TEXTO_PARCIAL + "')"
                            + " and not(.//*[contains(normalize-space(.),'" + TEXTO_PARCIAL + "')])]"));
            if (elementos.isEmpty()) {
                return false;
            }
            elementos.get(0).click();
            return true;
        } catch (Exception e) {
            return false; // p. ej. chromedriver incompatible: seguimos con coordenadas
        } finally {
            driver.context(NATIVE_APP);
        }
    }

    private void porCoordenadas(AndroidDriver<?> driver) {
        Dimension pantalla = driver.manage().window().getSize();
        int x = pantalla.getWidth() / 2;
        int y;

        List<? extends WebElement> indicador = driver.findElements(INDICADOR_PAGINAS);
        if (!indicador.isEmpty()) {
            Rectangle r = indicador.get(0).getRect();
            y = r.getY() + r.getHeight() / 2
                    + (int) Math.round(pantalla.getWidth() * OFFSET_DESDE_INDICADOR);
        } else {
            // Se usa el WebView (no la ventana) para no caer en la barra de navegación del sistema
            Rectangle web = driver.findElement(WEBVIEW_RAIZ).getRect();
            y = web.getY() + (int) Math.round(web.getHeight() * Y_RELATIVA_EN_WEBVIEW);
        }

        tocar(driver, x, y);
    }
}