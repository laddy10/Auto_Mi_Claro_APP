package questions;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;
import utils.PantallaRapida;

/**
 * Indica si la línea abierta tiene Escudo Claro activo: el detalle del servicio solo muestra el
 * enlace "Cancelar tu servicio" cuando está activo. Responde apenas aparece el enlace; si no
 * aparece, espera el tiempo indicado antes de responder false.
 */
public class EscudoClaroActivo implements Question<Boolean> {

    private static final String TXT_CANCELAR_TU_SERVICIO = "Cancelar tu servicio";

    private final int timeoutSegundos;

    public EscudoClaroActivo(int timeoutSegundos) {
        this.timeoutSegundos = timeoutSegundos;
    }

    public static EscudoClaroActivo esperandoMaximo(int segundos) {
        return new EscudoClaroActivo(segundos);
    }

    @Override
    public Boolean answeredBy(Actor actor) {
        return PantallaRapida.de(actor).esperar(
                xml -> PantallaRapida.contieneTexto(xml, TXT_CANCELAR_TU_SERVICIO),
                timeoutSegundos * 1000L) != null;
    }
}