package com.thebear.cafeteria.aplicacion.dto;

import java.util.List;

/**
 * DTO del reporte de ventas del día.
 *
 * @param dia               día (AAAA-MM-DD)
 * @param pedidosEntregados pedidos entregados
 * @param pedidosCancelados pedidos cancelados
 * @param pedidosEnCurso    pedidos en curso
 * @param ventas            ventas con formato
 * @param ivaIncluido       IVA incluido con formato
 * @param ticketPromedio    ticket promedio con formato
 * @param masVendidos       textos "Nombre · N u."
 */
public record ReporteDTO(String dia, int pedidosEntregados, int pedidosCancelados, int pedidosEnCurso, String ventas,
                         String ivaIncluido, String ticketPromedio, List<String> masVendidos) {

    /**
     * Copia la lista.
     *
     * @param dia               día (AAAA-MM-DD)
     * @param pedidosEntregados pedidos entregados
     * @param pedidosCancelados pedidos cancelados
     * @param pedidosEnCurso    pedidos en curso
     * @param ventas            ventas con formato
     * @param ivaIncluido       IVA incluido con formato
     * @param ticketPromedio    ticket promedio con formato
     * @param masVendidos       textos "Nombre · N u."
     */
    public ReporteDTO {
        masVendidos = List.copyOf(masVendidos);
    }
}
