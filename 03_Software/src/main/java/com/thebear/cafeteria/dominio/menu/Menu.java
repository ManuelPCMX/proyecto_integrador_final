package com.thebear.cafeteria.dominio.menu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Menú de la cafetería: el catálogo de productos.
 */
public final class Menu {

    /** Productos por id, en el orden del menú. */
    private final Map<String, Producto> productos = new LinkedHashMap<>();

    /**
     * Crea el menú.
     *
     * @param lista productos del menú
     * @throws IllegalArgumentException si hay ids repetidos
     */
    public Menu(List<Producto> lista) {
        for (Producto producto : lista) {
            if (productos.putIfAbsent(producto.id(), producto) != null) {
                throw new IllegalArgumentException("Producto repetido en el menú: " + producto.id());
            }
        }
    }

    /**
     * Busca un producto.
     *
     * @param id identificador
     * @return el producto, o vacío
     */
    public Optional<Producto> buscar(String id) {
        return Optional.ofNullable(productos.get(id));
    }

    /**
     * Todos los productos.
     *
     * @return lista inmodificable
     */
    public List<Producto> productos() {
        return Collections.unmodifiableList(new ArrayList<>(productos.values()));
    }
}
