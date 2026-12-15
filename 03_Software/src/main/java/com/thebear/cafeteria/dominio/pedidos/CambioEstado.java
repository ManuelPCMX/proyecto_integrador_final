package com.thebear.cafeteria.dominio.pedidos;

import java.time.Instant;

/**
 * Registro de un cambio de estado de un pedido.
 *
 * @param estado  estado al que pasó
 * @param momento cuándo
 */
public record CambioEstado(EstadoPedido estado, Instant momento) {
}
