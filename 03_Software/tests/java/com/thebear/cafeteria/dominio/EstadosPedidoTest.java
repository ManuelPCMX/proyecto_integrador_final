package com.thebear.cafeteria.dominio;

import com.thebear.cafeteria.apoyo.Datos;
import com.thebear.cafeteria.dominio.pedidos.EstadoPedido;
import com.thebear.cafeteria.dominio.pedidos.Pedido;
import org.junit.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * RF-06 · Ciclo de vida del pedido. Son las pruebas de <b>regresión</b> de la refactorización al
 * patrón State: se escribieron antes del cambio y deben seguir pasando igual después.
 */
public class EstadosPedidoTest {

    /** Un minuto después del registro. */
    private static final Instant LUEGO = Datos.AHORA.plus(Duration.ofMinutes(1));

    /** Crea la prueba. */
    public EstadosPedidoTest() {
    }

    /** Recorrido completo: RECIBIDO → EN_PREPARACION → LISTO → ENTREGADO, con historial. */
    @Test
    public void recorridoCompleto() {
        Pedido p = Datos.pedidoLatte("P-0001");
        assertEquals(EstadoPedido.RECIBIDO, p.estado());
        p.avanzar(LUEGO);
        assertEquals(EstadoPedido.EN_PREPARACION, p.estado());
        p.avanzar(LUEGO);
        assertEquals(EstadoPedido.LISTO, p.estado());
        p.avanzar(LUEGO);
        assertEquals(EstadoPedido.ENTREGADO, p.estado());
        assertTrue(p.esFinal());
        assertEquals(4, p.historial().size());
    }

    /** No se avanza desde un estado final. */
    @Test
    public void noAvanzaDesdeEstadosFinales() {
        Pedido entregado = Datos.pedidoLatte("P-0001");
        entregado.avanzar(LUEGO);
        entregado.avanzar(LUEGO);
        entregado.avanzar(LUEGO);
        assertThrows(ReglaNegocioException.class, () -> entregado.avanzar(LUEGO));
        Pedido cancelado = Datos.pedidoLatte("P-0002");
        cancelado.cancelar(LUEGO);
        assertThrows(ReglaNegocioException.class, () -> cancelado.avanzar(LUEGO));
    }

    /** Se puede cancelar en RECIBIDO y en EN_PREPARACION. */
    @Test
    public void cancelaAntesDeEstarListo() {
        Pedido recibido = Datos.pedidoLatte("P-0001");
        assertTrue(recibido.puedeCancelarse());
        recibido.cancelar(LUEGO);
        assertEquals(EstadoPedido.CANCELADO, recibido.estado());
        Pedido enPreparacion = Datos.pedidoLatte("P-0002");
        enPreparacion.avanzar(LUEGO);
        enPreparacion.cancelar(LUEGO);
        assertEquals(EstadoPedido.CANCELADO, enPreparacion.estado());
        assertTrue(enPreparacion.esFinal());
    }

    /** No se cancela un pedido listo, entregado o ya cancelado. */
    @Test
    public void noCancelaDespuesDeListo() {
        Pedido listo = Datos.pedidoLatte("P-0001");
        listo.avanzar(LUEGO);
        listo.avanzar(LUEGO);
        assertFalse(listo.puedeCancelarse());
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class, () -> listo.cancelar(LUEGO));
        assertEquals("El pedido P-0001 ya está listo; no se puede cancelar", e.getMessage());
        listo.avanzar(LUEGO);
        assertThrows(ReglaNegocioException.class, () -> listo.cancelar(LUEGO));
        Pedido cancelado = Datos.pedidoLatte("P-0002");
        cancelado.cancelar(LUEGO);
        assertThrows(ReglaNegocioException.class, () -> cancelado.cancelar(LUEGO));
    }
}
