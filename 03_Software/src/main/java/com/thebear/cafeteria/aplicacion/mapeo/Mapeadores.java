package com.thebear.cafeteria.aplicacion.mapeo;

import com.thebear.cafeteria.aplicacion.dto.ExtraDTO;
import com.thebear.cafeteria.aplicacion.dto.LineaDTO;
import com.thebear.cafeteria.aplicacion.dto.PedidoDTO;
import com.thebear.cafeteria.aplicacion.dto.PerfilClienteDTO;
import com.thebear.cafeteria.aplicacion.dto.ProductoDTO;
import com.thebear.cafeteria.aplicacion.dto.ReporteDTO;
import com.thebear.cafeteria.aplicacion.dto.SesionDTO;
import com.thebear.cafeteria.dominio.bebidas.TipoExtra;
import com.thebear.cafeteria.dominio.clientes.ClienteLealtad;
import com.thebear.cafeteria.dominio.clientes.NivelLealtad;
import com.thebear.cafeteria.dominio.menu.Producto;
import com.thebear.cafeteria.dominio.pedidos.LineaPedido;
import com.thebear.cafeteria.dominio.pedidos.Pedido;
import com.thebear.cafeteria.dominio.personal.Empleado;
import com.thebear.cafeteria.dominio.reportes.ReporteVentas;
import com.thebear.cafeteria.util.Moneda;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Mapeadores <b>explícitos</b> entidad → DTO. Cada campo se copia a mano; lo que no se copia
 * (hashes, teléfonos, ids internos) no sale por la API.
 */
public final class Mapeadores {

    /** Formato de hora. */
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    /** Constructor privado: solo métodos estáticos. */
    private Mapeadores() {
    }

    /**
     * Producto → DTO.
     *
     * @param p producto
     * @return DTO
     */
    public static ProductoDTO producto(Producto p) {
        return new ProductoDTO(p.id(), p.nombre(), p.categoria().name(), Moneda.formatear(p.precioCentavos()),
                p.precioCentavos(), p.disponible(), p.admiteExtras());
    }

    /**
     * Extra → DTO.
     *
     * @param e extra
     * @return DTO
     */
    public static ExtraDTO extra(TipoExtra e) {
        return new ExtraDTO(e.name(), e.nombre(), Moneda.formatear(e.precioCentavos()), e.precioCentavos());
    }

    /**
     * Pedido → DTO.
     *
     * @param p    pedido
     * @param zona zona horaria para la hora
     * @return DTO
     */
    public static PedidoDTO pedido(Pedido p, ZoneId zona) {
        String descuento = p.descuentoPorcentaje() == 0 ? ""
                : p.descuentoPorcentaje() + " % · -" + Moneda.formatear(p.descuentoCentavos());
        return new PedidoDTO(p.id(), p.nombreCliente(), p.paraLlevar(),
                p.lineas().stream().map(Mapeadores::linea).toList(), Moneda.formatear(p.subtotalCentavos()), descuento,
                Moneda.formatear(p.totalCentavos()), p.totalCentavos(), Moneda.formatear(Moneda.ivaIncluido(p.totalCentavos())),
                p.estado().name(), p.creado().atZone(zona).format(HORA), accionSiguiente(p), p.puedeCancelarse(),
                p.puntosOtorgados());
    }

    /**
     * Texto del botón para avanzar el pedido.
     *
     * @param p pedido
     * @return texto, o {@code null} si ya no avanza
     */
    private static String accionSiguiente(Pedido p) {
        return switch (p.estado()) {
            case RECIBIDO -> "Iniciar preparación";
            case EN_PREPARACION -> "Marcar como listo";
            case LISTO -> "Entregar";
            case ENTREGADO, CANCELADO -> null;
        };
    }

    /**
     * Línea → DTO.
     *
     * @param l línea
     * @return DTO
     */
    private static LineaDTO linea(LineaPedido l) {
        return new LineaDTO(l.descripcion(), l.cantidad(), Moneda.formatear(l.precioUnitarioCentavos()),
                Moneda.formatear(l.importeCentavos()));
    }

    /**
     * Cliente → perfil DTO (sin teléfono ni hash; correo enmascarado).
     *
     * @param c cliente
     * @return DTO
     */
    public static PerfilClienteDTO perfil(ClienteLealtad c) {
        NivelLealtad nivel = c.nivel();
        int faltan = switch (nivel) {
            case BRONCE -> NivelLealtad.PLATA.puntosMinimos() - c.puntos();
            case PLATA -> NivelLealtad.ORO.puntosMinimos() - c.puntos();
            case ORO -> 0;
        };
        return new PerfilClienteDTO(c.id(), c.nombre(), enmascarar(c.correo()), nivel.name(), c.puntos(),
                nivel.descuento() + " %", faltan);
    }

    /**
     * Oculta la parte local del correo.
     *
     * @param correo correo completo
     * @return por ejemplo "a***@correo.mx"
     */
    public static String enmascarar(String correo) {
        int arroba = correo.indexOf('@');
        return arroba <= 0 ? "***" : correo.charAt(0) + "***" + correo.substring(arroba);
    }

    /**
     * Reporte → DTO.
     *
     * @param r reporte
     * @return DTO
     */
    public static ReporteDTO reporte(ReporteVentas r) {
        return new ReporteDTO(r.dia().toString(), r.pedidosEntregados(), r.pedidosCancelados(), r.pedidosEnCurso(),
                Moneda.formatear(r.ventasCentavos()), Moneda.formatear(r.ivaIncluidoCentavos()),
                Moneda.formatear(r.ticketPromedioCentavos()),
                r.masVendidos().stream().map(v -> v.nombre() + " · " + v.unidades() + " u.").toList());
    }

    /**
     * Empleado → DTO de sesión (sin el hash).
     *
     * @param e empleado
     * @return DTO
     */
    public static SesionDTO sesion(Empleado e) {
        return new SesionDTO(e.usuario(), e.nombre(), e.rol().name());
    }
}
