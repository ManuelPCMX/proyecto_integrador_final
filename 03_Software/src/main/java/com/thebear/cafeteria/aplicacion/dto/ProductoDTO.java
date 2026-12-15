package com.thebear.cafeteria.aplicacion.dto;

/**
 * DTO de un producto del menú.
 *
 * @param id             identificador
 * @param nombre         nombre
 * @param categoria      "BEBIDA" o "ALIMENTO"
 * @param precio         precio con formato, por ejemplo "$68.00"
 * @param precioCentavos precio en centavos
 * @param disponible     si se puede vender hoy
 * @param admiteExtras   si acepta extras
 */
public record ProductoDTO(String id, String nombre, String categoria, String precio, long precioCentavos,
                          boolean disponible, boolean admiteExtras) {
}
