package com.thebear.cafeteria.aplicacion.dto;

import java.util.List;

/**
 * Datos de entrada para registrar un pedido.
 *
 * @param clienteId  id del cliente de lealtad, o {@code null}
 * @param paraLlevar si es para llevar
 * @param lineas     líneas solicitadas
 */
public record SolicitudPedido(String clienteId, boolean paraLlevar, List<SolicitudLinea> lineas) {

    /**
     * Copia la lista de líneas ({@code null} se toma como vacía).
     *
     * @param clienteId  id del cliente de lealtad, o {@code null}
     * @param paraLlevar si es para llevar
     * @param lineas     líneas solicitadas
     */
    public SolicitudPedido {
        lineas = lineas == null ? List.of() : List.copyOf(lineas);
    }
}
