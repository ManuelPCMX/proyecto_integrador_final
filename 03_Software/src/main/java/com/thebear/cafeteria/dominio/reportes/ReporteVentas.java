package com.thebear.cafeteria.dominio.reportes;

import java.time.LocalDate;
import java.util.List;

/**
 * Resultado del reporte de ventas de un día.
 *
 * @param dia                   día del reporte
 * @param pedidosEntregados     pedidos entregados (los únicos que cuentan como venta)
 * @param pedidosCancelados     pedidos cancelados
 * @param pedidosEnCurso        pedidos todavía no entregados ni cancelados
 * @param ventasCentavos        suma de los totales entregados
 * @param ivaIncluidoCentavos   IVA incluido en las ventas
 * @param ticketPromedioCentavos venta promedio por pedido entregado
 * @param masVendidos           hasta 3 productos con más unidades vendidas
 */
public record ReporteVentas(LocalDate dia, int pedidosEntregados, int pedidosCancelados, int pedidosEnCurso,
                            long ventasCentavos, long ivaIncluidoCentavos, long ticketPromedioCentavos,
                            List<ProductoVendido> masVendidos) {

    /**
     * Copia la lista para que el reporte sea inmutable.
     *
     * @param dia                   día del reporte
     * @param pedidosEntregados     pedidos entregados (los únicos que cuentan como venta)
     * @param pedidosCancelados     pedidos cancelados
     * @param pedidosEnCurso        pedidos todavía no entregados ni cancelados
     * @param ventasCentavos        suma de los totales entregados
     * @param ivaIncluidoCentavos   IVA incluido en las ventas
     * @param ticketPromedioCentavos venta promedio por pedido entregado
     * @param masVendidos           hasta 3 productos con más unidades vendidas
     */
    public ReporteVentas {
        masVendidos = List.copyOf(masVendidos);
    }
}
