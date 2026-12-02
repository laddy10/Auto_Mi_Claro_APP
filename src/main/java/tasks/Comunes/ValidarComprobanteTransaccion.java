package tasks.Comunes;

import hooks.ReportHooks;
import interactions.comunes.ScrollYClicPorTexto;
import interactions.wait.EsperarTextoEnPantalla;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.thucydides.core.annotations.Step;
import questions.DatoComprobante;
import utils.CapturaDePantallaMovil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static net.serenitybdd.screenplay.Tasks.instrumented;
import static userinterfaces.ComprobantePage.*;

/**
 * Valida el comprobante de una transacción exitosa y (por defecto) toca "Finalizar".
 *
 * Uso:
 *   ValidarComprobanteTransaccion.conTitulo("Tu servicio se activó con éxito")
 *       .conProducto("Escudo Estandar")
 *       .conPagoTotal("$ 4.000")
 *       .conMetodoPago("Cargo a la factura Claro")
 *
 * Los datos que no se indiquen solo se validan por formato (no vacío, $ y número,
 * UUID, fecha de hoy). Todas las diferencias se reportan juntas, no solo la primera.
 * El ID de la transacción queda en actor.recall(ValidarComprobanteTransaccion.ID_TRANSACCION).
 */
public class ValidarComprobanteTransaccion implements Task {

    public static final String ID_TRANSACCION = "ID_TRANSACCION";

    private static final String REGEX_VALOR = "\\$\\s?\\d{1,3}(\\.\\d{3})*(,\\d{1,2})?";
    private static final String REGEX_UUID =
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}";
    private static final String REGEX_FECHA = "\\d{2}/\\d{2}/\\d{4} a las \\d{1,2}:\\d{2}\\s?[ap]\\.\\s?m\\.";
    private static final DateTimeFormatter DD_MM_YYYY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String titulo;
    private String producto;
    private String pagoTotal;
    private String metodoPago;
    private int timeoutSegundos = 90;
    private boolean finalizar = true;

    public ValidarComprobanteTransaccion(String titulo) {
        this.titulo = titulo;
    }

    public static ValidarComprobanteTransaccion conTitulo(String titulo) {
        return instrumented(ValidarComprobanteTransaccion.class, titulo);
    }

    public ValidarComprobanteTransaccion conProducto(String producto) {
        this.producto = producto;
        return this;
    }

    public ValidarComprobanteTransaccion conPagoTotal(String pagoTotal) {
        this.pagoTotal = pagoTotal;
        return this;
    }

    public ValidarComprobanteTransaccion conMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
        return this;
    }

    public ValidarComprobanteTransaccion esperandoMaximo(int segundos) {
        this.timeoutSegundos = segundos;
        return this;
    }

    public ValidarComprobanteTransaccion sinFinalizar() {
        this.finalizar = false;
        return this;
    }

    @Override
    @Step("{0} valida el comprobante de la transacción")
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(EsperarTextoEnPantalla.alguno(timeoutSegundos, titulo));

        String prod = actor.asksFor(DatoComprobante.de(LBL_PRODUCTO));
        String valor = actor.asksFor(DatoComprobante.de(LBL_PAGO_TOTAL));
        String id = actor.asksFor(DatoComprobante.de(LBL_ID_TRANSACCION)).replaceAll("\\s", "");
        String fecha = actor.asksFor(DatoComprobante.de(LBL_FECHA_PAGO));
        String metodo = actor.asksFor(DatoComprobante.de(LBL_METODO_PAGO));

        List<String> errores = new ArrayList<>();
        validarTexto(LBL_PRODUCTO, producto, prod, errores);
        validarTexto(LBL_METODO_PAGO, metodoPago, metodo, errores);

        if (pagoTotal != null) {
            if (!sinEspacios(valor).equals(sinEspacios(pagoTotal))) {
                errores.add(LBL_PAGO_TOTAL + ": esperado '" + pagoTotal + "', obtenido '" + valor + "'");
            }
        } else if (!valor.matches(REGEX_VALOR)) {
            errores.add(LBL_PAGO_TOTAL + ": formato inválido '" + valor + "'");
        }

        if (!id.matches(REGEX_UUID)) {
            errores.add(LBL_ID_TRANSACCION + ": no es un ID válido '" + id + "'");
        }

        String hoy = LocalDate.now().format(DD_MM_YYYY);
        if (!fecha.matches(REGEX_FECHA)) {
            errores.add(LBL_FECHA_PAGO + ": formato inválido '" + fecha + "'");
        } else if (!fecha.startsWith(hoy)) {
            errores.add(LBL_FECHA_PAGO + ": se esperaba la fecha de hoy " + hoy + ", obtenido '" + fecha + "'");
        }

        actor.remember(ID_TRANSACCION, id);
        String resumen = String.format("Comprobante: %s | %s: %s | %s: %s | %s: %s | %s: %s | %s: %s",
                titulo, LBL_PRODUCTO, prod, LBL_PAGO_TOTAL, valor, LBL_ID_TRANSACCION, id,
                LBL_FECHA_PAGO, fecha, LBL_METODO_PAGO, metodo);
        System.out.println("[Comprobante] " + resumen);
        CapturaDePantallaMovil.tomarCapturaPantalla("Comprobante de transacción exitosa");
        ReportHooks.registrarPaso(resumen);

        if (!errores.isEmpty()) {
            throw new AssertionError("El comprobante tiene datos inesperados:\n- " + String.join("\n- ", errores));
        }

        if (finalizar) {
            actor.attemptsTo(ScrollYClicPorTexto.enTexto(TXT_FINALIZAR));
            CapturaDePantallaMovil.tomarCapturaPantalla("Transacción finalizada");
            ReportHooks.registrarPaso("Transacción finalizada");
        }
    }

    /** Con valor esperado: debe coincidir; sin valor esperado: solo no puede estar vacío. */
    private static void validarTexto(String etiqueta, String esperado, String obtenido, List<String> errores) {
        if (obtenido.isEmpty()) {
            errores.add(etiqueta + ": no aparece en el comprobante");
        } else if (esperado != null && !obtenido.equalsIgnoreCase(esperado.trim())) {
            errores.add(etiqueta + ": esperado '" + esperado + "', obtenido '" + obtenido + "'");
        }
    }

    private static String sinEspacios(String texto) {
        return texto == null ? "" : texto.replaceAll("\\s", "");
    }
}