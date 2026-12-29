package interactions.wait;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.thucydides.core.annotations.Step;
import utils.PantallaRapida;

import static net.serenitybdd.screenplay.Tasks.instrumented;

/**
 * Espera a que aparezca en pantalla alguno de los textos indicados (coincidencia parcial).
 * No importa si la app separa las palabras con espacio normal, U+00A0 o salto de línea.
 * Si no aparece, falla mostrando los textos que SÍ había en pantalla, para saber
 * de inmediato si la app mostró un error, otra pantalla o seguía cargando.
 */
public class EsperarTextoEnPantalla implements Interaction {

    public static final String TEXTO_ENCONTRADO = "TEXTO_ENCONTRADO";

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
        PantallaRapida pantalla = PantallaRapida.de(actor);
        String xml = pantalla.esperar(x -> primeroPresente(x) != null, timeoutSegundos * 1000L);

        if (xml == null) {
            throw new AssertionError("No apareció ninguno de los textos esperados " + String.join(" / ", textos)
                    + " en " + timeoutSegundos + " s. Textos visibles: "
                    + PantallaRapida.textosVisibles(pantalla.fuente()));
        }
        actor.remember(TEXTO_ENCONTRADO, primeroPresente(xml));
    }

    private String primeroPresente(String xml) {
        for (String texto : textos) {
            if (PantallaRapida.contieneTexto(xml, texto)) {
                return texto;
            }
        }
        return null;
    }
}