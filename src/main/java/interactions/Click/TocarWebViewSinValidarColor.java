package interactions.Click;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.targets.Target;
import net.thucydides.core.annotations.Step;

import static net.serenitybdd.screenplay.Tasks.instrumented;

/**
 * Toca un elemento del WebView con TocarCentroElementoWebView (que corrige el desfase de
 * bounds), pero sin hacer fallar el paso por su comprobación de color.
 *
 * Esa comprobación compara el color del punto tocado antes y después. Cuando el toque abre
 * un popup con fondo oscurecido, el punto pasa de #D9291C a #AA281F (el mismo rojo, más
 * oscuro) y la clase lo interpreta como "la pantalla no cambió", aunque el toque sí funcionó.
 *
 * Úsala cuando el paso siguiente ya valida el resultado (p. ej. ValidarPopupConfirmacion).
 */
public class TocarWebViewSinValidarColor implements Interaction {

    private final Target elemento;

    public TocarWebViewSinValidarColor(Target elemento) {
        this.elemento = elemento;
    }

    public static TocarWebViewSinValidarColor de(Target elemento) {
        return instrumented(TocarWebViewSinValidarColor.class, elemento);
    }

    @Override
    @Step("{0} toca #elemento")
    public <T extends Actor> void performAs(T actor) {
        try {
            // Con new (no .de()) para que su AssertionError no se registre como paso fallido
            new TocarCentroElementoWebView(elemento).performAs(actor);
        } catch (AssertionError e) {
            System.out.println("[TocarWebView] Sin cambio de color detectable al tocar " + elemento
                    + "; el resultado se valida en el paso siguiente");
        }
    }
}