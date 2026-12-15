package com.thebear.cafeteria.dominio.bebidas;

import com.thebear.cafeteria.dominio.menu.Producto;

import java.util.List;
import java.util.Objects;

/**
 * <b>Componente concreto</b> del Decorator: el producto del menú sin extras.
 */
public final class ArticuloBase implements ArticuloVendible {

    /** Producto del menú. */
    private final Producto producto;

    /**
     * Crea el artículo.
     *
     * @param producto producto del menú
     */
    public ArticuloBase(Producto producto) {
        this.producto = Objects.requireNonNull(producto, "Falta el producto");
    }

    /** {@inheritDoc} */
    @Override
    public String descripcion() {
        return producto.nombre();
    }

    /** {@inheritDoc} */
    @Override
    public long precioCentavos() {
        return producto.precioCentavos();
    }

    /** {@inheritDoc} */
    @Override
    public List<String> extras() {
        return List.of();
    }
}
