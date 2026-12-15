package com.thebear.cafeteria.dominio.bebidas;

import java.util.List;

/**
 * <b>Componente</b> del patrón Decorator: algo que se puede vender, con descripción y precio.
 *
 * <p>Lo implementan el producto base ({@link ArticuloBase}) y los extras
 * ({@link ExtraDecorador}), que envuelven a otro artículo y le suman su precio.</p>
 */
public interface ArticuloVendible {

    /**
     * Descripción para el ticket.
     *
     * @return por ejemplo "Latte de la casa + shot extra + leche de avena"
     */
    String descripcion();

    /**
     * Precio unitario en centavos, incluidos los extras.
     *
     * @return precio en centavos
     */
    long precioCentavos();

    /**
     * Códigos de los extras aplicados, en orden.
     *
     * @return lista de códigos (vacía si no hay extras)
     */
    List<String> extras();
}
