package com.thebear.cafeteria.dominio;

import com.thebear.cafeteria.apoyo.Datos;
import com.thebear.cafeteria.dominio.clientes.ClienteLealtad;
import com.thebear.cafeteria.dominio.clientes.NivelLealtad;
import com.thebear.cafeteria.dominio.clientes.ServicioContrasenas;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * RF-05/RF-10 y RNF-02: niveles, puntos y hash de contraseñas.
 */
public class LealtadTest {

    /** Crea la prueba. */
    public LealtadTest() {
    }

    /** Valores límite de los niveles: 299/300 y 999/1000. */
    @Test
    public void nivelesEnSusLimites() {
        assertEquals(NivelLealtad.BRONCE, NivelLealtad.paraPuntos(0));
        assertEquals(NivelLealtad.BRONCE, NivelLealtad.paraPuntos(299));
        assertEquals(NivelLealtad.PLATA, NivelLealtad.paraPuntos(300));
        assertEquals(NivelLealtad.PLATA, NivelLealtad.paraPuntos(999));
        assertEquals(NivelLealtad.ORO, NivelLealtad.paraPuntos(1_000));
    }

    /** 1 punto por cada $10 completos; los centavos sobrantes no suman. */
    @Test
    public void acumulaPuntos() {
        ClienteLealtad c = Datos.cliente(295);
        assertEquals(18, c.acumularPorPago(18_450));
        assertEquals(313, c.puntos());
        assertEquals(NivelLealtad.PLATA, c.nivel());
        assertEquals(0, c.acumularPorPago(999));
        assertThrows(IllegalArgumentException.class, () -> c.acumularPorPago(-1));
    }

    /** PBKDF2: verifica la contraseña correcta, rechaza otras y usa sal distinta cada vez. */
    @Test
    public void hashDeContrasenas() {
        ServicioContrasenas s = new ServicioContrasenas(1_000);
        String h1 = s.calcularHash("Secreto2026");
        String h2 = s.calcularHash("Secreto2026");
        assertTrue(h1.startsWith("pbkdf2$1000$"));
        assertNotEquals("Misma contraseña, distinta sal", h1, h2);
        assertTrue(s.verificar("Secreto2026", h1));
        assertFalse(s.verificar("secreto2026", h1));
        assertFalse(s.verificar("Secreto2026", "texto-que-no-es-hash"));
        assertFalse(h1.contains("Secreto2026"));
    }

    /** Política de contraseñas: 8 a 64 caracteres, letras y números. */
    @Test
    public void politicaDeContrasenas() {
        ServicioContrasenas.validarPolitica("Cafe2026");
        for (String mala : new String[] {"corta1", "sinnumeros", "12345678", "", "a1".repeat(33)}) {
            assertThrows(mala, IllegalArgumentException.class, () -> ServicioContrasenas.validarPolitica(mala));
        }
    }

    /** El texto del cliente nunca muestra datos sensibles. */
    @Test
    public void toStringSeguro() {
        assertEquals("ClienteLealtad[C-0001]", Datos.cliente(0).toString());
    }
}
