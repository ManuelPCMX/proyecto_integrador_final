package com.thebear.cafeteria.dominio.pedidos;

/**
 * Estados de un pedido.
 */
public enum EstadoPedido {

    /** Registrado en caja. */
    RECIBIDO,

    /** La barra o la cocina lo están preparando. */
    EN_PREPARACION,

    /** Listo para entregar. */
    LISTO,

    /** Entregado al cliente (final). */
    ENTREGADO,

    /** Cancelado (final). */
    CANCELADO
}
