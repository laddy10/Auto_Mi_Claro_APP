package utils;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import net.serenitybdd.screenplay.Actor;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lee un código OTP que llegó por SMS o por correo (notificación de Gmail).
 *
 * Estrategias:
 *   1. ADB (solo SMS): consulta content://sms/inbox con "mobile: shell". Requiere Appium con
 *      --relaxed-security. Se usa solo cuando NO se configuró búsqueda por correo.
 *   2. Notificaciones (SMS y correo): abre el panel y sondea hasta encontrar una notificación
 *      reciente con alguno de los textos clave. Si está colapsada (por ejemplo, agrupada en
 *      Gmail), la expande. Extrae el código, marca esa notificación como leída y cierra el panel.
 *
 * El código se extrae con una expresión regular, no juntando todos los dígitos del mensaje.
 */
public final class LectorOtpSms {

    /** Captura 4-8 dígitos poco después de "código"/"codigo" (sirve para SMS y correo). */
    public static final String PATRON_POR_DEFECTO = "(?i)c[oó]digo[^0-9]{0,40}(\\d{4,8})";

    private static final long IMPLICIT_WAIT_SERENITY_MS = 10_000;
    private static final long INTERVALO_SONDEO_MS = 2_000;
    private static final int TIMEOUT_RESPALDO_NOTIFICACIONES_SEG = 20;
    private static final int MAX_EXPANSIONES = 6;

    private static final String FILA = "com.android.systemui:id/expandableNotificationRow";
    private static final By PANEL_NOTIFICACIONES =
            By.id("com.android.systemui:id/notification_stack_scroller");
    private static final Pattern FILA_SMS =
            Pattern.compile("Row: \\d+ address=(.*?), body=(.*?), date=(\\d+)", Pattern.DOTALL);
    private static final Pattern HACE_MINUTOS = Pattern.compile("(\\d+)\\s*min");

    /** Evita reutilizar un OTP viejo que siga en la bandeja o en las notificaciones. */
    private static volatile String ultimoOtpUsado = "";

    private LectorOtpSms() {
    }

    // ------------------------------------------------------------------ criterio

    public static class Criterio {
        private String textoClave = "digo";                  // SMS: coincide con "Codigo"/"código"
        private final List<String> textosClaveCorreo = new ArrayList<>();
        private final List<String> appsCorreo = new ArrayList<>(Arrays.asList("Gmail"));
        private Pattern patron = Pattern.compile(PATRON_POR_DEFECTO);
        private String remitente;                            // solo aplica en ADB
        private int timeoutSegundos = 60;
        private int ventanaSegundos = 180;                   // antigüedad máxima del SMS en ADB
        private int minutosMaximosNotificacion = 10;         // antigüedad máxima de la notificación

        public Criterio textoClave(String textoClave) {
            this.textoClave = textoClave;
            return this;
        }

        /** Texto que identifica el correo con el OTP, p. ej. "PIN de validación". */
        public Criterio textoClaveCorreo(String textoClave) {
            this.textosClaveCorreo.add(textoClave);
            return this;
        }

        /** Nombre de la app de correo tal como sale en la notificación (por defecto "Gmail"). */
        public Criterio appCorreo(String nombreApp) {
            this.appsCorreo.add(nombreApp);
            return this;
        }

        public Criterio patron(String regexConGrupo1) {
            this.patron = Pattern.compile(regexConGrupo1);
            return this;
        }

        public Criterio remitente(String remitente) {
            this.remitente = remitente;
            return this;
        }

        public Criterio timeoutSegundos(int segundos) {
            this.timeoutSegundos = segundos;
            return this;
        }

        public Criterio ventanaSegundos(int segundos) {
            this.ventanaSegundos = segundos;
            return this;
        }

        public Criterio minutosMaximosNotificacion(int minutos) {
            this.minutosMaximosNotificacion = minutos;
            return this;
        }

        public int getTimeoutSegundos() {
            return timeoutSegundos;
        }

        private boolean incluyeCorreo() {
            return !textosClaveCorreo.isEmpty();
        }

        private List<String> todasLasClaves() {
            List<String> claves = new ArrayList<>();
            claves.add(textoClave);
            claves.addAll(textosClaveCorreo);
            return claves;
        }
    }

    // ------------------------------------------------------------------ API pública

    public static Optional<String> leer(Actor actor, Criterio criterio) {
        AndroidDriver<?> driver = AndroidObject.androidDriver(actor);
        driver.manage().timeouts().implicitlyWait(0, TimeUnit.MILLISECONDS);
        try {
            // Con correo habilitado se va directo a notificaciones: ahí llegan SMS y correo.
            if (!criterio.incluyeCorreo() && lecturaAdbDisponible(driver)) {
                System.out.println("[OTP] Leyendo SMS por ADB (content://sms/inbox)");
                Optional<String> otp = sondearAdb(driver, criterio);
                if (otp.isPresent()) {
                    return otp;
                }
                System.out.println("[OTP] ADB no encontró el SMS, intentando por notificaciones");
                return sondearNotificaciones(driver, criterio, TIMEOUT_RESPALDO_NOTIFICACIONES_SEG);
            }
            System.out.println(criterio.incluyeCorreo()
                    ? "[OTP] Buscando el código en notificaciones de SMS y correo"
                    : "[OTP] ADB no disponible, leyendo desde notificaciones");
            return sondearNotificaciones(driver, criterio, criterio.timeoutSegundos);
        } finally {
            driver.manage().timeouts().implicitlyWait(IMPLICIT_WAIT_SERENITY_MS, TimeUnit.MILLISECONDS);
        }
    }

