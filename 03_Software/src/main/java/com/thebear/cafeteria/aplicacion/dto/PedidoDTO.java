package com.thebear.cafeteria.aplicacion.dto;

import java.util.List;

/**
 * DTO de un pedido para la caja y el tablero de la barra.
 *
 * @param id               identificador
 * @param cliente          nombre del cliente o "Mostrador"
 * @param paraLlevar       si es para llevar
 * @param lineas           líneas
 * @param subtotal         subtotal con formato
 * @param descuento        descuento con formato (por ejemplo "10 % · -$13.60"), o vacío
 * @param total            total con formato
 * @param totalCentavos    total en centavos
 * @param ivaIncluido      IVA incluido con formato
 * @param estado           estado actual
 * @param hora             hora de registro (HH:mm)
 * @param accionSiguiente  texto del botón para avanzar, o {@code null} si el estado es final
 * @param puedeCancelarse  si se muestra el botón de cancelar
 * @param puntosOtorgados  puntos otorgados al cliente
 */
public record PedidoDTO(String id, String cliente, boolean paraLlevar, List<LineaDTO> lineas, String subtotal,
                        String descuento, String total, long totalCentavos, String ivaIncluido, String estado,
                        String hora, String accionSiguiente, boolean puedeCancelarse, int puntosOtorgados) {

    /**
     * Copia la lista de líneas.
     *
     * @param id               identificador
     * @param cliente          nombre del cliente o "Mostrador"
     * @param paraLlevar       si es para llevar
     * @param lineas           líneas
     * @param subtotal         subtotal con formato
     * @param descuento        descuento con formato (por ejemplo "10 % · -$13.60"), o vacío
     * @param total            total con formato
     * @param totalCentavos    total en centavos
     * @param ivaIncluido      IVA incluido con formato
     * @param estado           estado actual
     * @param hora             hora de registro (HH:mm)
     * @param accionSiguiente  texto del botón para avanzar, o {@code null} si el estado es final
     * @param puedeCancelarse  si se muestra el botón de cancelar
     * @param puntosOtorgados  puntos otorgados al cliente
     */
    public PedidoDTO {
        lineas = List.copyOf(lineas);
    }
}
