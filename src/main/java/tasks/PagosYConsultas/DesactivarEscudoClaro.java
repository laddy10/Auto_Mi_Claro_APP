package tasks.PagosYConsultas;

import interactions.Click.ClickTextoQueContengaX;
import interactions.validations.ValidarTexto;
import interactions.wait.EsperarTextoEnPantalla;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Click;
import net.thucydides.core.steps.StepEventBus;
import questions.EscudoClaroActivo;
import utils.AndroidObject;
import utils.EstadoPrueba;
import utils.EvidenciaUtils;
import utils.PantallaRapida;

import static net.serenitybdd.screenplay.Tasks.instrumented;
import static userinterfaces.EscudoClaroPage.*;
import static utils.Constants.*;

public class DesactivarEscudoClaro implements Task {

    private static final String NUMERO_LINEA = "310 262 8443";
    private static final String paso1 = "Seleccionar línea para desactivar escudo claro " + NUMERO_LINEA;
    private static final String paso2 = "Omitir banner publicitario";
    private static final String paso3 = "Cancelar escudo estandar";
    private static final String paso4 = "Confirmar cancelación del servicio";

    /*
     * En la app el texto del diálogo es "¿Seguro quieres cancelar tu\nservicio?":
     * entre "tu" y "servicio" hay un salto de línea, no un espacio. Por eso se espera
     * solo una parte del texto que no cruza el salto.
     */
    private static final String TXT_DIALOGO_CANCELAR = "Seguro quieres cancelar";

    @Override
    public <T extends Actor> void performAs(T actor) {
        EvidenciaUtils.registrarCaptura(paso1);

        // Seleccionar la línea específica del usuario
        AndroidObject.scrollCorto2(actor, LINEA_TEXTO + " " + NUMERO_LINEA + " " + VER_DETALLE);

        actor.attemptsTo(
                ClickTextoQueContengaX.elTextoContiene(LINEA_TEXTO + " " + NUMERO_LINEA + " " + VER_DETALLE));

        // Reemplaza la espera fija de 20 s: sin el enlace no hay nada que cancelar ni OTP que pedir.
        // Si el clic en la línea falló, Serenity sigue hasta aquí: ese error no se marca como omitido.
        if (!StepEventBus.getEventBus().aStepInTheCurrentTestHasFailed()
                && !actor.asksFor(EscudoClaroActivo.esperandoMaximo(40))) {
            EvidenciaUtils.registrarCaptura("Escudo Claro no estaba activo");
            EstadoPrueba.motivoOmision = "En la línea " + NUMERO_LINEA
                    + " no apareció \"Cancelar tu servicio\" en 40 s. Textos visibles: "
                    + PantallaRapida.textosVisibles(PantallaRapida.de(actor).fuente());
            return;
        }

        EvidenciaUtils.registrarCaptura(paso2);

        actor.attemptsTo(
                ValidarTexto.validarTexto("Servicio"),
                ValidarTexto.validarTexto("No requiere instalacion de software"),
                Click.on(LNK_CANCELAR_SERVICIO));

        EvidenciaUtils.registrarCaptura(paso3);

        actor.attemptsTo(
                ClickTextoQueContengaX.elTextoContiene(CANCELAR_SERVICIO),
                EsperarTextoEnPantalla.alguno(30, TXT_DIALOGO_CANCELAR));

        EvidenciaUtils.registrarCaptura(paso4);

        actor.attemptsTo(
                Click.on(BTN_SI_CANCELAR),
                ClickTextoQueContengaX.elTextoContiene(ACEPTAR_2),
                EsperarTextoEnPantalla.alguno(60, "Identificación de Cliente"));
    }

    public static Performable desactivarEscudoClaro() {
        return instrumented(DesactivarEscudoClaro.class);
    }
}