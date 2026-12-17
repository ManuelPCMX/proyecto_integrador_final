package com.thebear.cafeteria.dominio.pedidos;

import java.util.List;

/**
 * Línea de un pedido: un artículo (con sus extras) y su cantidad.
 *
 * @param productoId           id del producto del menú
 * @param descripcion          descripción con extras, por ejemplo "Latte + shot extra"
 * @param extras               códigos de los extras
 * @param cantidad             unidades (1 a {@value ConstructorPedido#CANTIDAD_MAXIMA})
 * @param precioUnitarioCentavos precio por unidad, incluidos los extras
 */
public record LineaPedido(String productoId, String descripcion, List<String> extras, int cantidad,
                          long precioUnitarioCentavos) {

    /**
     * Copia la lista de extras para que la línea sea inmutable.
     *
     * @param productoId           id del producto del menú
     * @param descripcion          descripción con extras, por ejemplo "Latte + shot extra"
     * @param extras               códigos de los extras
     * @param cantidad             unidades (1 a {@value ConstructorPedido#CANTIDAD_MAXIMA})
     * @param precioUnitarioCentavos precio por unidad, incluidos los extras
     */
    public LineaPedido {
        extras = List.copyOf(extras);
    }

    /**
     * Importe de la línea.
     *
     * @return precio unitario × cantidad, en centavos
     */
    public long importeCentavos() {
        return precioUnitarioCentavos * cantidad;
    }
}
