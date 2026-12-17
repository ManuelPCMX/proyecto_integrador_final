package com.thebear.cafeteria.aplicacion.dto;

import java.util.List;

/**
 * DTO del menú: productos y extras disponibles.
 *
 * @param productos productos
 * @param extras    extras para bebidas
 */
public record MenuDTO(List<ProductoDTO> productos, List<ExtraDTO> extras) {

    /**
     * Copia las listas.
     *
     * @param productos productos
     * @param extras    extras para bebidas
     */
    public MenuDTO {
        productos = List.copyOf(productos);
        extras = List.copyOf(extras);
    }
}
