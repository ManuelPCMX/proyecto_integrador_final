package com.thebear.cafeteria.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Pruebas unitarias de importes en centavos.
 */
public class MonedaTest {

    /** Crea la prueba. */
    public MonedaTest() {
    }

    /** Formato de pesos, incluidos ceros y negativos. */
    @Test
    public void formatea() {
        assertEquals("$68.00", Moneda.formatear(6_800));
        assertEquals("$0.05", Moneda.formatear(5));
        assertEquals("-$13.60", Moneda.formatear(-1_360));
    }

    /** Porcentaje redondeado al centavo. */
    @Test
    public void calculaPorcentajes() {
        assertEquals(1_360, Moneda.porcentaje(13_600, 10));
        assertEquals(68, Moneda.porcentaje(1_355, 5));
        assertEquals(0, Moneda.porcentaje(13_600, 0));
    }

    /** IVA incluido del 16 %: de $116.00, $16.00 son IVA. */
    @Test
    public void calculaIvaIncluido() {
        assertEquals(1_600, Moneda.ivaIncluido(11_600));
        assertEquals(0, Moneda.ivaIncluido(0));
    }
}
