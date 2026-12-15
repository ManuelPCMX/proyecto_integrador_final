package com.thebear.cafeteria.dominio.bebidas;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <b>Decorador</b>: un extra que envuelve a otro artículo, agrega su texto a la descripción y
 * suma su precio. Los extras se pueden combinar en cualquier orden.
 */
public final class ExtraDecorador implements ArticuloVendible {

    /** Artículo envuelto. */
    private final ArticuloVendible envuelto;

    /** Tipo de extra. */
    private final TipoExtra extra;

    /**
     * Envuelve un artículo con un extra.
     *
     * @param envuelto artículo a decorar
     * @param extra    extra que se agrega
     */
    public ExtraDecorador(ArticuloVendible envuelto, TipoExtra extra) {
        this.envuelto = Objects.requireNonNull(envuelto, "Falta el artículo");
        this.extra = Objects.requireNonNull(extra, "Falta el extra");
    }

    /** {@inheritDoc} */
    @Override
    public String descripcion() {
        return envuelto.descripcion() + " + " + extra.nombre();
    }

    /** {@inheritDoc} */
    @Override
    public long precioCentavos() {
        return envuelto.precioCentavos() + extra.precioCentavos();
    }

    /** {@inheritDoc} */
    @Override
    public List<String> extras() {
        List<String> codigos = new ArrayList<>(envuelto.extras());
        codigos.add(extra.name());
        return List.copyOf(codigos);
    }
}
