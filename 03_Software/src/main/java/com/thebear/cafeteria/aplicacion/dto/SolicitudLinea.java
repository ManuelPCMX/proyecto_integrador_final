package com.thebear.cafeteria.aplicacion.dto;

import java.util.List;

/**
 * Datos de entrada de una línea de pedido.
 *
 * @param productoId id del producto
 * @param cantidad   unidades
 * @param extras     códigos de extras
 */
public record SolicitudLinea(String productoId, int cantidad, List<String> extras) {

    /**
     * Copia la lista de extras ({@code null} se toma como vacía).
     *
     * @param productoId id del producto
     * @param cantidad   unidades
     * @param extras     códigos de extras
     */
    public SolicitudLinea {
        extras = extras == null ? List.of() : List.copyOf(extras);
    }
}
