package com.thebear.cafeteria.aplicacion.dto;

/**
 * DTO de un extra para bebidas.
 *
 * @param codigo         código, por ejemplo "SHOT_EXTRA"
 * @param nombre         nombre para el ticket
 * @param precio         precio con formato
 * @param precioCentavos precio en centavos
 */
public record ExtraDTO(String codigo, String nombre, String precio, long precioCentavos) {
}
