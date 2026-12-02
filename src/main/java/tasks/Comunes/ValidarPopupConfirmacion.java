package tasks.Comunes;

import interactions.Click.TocarCentroElementoWebView;
import interactions.wait.EsperarTextoAusente;
import interactions.wait.EsperarTextoEnPantalla;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.targets.Target;
import net.thucydides.core.annotations.Step;
import org.openqa.selenium.By;
import utils.EvidenciaUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static net.serenitybdd.screenplay.Tasks.instrumented;

/**
 * Valida un popup de confirmación (WebView) y lo cierra.
 *
 * Uso:
 *   ValidarPopupConfirmacion.conTitulo("Tu paquete ha sido activado")
 *       .yTextos("SMS con la descripci", "Reinicia tu equipo")
 *       .cerrandoCon("Cerrar")
 *
 * - Busca por fragmentos de texto (textContains): no depende de tildes ni saltos de línea.
 * - Si el popup no aparece, falla mostrando los textos que sí había en pantalla.
 * - El botón de cierre se busca por @text, NO por content-desc: la barra superior del
 *   contenedor H5 tiene otro botón con content-desc="Cerrar" que cierra todo el módulo.
 * - El tap se hace con TocarCentroElementoWebView porque en algunos dispositivos los
 *   bounds que reporta el WebView están desfasados respecto a lo que se ve en pantalla.
 */
public class ValidarPopupConfirmacion implements Task {

    private static final int TIMEOUT_TEXTOS_SECUNDARIOS_SEG = 5;
    private static final int TIMEOUT_CIERRE_SEG = 8;
    private static final int INTENTOS_CIERRE = 2;

    private final String titulo;
    private final List<String> textos = new ArrayList<>();
    private String textoBotonCerrar;
    private int timeoutSegundos = 60;

    public ValidarPopupConfirmacion(String titulo) {
        this.titulo = titulo;
    }

    public static ValidarPopupConfirmacion conTitulo(String titulo) {
        return instrumented(ValidarPopupConfirmacion.class, titulo);
    }

    public ValidarPopupConfirmacion yTextos(String... textosEsperados) {
        this.textos.addAll(Arrays.asList(textosEsperados));
        return this;
    }

    public ValidarPopupConfirmacion cerrandoCon(String textoBoton) {
        this.textoBotonCerrar = textoBoton;
        return this;
    }

    public ValidarPopupConfirmacion esperandoMaximo(int segundos) {
        this.timeoutSegundos = segundos;
        return this;
    }

    @Override
    @Step("{0} valida el popup '#titulo'")
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(EsperarTextoEnPantalla.alguno(timeoutSegundos, titulo));

        for (String texto : textos) {
            actor.attemptsTo(EsperarTextoEnPantalla.alguno(TIMEOUT_TEXTOS_SECUNDARIOS_SEG, texto));
        }

        EvidenciaUtils.registrarCaptura("Popup de confirmación: " + titulo);

        if (textoBotonCerrar != null) {
            cerrarPopup(actor);
            EvidenciaUtils.registrarCaptura("Popup cerrado");
        }
    }

    private <T extends Actor> void cerrarPopup(T actor) {
        Target botonCerrar = Target.the("botón " + textoBotonCerrar + " del popup").located(By.xpath(
                "//*[@package!='com.android.systemui']"
                        + "[(self::android.widget.TextView or self::android.widget.Button)"
                        + " and @text='" + textoBotonCerrar + "']"));

        for (int intento = 1; intento <= INTENTOS_CIERRE; intento++) {
            tocarSinValidarColor(actor, botonCerrar);
            if (EsperarTextoAusente.desaparecio(actor, titulo, TIMEOUT_CIERRE_SEG)) {
                return;
            }
            System.out.println("[Popup] Sigue visible después de tocar '" + textoBotonCerrar
                    + "', intento " + intento + " de " + INTENTOS_CIERRE);
        }
        throw new AssertionError("El popup '" + titulo + "' se validó, pero no se cerró al tocar '"
                + textoBotonCerrar + "' (" + INTENTOS_CIERRE + " intentos).");
    }

    /**
     * Usa TocarCentroElementoWebView para ubicar el botón real (corrige el desfase del WebView),
     * pero sin su validación de color: esa validación compara el color del punto tocado antes y
     * después, y al cerrar el popup puede quedar debajo otro elemento rojo (p. ej. el botón
     * "Activar") en el mismo punto, así que reporta "la pantalla no cambió" aunque sí se cerró.
     *
     * Se crea con new (no con .de(), que es instrumented) para que su AssertionError no quede
     * registrado como paso fallido en Serenity. El criterio real es que el título desaparezca.
     */
    private <T extends Actor> void tocarSinValidarColor(T actor, Target boton) {
        try {
            new TocarCentroElementoWebView(boton).performAs(actor);
        } catch (AssertionError e) {
            System.out.println("[Popup] TocarCentro no detectó cambio de color en el punto tocado;"
                    + " se verifica el cierre por el título del popup");
        }
    }
}