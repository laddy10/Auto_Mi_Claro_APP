package userinterfaces;

import net.serenitybdd.screenplay.targets.Target;

/**
 * Comprobante de transacción exitosa (WebView React del contenedor H5).
 * Todos los datos son TextView hermanos: la etiqueta ("Producto") y luego su valor.
 */
public class ComprobantePage {

    public static final String LBL_PRODUCTO = "Producto";
    public static final String LBL_PAGO_TOTAL = "Pago total";
    public static final String LBL_ID_TRANSACCION = "ID de la transacción";
    public static final String LBL_FECHA_PAGO = "Fecha de pago";
    public static final String LBL_METODO_PAGO = "Método de pago";

    public static final String TXT_FINALIZAR = "Finalizar";

    /** Valor que aparece justo después de la etiqueta {0}. */
    public static final Target VALOR_DE_ETIQUETA = Target.the("valor de {0} en el comprobante")
            .locatedBy("//android.widget.TextView[@text='{0}']/following-sibling::android.widget.TextView[1]");

    private ComprobantePage() {
    }
}