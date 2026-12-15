package com.thebear.cafeteria.dominio;

import com.thebear.cafeteria.apoyo.Datos;
import com.thebear.cafeteria.dominio.pedidos.EstadoPedido;
import com.thebear.cafeteria.dominio.pedidos.FaseDelPedido;
import com.thebear.cafeteria.dominio.pedidos.Pedido;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

/**
 * Pruebas del patrón <b>State</b> introducido en la refactorización: cada fase concentra sus reglas.
 */
public class FasesDelPedidoTest {

    /** Crea la prueba. */
    public FasesDelPedidoTest() {
    }

    /** Cada código de estado tiene su fase, y la fase devuelve el mismo código. */
    @Test
    public void cadaEstadoTieneSuFase() {
        for (EstadoPedido estado : EstadoPedido.values()) {
            assertEquals(estado, FaseDelPedido.de(estado).codigo());
            assertSame("Las fases no tienen datos: una instancia por fase", FaseDelPedido.de(estado), FaseDelPedido.de(estado));
        }
    }

    /** El texto del botón lo decide la fase (antes estaba en un switch del mapeador). */
    @Test
    public void accionSiguientePorFase() {
        assertEquals("Iniciar preparación", FaseDelPedido.de(EstadoPedido.RECIBIDO).accionSiguiente());
        assertEquals("Marcar como listo", FaseDelPedido.de(EstadoPedido.EN_PREPARACION).accionSiguiente());
        assertEquals("Entregar", FaseDelPedido.de(EstadoPedido.LISTO).accionSiguiente());
        assertNull(FaseDelPedido.de(EstadoPedido.ENTREGADO).accionSiguiente());
        assertNull(FaseDelPedido.de(EstadoPedido.CANCELADO).accionSiguiente());
    }

    /** Las fases finales rechazan avanzar y cancelar con el mensaje del negocio. */
    @Test
    public void fasesFinales() {
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> FaseDelPedido.de(EstadoPedido.ENTREGADO).siguiente("P-0001"));
        assertEquals("El pedido P-0001 ya fue entregado", e.getMessage());
        assertThrows(ReglaNegocioException.class, () -> FaseDelPedido.de(EstadoPedido.CANCELADO).cancelar("P-0001"));
    }

    /** El pedido delega en su fase: la acción cambia al avanzar. */
    @Test
    public void elPedidoDelegaEnSuFase() {
        Pedido p = Datos.pedidoLatte("P-0001");
        assertEquals("Iniciar preparación", p.accionSiguiente());
        p.avanzar(Datos.AHORA);
        assertEquals("Marcar como listo", p.accionSiguiente());
    }
}
