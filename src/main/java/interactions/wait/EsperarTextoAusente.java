package interactions.wait;

import net.serenitybdd.screenplay.Actor;
import utils.PantallaRapida;

/**
 * Comprueba que un texto deja de estar en pantalla (por ejemplo, que un popup se cerró).
 * No usa WaitUntil + isNotVisible: en Serenity 2.0.x lanza NullPointerException cuando
 * el elemento ya no existe, que es justo el caso esperado.
 * Compara igual que EsperarTextoEnPantalla (sin importar el tipo de espacio); si no, un
 * texto con U+00A0 parecería ausente aunque siguiera en pantalla.
 */
public final class EsperarTextoAusente {

    private EsperarTextoAusente() {
    }

    /** true si el texto desaparece antes del timeout; false si sigue visible. */
    public static boolean desaparecio(Actor actor, String texto, int timeoutSegundos) {
        return PantallaRapida.de(actor).esperar(
                xml -> !PantallaRapida.contieneTexto(xml, texto), timeoutSegundos * 1000L) != null;
    }
}