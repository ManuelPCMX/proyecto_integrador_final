package com.thebear.cafeteria.dominio;

import com.thebear.cafeteria.dominio.bebidas.ArticuloBase;
import com.thebear.cafeteria.dominio.bebidas.ArticuloVendible;
import com.thebear.cafeteria.dominio.bebidas.ExtraDecorador;
import com.thebear.cafeteria.dominio.bebidas.TipoExtra;
import com.thebear.cafeteria.dominio.menu.Categoria;
import com.thebear.cafeteria.dominio.menu.Producto;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * RF-03 · Patrón Decorator: los extras se combinan y suman su precio.
 */
public class DecoradorExtrasTest {

    /** Latte de prueba ($68.00). */
    private static final Producto LATTE = new Producto("B-03", "Latte de la casa", Categoria.BEBIDA, 6_800, true);

    /** Crea la prueba. */
    public DecoradorExtrasTest() {
    }

    /** Sin extras, el artículo cuesta el precio base. */
    @Test
    public void sinExtras() {
        ArticuloVendible latte = new ArticuloBase(LATTE);
        assertEquals(6_800, latte.precioCentavos());
        assertEquals("Latte de la casa", latte.descripcion());
        assertEquals(List.of(), latte.extras());
    }

    /** Dos extras: $68 + $12 + $10 = $90, en el orden en que se agregaron. */
    @Test
    public void combinaExtras() {
        ArticuloVendible bebida = new ExtraDecorador(new ExtraDecorador(new ArticuloBase(LATTE), TipoExtra.SHOT_EXTRA),
                TipoExtra.LECHE_AVENA);
        assertEquals(9_000, bebida.precioCentavos());
        assertEquals("Latte de la casa + shot extra + leche de avena", bebida.descripcion());
        assertEquals(List.of("SHOT_EXTRA", "LECHE_AVENA"), bebida.extras());
    }

    /** El orden cambia la descripción pero no el precio. */
    @Test
    public void elOrdenNoCambiaElPrecio() {
        ArticuloVendible a = new ExtraDecorador(new ExtraDecorador(new ArticuloBase(LATTE), TipoExtra.CREMA_BATIDA),
                TipoExtra.JARABE_VAINILLA);
        ArticuloVendible b = new ExtraDecorador(new ExtraDecorador(new ArticuloBase(LATTE), TipoExtra.JARABE_VAINILLA),
                TipoExtra.CREMA_BATIDA);
        assertEquals(a.precioCentavos(), b.precioCentavos());
    }
}
