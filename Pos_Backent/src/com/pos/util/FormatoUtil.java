package com.pos.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Utilidades de formato de números y monedas.
 */
public final class FormatoUtil {

    private static final DecimalFormat MONEDA;
    private static final DecimalFormat CANTIDAD;

    static {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(new Locale("es", "PE"));
        sym.setGroupingSeparator(',');
        sym.setDecimalSeparator('.');
        MONEDA = new DecimalFormat("#,##0.00", sym);
        CANTIDAD = new DecimalFormat("#,##0.###", sym);
    }

    private FormatoUtil() {
    }

    public static String moneda(BigDecimal valor) {
        if (valor == null) return "S/ 0.00";
        return "S/ " + MONEDA.format(valor.setScale(2, RoundingMode.HALF_UP));
    }

    public static String moneda(double valor) {
        return moneda(BigDecimal.valueOf(valor));
    }

    public static String cantidad(BigDecimal valor) {
        if (valor == null) return "0";
        return CANTIDAD.format(valor);
    }

    public static String cantidad(double valor) {
        return cantidad(BigDecimal.valueOf(valor));
    }
}