    public static void registrarUsado(String otp) {
        ultimoOtpUsado = otp == null ? "" : otp;
    }

    public static String enmascarar(String otp) {
        if (otp == null || otp.length() <= 2) {
            return "****";
        }
        return "****" + otp.substring(otp.length() - 2);
    }

    // ------------------------------------------------------------------ estrategia ADB (solo SMS)

    private static boolean lecturaAdbDisponible(AndroidDriver<?> driver) {
        try {
            String salida = shell(driver, "content", "query", "--uri", "content://sms/inbox",
                    "--projection", "_id", "--where", "'_id<0'");
            return !salida.contains("Exception")
                    && !salida.contains("Permission Denial")
                    && !salida.contains("Error");
        } catch (Exception e) {
            return false;
        }
    }

    private static Optional<String> sondearAdb(AndroidDriver<?> driver, Criterio c) {
        long desde = ahoraDispositivoMs(driver) - c.ventanaSegundos * 1000L;
        long limite = System.currentTimeMillis() + c.timeoutSegundos * 1000L;
        do {
            try {
                String salida = shell(driver, "content", "query", "--uri", "content://sms/inbox",
                        "--projection", "address:body:date", "--where", "'date>" + desde + "'");
                Optional<String> otp = extraerDeFilasSms(salida, c);
                if (otp.isPresent()) {
                    return otp;
                }
            } catch (Exception e) {
                System.out.println("[OTP] Error consultando SMS por ADB: " + e.getMessage());
                return Optional.empty();
            }
            dormir(INTERVALO_SONDEO_MS);
        } while (System.currentTimeMillis() < limite);
        return Optional.empty();
    }

    private static Optional<String> extraerDeFilasSms(String salida, Criterio c) {
        List<Object[]> filas = new ArrayList<>(); // {fecha, cuerpo}
        Matcher m = FILA_SMS.matcher(salida);
        while (m.find()) {
            String remitente = m.group(1).trim();
            String cuerpo = m.group(2);
            if (c.remitente != null && !remitente.contains(c.remitente)) {
                continue;
            }
            if (!cuerpo.toLowerCase().contains(c.textoClave.toLowerCase())) {
                continue;
            }
            filas.add(new Object[]{Long.parseLong(m.group(3)), cuerpo});
        }
        filas.sort(Comparator.comparingLong((Object[] f) -> (Long) f[0]).reversed());
        for (Object[] fila : filas) {
            Optional<String> otp = extraerCodigo((String) fila[1], c);
            if (otp.isPresent()) {
                return otp;
            }
        }
        return Optional.empty();
    }

    private static long ahoraDispositivoMs(AndroidDriver<?> driver) {
        try {
            return Long.parseLong(shell(driver, "date", "+%s").trim()) * 1000L;
        } catch (Exception e) {
            return System.currentTimeMillis();
        }
    }

    private static String shell(AndroidDriver<?> driver, String comando, String... args) {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("command", comando);
        parametros.put("args", Arrays.asList(args));
        Object resultado = driver.executeScript("mobile: shell", parametros);
        return resultado == null ? "" : resultado.toString();
    }

    // ------------------------------------------------------------------ estrategia notificaciones

    private static Optional<String> sondearNotificaciones(AndroidDriver<?> driver, Criterio c, int timeoutSeg) {
        driver.openNotifications();
        dormir(1_500);
        long limite = System.currentTimeMillis() + timeoutSeg * 1000L;
        int expansiones = 0;
        try {
            sondeo:
            do {
                boolean hayCandidatas = false;
                for (String clave : c.todasLasClaves()) {
                    for (WebElement fila : driver.findElements(By.xpath(xpathFilasCon(clave)))) {
                        try {
                            if (!esReciente(fila, c.minutosMaximosNotificacion)) {
                                continue; // una vieja no cuenta: igual hay que desplegar Gmail
                            }
                            hayCandidatas = true;
                            Optional<String> otp = extraerCodigo(textoDeFila(fila), c);
                            if (otp.isPresent()) {
                                System.out.println("[OTP] Código encontrado en la notificación con '" + clave + "'");
                                marcarComoLeido(fila);
                                return otp;
                            }
                            // Está la notificación pero colapsada (sin el código visible): se expande
                            if (expansiones < MAX_EXPANSIONES && expandir(fila)) {
                                expansiones++;
                                dormir(800);
                                continue sondeo;
                            }
                        } catch (Exception ignorada) {
                            // el panel se refrescó, se reintenta en la siguiente vuelta
                        }
                    }
                }
                // Nada visible con las claves: puede que el correo esté dentro de un grupo de Gmail cerrado
                if (!hayCandidatas && c.incluyeCorreo() && expansiones < MAX_EXPANSIONES
                        && expandirGruposDeCorreo(driver, c)) {
                    expansiones++;
                    dormir(800);
                    continue;
                }
                dormir(INTERVALO_SONDEO_MS);
            } while (System.currentTimeMillis() < limite);
            return Optional.empty();
        } finally {
            cerrarPanelSiEstaAbierto(driver);
        }
    }

