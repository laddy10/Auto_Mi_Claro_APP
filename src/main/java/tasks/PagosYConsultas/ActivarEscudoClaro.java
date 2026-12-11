package tasks.PagosYConsultas;

import interactions.Click.*;
import interactions.Scroll.ScrollHorizontal;
import interactions.TocarConoceMas;
import interactions.validations.ValidarTexto;
import interactions.wait.WaitFor;
import interactions.wait.WaitForResponse;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Click;
import utils.AndroidObject;
import utils.EvidenciaUtils;

import static net.serenitybdd.screenplay.Tasks.instrumented;
import static userinterfaces.EscudoClaroPage.*;
import static utils.Constants.*;

public class ActivarEscudoClaro implements Task {
        private static final String NUMERO_LINEA = "310 263 5941";
        private static final String paso1 = "Seleccionar línea para activar escudo claro " + NUMERO_LINEA;
        private static final String paso2 = "Omitir banner publicitario";
        private static final String paso3 = "Comprar escudo estandar ";


        @Override
        public <T extends Actor> void performAs(T actor) {
            EvidenciaUtils.registrarCaptura(paso1);

            // Seleccionar la línea específica del usuario
            AndroidObject.scrollCorto2(actor, LINEA_TEXTO + " " + NUMERO_LINEA + " " + VER_DETALLE);

            actor.attemptsTo(
                    ClickTextoQueContengaX.elTextoContiene(LINEA_TEXTO + " " + NUMERO_LINEA + " " + VER_DETALLE),
                    WaitFor.aTime(20000));


            EvidenciaUtils.registrarCaptura(paso2);

            actor.attemptsTo(
                    TocarConoceMas.boton(),
                    WaitForResponse.withAnyText("Navega con tranquilidad"),
                    WaitForResponse.withAnyText("ESCUDO ESTANDAR"),
                    ValidarTexto.validarTexto("Precio"),
                    ValidarTexto.validarTexto("servicio"),
                    ValidarTexto.validarTexto("No requiere instalacion de software")
            );

            /*EvidenciaUtils.registrarCaptura(paso3);

            actor.attemptsTo(
                    ClickTextoQueContengaX.elTextoContiene(COMPRAR),
                    TocarRadioIzquierdaDeTexto.de(TXT_ACEPTO_TERMINOS4),
                    Click.on(BTN_ACTIVAR_ESCUDO),
                    ClickTextoQueContengaX.elTextoContiene(ACEPTAR_2),
                    WaitForResponse.withAnyText("Identificación de Cliente")
            );*/
        }

        public static Performable activarEscudoClaro() {
            return instrumented(tasks.PagosYConsultas.ActivarEscudoClaro.class);
        }
}
