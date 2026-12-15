package com.thebear.cafeteria.dominio;

import com.thebear.cafeteria.apoyo.Datos;
import com.thebear.cafeteria.dominio.pedidos.ConstructorPedido;
import com.thebear.cafeteria.dominio.pedidos.EstadoPedido;
import com.thebear.cafeteria.dominio.pedidos.Pedido;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

/**
 * RF-04/RF-05 · Patrón Builder: registro de pedidos con validaciones y descuento de lealtad.
 */
public class ConstructorPedidoTest {

    /** Crea la prueba. */
    public ConstructorPedidoTest() {
    }

    /**
     * Nuevo constructor de prueba.
     *
     * @return constructor del pedido P-0001
     */
    private static ConstructorPedido nuevo() {
        return new ConstructorPedido(Datos.menu(), "P-0001", Datos.AHORA);
    }

    /** Pedido de mostrador: 2 lattes con shot ($80 c/u) + 1 croissant ($45) = $205, sin descuento. */
    @Test
    public void calculaTotalesSinCliente() {
        Pedido p = nuevo().agregar("B-03", 2, List.of("SHOT_EXTRA")).agregar("A-01", 1, List.of()).paraLlevar(true)
                .construir();
        assertEquals(20_500, p.subtotalCentavos());
        assertEquals(0, p.descuentoCentavos());
        assertEquals(20_500, p.totalCentavos());
        assertEquals(EstadoPedido.RECIBIDO, p.estado());
        assertEquals("Mostrador", p.nombreCliente());
        assertNull(p.clienteId());
        assertEquals(2, p.lineas().size());
    }

    /** Cliente Oro (1240 puntos): 10 % de descuento sobre $205 = $20.50. */
    @Test
    public void aplicaDescuentoOro() {
        Pedido p = nuevo().paraCliente(Datos.cliente(1_240)).agregar("B-03", 2, List.of("SHOT_EXTRA"))
                .agregar("A-01", 1, List.of()).construir();
        assertEquals(10, p.descuentoPorcentaje());
        assertEquals(2_050, p.descuentoCentavos());
        assertEquals(18_450, p.totalCentavos());
        assertEquals("C-0001", p.clienteId());
    }

    /** Límites de cantidad: 1 y 10 son válidos; 0 y 11 no. */
    @Test
    public void validaLaCantidad() {
        nuevo().agregar("B-01", 1, List.of());
        nuevo().agregar("B-01", 10, List.of());
        assertThrows(DatosInvalidosException.class, () -> nuevo().agregar("B-01", 0, List.of()));
        assertThrows(DatosInvalidosException.class, () -> nuevo().agregar("B-01", 11, List.of()));
    }

    /** Productos inexistentes o no disponibles se rechazan. */
    @Test
    public void validaElProducto() {
        assertThrows(DatosInvalidosException.class, () -> nuevo().agregar("X-99", 1, List.of()));
        DatosInvalidosException e = assertThrows(DatosInvalidosException.class, () -> nuevo().agregar("B-08", 1, List.of()));
        assertEquals("Mocha no está disponible hoy", e.getMessage());
    }

    /** Extras: solo en bebidas, máximo 3, sin repetir y con código conocido. */
    @Test
    public void validaLosExtras() {
        assertThrows(DatosInvalidosException.class, () -> nuevo().agregar("A-01", 1, List.of("SHOT_EXTRA")));
        assertThrows(DatosInvalidosException.class, () -> nuevo().agregar("B-03", 1,
                List.of("SHOT_EXTRA", "LECHE_AVENA", "JARABE_VAINILLA", "CREMA_BATIDA")));
        assertThrows(DatosInvalidosException.class, () -> nuevo().agregar("B-03", 1, List.of("SHOT_EXTRA", "SHOT_EXTRA")));
        assertThrows(DatosInvalidosException.class, () -> nuevo().agregar("B-03", 1, List.of("CANELA")));
        assertEquals(3, nuevo().agregar("B-03", 1, List.of("SHOT_EXTRA", "LECHE_AVENA", "JARABE_VAINILLA"))
                .construir().lineas().get(0).extras().size());
    }

    /** Un pedido vacío o con más de 20 líneas se rechaza. */
    @Test
    public void validaLaCantidadDeLineas() {
        assertThrows(DatosInvalidosException.class, () -> nuevo().construir());
        ConstructorPedido grande = nuevo();
        for (int i = 0; i < ConstructorPedido.LINEAS_MAXIMAS + 1; i++) {
            grande.agregar("B-01", 1, List.of());
        }
        assertThrows(DatosInvalidosException.class, grande::construir);
    }
}