    /** Notificación más interna que contiene la clave (en Gmail las notificaciones van anidadas en grupos). */
    private static String xpathFilasCon(String clave) {
        String contiene = "[.//*[contains(@text,'" + clave + "')]]";
        return "//*[@resource-id='" + FILA + "']" + contiene
                + "[not(.//*[@resource-id='" + FILA + "']" + contiene + ")]";
    }

    private static String textoDeFila(WebElement fila) {
        StringBuilder texto = new StringBuilder();
        for (WebElement e : fila.findElements(By.xpath(".//*[string-length(@text) > 0]"))) {
            texto.append(e.getText()).append('\n');
        }
        return texto.toString();
    }

    /** Descarta notificaciones viejas ("Hace 2 horas", "Ayer"...) que sigan sin leer. */
    private static boolean esReciente(WebElement fila, int minutosMaximos) {
        List<WebElement> hora = fila.findElements(By.xpath(".//*[@resource-id='android:id/time']"));
        if (hora.isEmpty()) {
            return true;
        }
        String texto = hora.get(0).getText().toLowerCase();
        if (texto.contains("ahora")) {
            return true;
        }
        Matcher m = HACE_MINUTOS.matcher(texto);
        if (m.find()) {
            return Integer.parseInt(m.group(1)) <= minutosMaximos;
        }
        return !(texto.contains("hora") || texto.contains("día") || texto.contains("dia")
                || texto.contains("ayer") || texto.contains("sem"));
    }

    /** Expande la notificación del mensaje (p. ej. "validaciones" dentro del grupo de Gmail). */
    private static boolean expandir(WebElement fila) {
        return tocarExpandir(fila);
    }

    /**
     * Paso 1 en Gmail: el grupo llega colapsado ("Marcado como leído / tiendavirtualco2...")
     * y el correo del PIN no aparece en el árbol hasta que se despliega el grupo.
     */
    private static boolean expandirGruposDeCorreo(AndroidDriver<?> driver, Criterio c) {
        for (String app : c.appsCorreo) {
            List<? extends WebElement> grupos = driver.findElements(By.xpath(
                    "//*[@resource-id='" + FILA + "'][.//*[contains(@text,'" + app + "')]]"));
            for (WebElement grupo : grupos) {
                if (tocarExpandir(grupo)) {
                    System.out.println("[OTP] Desplegando notificaciones de " + app);
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Toca el ícono android:id/expand_button_icon (en el Vivo, tocar el botón contenedor no
     * siempre despliega). Solo lo toca si el botón está en estado "Expandir": si dice
     * "Contraer" ya está desplegado y tocarlo lo cerraría.
     */
    private static boolean tocarExpandir(WebElement contenedor) {
        String botonExpandir = ".//*[contains(@content-desc,'Expandir')]";
        List<WebElement> icono = contenedor.findElements(By.xpath(
                botonExpandir + "//*[@resource-id='android:id/expand_button_icon']"));
        if (!icono.isEmpty()) {
            icono.get(0).click();
            return true;
        }
        List<WebElement> boton = contenedor.findElements(By.xpath(botonExpandir));
        if (!boton.isEmpty()) {
            boton.get(0).click();
            return true;
        }
        return false;
    }

    /** Marca como leída solo la notificación del OTP (en Gmail también marca el correo como leído). */
    private static void marcarComoLeido(WebElement fila) {
        List<WebElement> boton = fila.findElements(By.xpath(
                ".//android.widget.Button[@text='Marcar como leído' or @content-desc='Marcar como leído']"));
        if (!boton.isEmpty()) {
            boton.get(0).click();
            dormir(1_000);
        }
    }

    /** BACK solo si el panel sigue visible: con el panel cerrado, BACK puede cerrar la app. */
    private static void cerrarPanelSiEstaAbierto(AndroidDriver<?> driver) {
        if (!driver.findElements(PANEL_NOTIFICACIONES).isEmpty()) {
            driver.pressKey(new KeyEvent(AndroidKey.BACK));
            dormir(800);
        }
    }

    // ------------------------------------------------------------------ utilidades

    private static Optional<String> extraerCodigo(String texto, Criterio c) {
        if (texto == null) {
            return Optional.empty();
        }
        Matcher m = c.patron.matcher(texto);
        while (m.find()) {
            String codigo = m.group(1);
            if (!codigo.equals(ultimoOtpUsado)) {
                return Optional.of(codigo);
            }
        }
        return Optional.empty();
    }

    private static void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}