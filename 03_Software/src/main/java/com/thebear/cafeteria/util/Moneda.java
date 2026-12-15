package com.thebear.cafeteria.util;

/**
 * Utilidades para importes en <b>centavos</b> (enteros), que evitan errores de redondeo de
 * {@code double} en cálculos de dinero.
 */
public final class Moneda {

    /** Constructor privado: solo métodos estáticos. */
    private Moneda() {
    }

    /**
     * Da formato de pesos mexicanos.
     *
     * @param centavos importe en centavos
     * @return por ejemplo "$68.00"
     */
    public static String formatear(long centavos) {
        String signo = centavos < 0 ? "-" : "";
        long absoluto = Math.abs(centavos);
        return signo + "$" + (absoluto / 100) + "." + String.format("%02d", absoluto % 100);
    }

    /**
     * Calcula un porcentaje de un importe, redondeando al centavo más cercano.
     *
     * @param centavos   importe base
     * @param porcentaje porcentaje entero, por ejemplo 10
     * @return el porcentaje en centavos
     */
    public static long porcentaje(long centavos, int porcentaje) {
        return Math.round(centavos * porcentaje / 100.0);
    }

    /**
     * IVA incluido en un precio final (tasa general de 16 %).
     *
     * @param totalConIva importe final en centavos
     * @return la parte del importe que corresponde al IVA
     */
    public static long ivaIncluido(long totalConIva) {
        return totalConIva - Math.round(totalConIva / 1.16);
    }
}
