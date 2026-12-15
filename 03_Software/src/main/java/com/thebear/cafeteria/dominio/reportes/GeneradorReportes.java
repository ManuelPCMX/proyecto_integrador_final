package com.thebear.cafeteria.dominio.reportes;

import com.thebear.cafeteria.dominio.pedidos.EstadoPedido;
import com.thebear.cafeteria.dominio.pedidos.LineaPedido;
import com.thebear.cafeteria.dominio.pedidos.Pedido;
import com.thebear.cafeteria.dominio.personal.Empleado;
import com.thebear.cafeteria.util.Moneda;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * <b>Sujeto real</b> del Proxy: calcula el reporte recorriendo los pedidos. No revisa permisos
 * (eso lo hace {@link ReportesProtegidos}).
 */
public final class GeneradorReportes implements ServicioReportes {

    /** Fuente de pedidos. */
    private final Supplier<List<Pedido>> pedidos;

    /** Zona horaria de la cafetería, para decidir a qué día pertenece cada pedido. */
    private final ZoneId zona;

    /** Nombres de producto por id, tomados de las líneas. */
    private final Map<String, String> nombres = new LinkedHashMap<>();

    /**
     * Crea el generador.
     *
     * @param pedidos fuente de pedidos
     * @param zona    zona horaria
     */
    public GeneradorReportes(Supplier<List<Pedido>> pedidos, ZoneId zona) {
        this.pedidos = Objects.requireNonNull(pedidos, "Falta la fuente de pedidos");
        this.zona = Objects.requireNonNull(zona, "Falta la zona horaria");
    }

    /** {@inheritDoc} */
    @Override
    public ReporteVentas ventasDelDia(Empleado solicitante, LocalDate dia) {
        int entregados = 0;
        int cancelados = 0;
        int enCurso = 0;
        long ventas = 0;
        Map<String, Integer> unidades = new LinkedHashMap<>();
        for (Pedido pedido : pedidos.get()) {
            if (!pedido.creado().atZone(zona).toLocalDate().equals(dia)) {
                continue;
            }
            if (pedido.estado() == EstadoPedido.ENTREGADO) {
                entregados++;
                ventas += pedido.totalCentavos();
                for (LineaPedido linea : pedido.lineas()) {
                    unidades.merge(linea.productoId(), linea.cantidad(), Integer::sum);
                    nombres.putIfAbsent(linea.productoId(), nombreBase(linea.descripcion()));
                }
            } else if (pedido.estado() == EstadoPedido.CANCELADO) {
                cancelados++;
            } else {
                enCurso++;
            }
        }
        List<ProductoVendido> top = unidades.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(3)
                .map(e -> new ProductoVendido(e.getKey(), nombres.get(e.getKey()), e.getValue()))
                .toList();
        long promedio = entregados == 0 ? 0 : Math.round((double) ventas / entregados);
        return new ReporteVentas(dia, entregados, cancelados, enCurso, ventas, Moneda.ivaIncluido(ventas), promedio, top);
    }

    /**
     * Quita los extras de una descripción.
     *
     * @param descripcion por ejemplo "Latte + shot extra"
     * @return "Latte"
     */
    private static String nombreBase(String descripcion) {
        int mas = descripcion.indexOf(" + ");
        return mas < 0 ? descripcion : descripcion.substring(0, mas);
    }
}
