package com.thebear.cafeteria.aplicacion.dto;

/**
 * DTO de una línea de pedido.
 *
 * @param descripcion    descripción con extras
 * @param cantidad       unidades
 * @param precioUnitario precio unitario con formato
 * @param importe        importe con formato
 */
public record LineaDTO(String descripcion, int cantidad, String precioUnitario, String importe) {
}
