package questions;

import net.serenitybdd.core.pages.WebElementFacade;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;
import utils.PantallaRapida;

import java.util.List;

import static userinterfaces.ComprobantePage.VALOR_DE_ETIQUETA;

/** Devuelve el valor de un campo del comprobante a partir de su etiqueta ("" si no está). */
public class DatoComprobante implements Question<String> {

    private final String etiqueta;

    public DatoComprobante(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public static DatoComprobante de(String etiqueta) {
        return new DatoComprobante(etiqueta);
    }

    @Override
    public String answeredBy(Actor actor) {
        List<WebElementFacade> valores = VALOR_DE_ETIQUETA.of(etiqueta).resolveAllFor(actor);
        if (valores.isEmpty()) {
            return "";
        }
        // La app separa algunos valores con U+00A0 ("$[U+00A0]4.000"): se devuelven con espacios normales
        return PantallaRapida.normalizar(valores.get(0).getText());
    }

    @Override
    public String toString() {
        return "el dato '" + etiqueta + "' del comprobante";
    }
}