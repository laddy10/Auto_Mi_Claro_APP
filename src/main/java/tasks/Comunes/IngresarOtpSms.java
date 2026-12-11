package tasks.Comunes;

import hooks.ReportHooks;
import interactions.comunes.EscribirOtp;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Click;
import net.serenitybdd.screenplay.targets.Target;
import net.serenitybdd.screenplay.waits.WaitUntil;
import net.thucydides.core.annotations.Step;
import utils.CapturaDePantallaMovil;
import utils.LectorOtpSms;

import java.util.Optional;

import static net.serenitybdd.screenplay.Tasks.instrumented;
import static net.serenitybdd.screenplay.matchers.WebElementStateMatchers.isEnabled;

/**
 * Lee el OTP que llegó por SMS y lo escribe en el campo indicado. Sirve para cualquier
 * flujo: solo cambia el campo, el texto clave del SMS y (opcional) el botón de confirmar.
 *
 * Uso mínimo:
 *   IngresarOtpSms.enCampo(TXT_PIN_OTP)
 *
 * Uso completo:
 *   IngresarOtpSms.enCampo(TXT_PIN_OTP)
 *       .conTextoClave("Codigo OTP")
 *       .oPorCorreoCon("PIN de validación")
 *       .deRemitente("87472")
 *       .esperandoMaximo(90)
 *       .reenviandoCon(BTN_SOLICITAR_DE_NUEVO)
 *       .confirmandoCon(BTN_ENVIAR_PIN)
 *
 * El código queda en la memoria del actor: actor.recall(IngresarOtpSms.OTP_SMS).
 */
public class IngresarOtpSms implements Task {

    public static final String OTP_SMS = "OTP_SMS";

    private final Target campo;
    private final LectorOtpSms.Criterio criterio = new LectorOtpSms.Criterio();
    private Target botonConfirmar;
    private Target botonReenviar;

    public IngresarOtpSms(Target campo) {
        this.campo = campo;
    }

    public static IngresarOtpSms enCampo(Target campo) {
        return instrumented(IngresarOtpSms.class, campo);
    }

    public IngresarOtpSms conTextoClave(String textoClave) {
        criterio.textoClave(textoClave);
        return this;
    }

    /**
     * También busca el OTP en la notificación del correo (Gmail) que contenga este texto,
     * p. ej. "PIN de validación". Se puede llamar varias veces para varios textos.
     */
    public IngresarOtpSms oPorCorreoCon(String textoClaveCorreo) {
        criterio.textoClaveCorreo(textoClaveCorreo);
        return this;
    }

    /** Antigüedad máxima de la notificación a aceptar (por defecto 10 minutos). */
    public IngresarOtpSms conNotificacionesDeMaximo(int minutos) {
        criterio.minutosMaximosNotificacion(minutos);
        return this;
    }

    /** Regex propia; el grupo 1 debe capturar el código. */
    public IngresarOtpSms conPatron(String regexConGrupo1) {
        criterio.patron(regexConGrupo1);
        return this;
    }

    public IngresarOtpSms deRemitente(String remitente) {
        criterio.remitente(remitente);
        return this;
    }

    public IngresarOtpSms esperandoMaximo(int segundos) {
        criterio.timeoutSegundos(segundos);
        return this;
    }

    public IngresarOtpSms confirmandoCon(Target boton) {
        this.botonConfirmar = boton;
        return this;
    }

    public IngresarOtpSms reenviandoCon(Target boton) {
        this.botonReenviar = boton;
        return this;
    }

    @Override
    @Step("{0} valida el código OTP recibido por SMS")
    public <T extends Actor> void performAs(T actor) {
        registrarEvidencia("Pantalla solicitud de código OTP");

        Optional<String> otp = LectorOtpSms.leer(actor, criterio);

        if (!otp.isPresent() && botonReenviar != null) {
            System.out.println("[OTP] No llegó el SMS, se solicita de nuevo");
            actor.attemptsTo(Click.on(botonReenviar));
            otp = LectorOtpSms.leer(actor, criterio);
        }

        String codigo = otp.orElseThrow(() -> new IllegalStateException(
                "No se recibió un SMS con código OTP en " + criterio.getTimeoutSegundos()
                        + " s (ni por ADB ni en las notificaciones)."));

        System.out.println("[OTP] Código leído: " + LectorOtpSms.enmascarar(codigo));
        LectorOtpSms.registrarUsado(codigo);
        actor.remember(OTP_SMS, codigo);

        actor.attemptsTo(EscribirOtp.enCampo(codigo, campo));
        registrarEvidencia("Código OTP ingresado");

        if (botonConfirmar != null) {
            actor.attemptsTo(
                    WaitUntil.the(botonConfirmar, isEnabled()).forNoMoreThan(10).seconds(),
                    Click.on(botonConfirmar));
            registrarEvidencia("Código OTP enviado para validación");
        }
    }

    private void registrarEvidencia(String descripcion) {
        CapturaDePantallaMovil.tomarCapturaPantalla(descripcion);
        ReportHooks.registrarPaso(descripcion);
    }
}