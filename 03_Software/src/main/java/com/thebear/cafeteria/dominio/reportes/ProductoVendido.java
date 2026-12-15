package com.thebear.cafeteria.dominio.reportes;

/**
 * Unidades vendidas de un producto en el periodo.
 *
 * @param productoId id del producto
 * @param nombre     nombre del producto
 * @param unidades   unidades vendidas
 */
public record ProductoVendido(String productoId, String nombre, int unidades) {
}
