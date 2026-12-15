package com.thebear.cafeteria.dominio.pedidos;

/**
 * Patrón <b>Observer</b>: algo que quiere enterarse cuando un pedido cambia de estado (la
 * pantalla de la barra, el aviso por correo, el programa de lealtad).
 */
public interface OyentePedido {

    /**
     * Se llama después de que el pedido cambió de estado.
     *
     * @param pedido   el pedido, ya con su estado nuevo
     * @param anterior estado anterior
     */
    void alCambiarEstado(Pedido pedido, EstadoPedido anterior);
}
