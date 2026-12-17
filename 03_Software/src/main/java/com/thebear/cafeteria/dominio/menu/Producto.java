package com.thebear.cafeteria.dominio.menu;

/**
 * Producto del menú de The Bear.
 *
 * @param id             identificador, por ejemplo "B-01"
 * @param nombre         nombre que ve el cliente
 * @param categoria      bebida o alimento
 * @param precioCentavos precio base en centavos (IVA incluido)
 * @param disponible     si se puede vender hoy
 */
public record Producto(String id, String nombre, Categoria categoria, long precioCentavos, boolean disponible) {

    /**
     * Valida los datos del producto.
     *
     * @param id             identificador, por ejemplo "B-01"
     * @param nombre         nombre que ve el cliente
     * @param categoria      bebida o alimento
     * @param precioCentavos precio base en centavos (IVA incluido)
     * @param disponible     si se puede vender hoy
     * @throws IllegalArgumentException si falta un dato o el precio no es positivo
     */
    public Producto {
        if (id == null || id.isBlank() || nombre == null || nombre.isBlank() || categoria == null) {
            throw new IllegalArgumentException("El producto necesita id, nombre y categoría");
        }
        if (precioCentavos <= 0) {
            throw new IllegalArgumentException("El precio debe ser positivo: " + id);
        }
    }

    /**
     * Indica si el producto admite extras (solo las bebidas).
     *
     * @return {@code true} si es bebida
     */
    public boolean admiteExtras() {
        return categoria == Categoria.BEBIDA;
    }
}
