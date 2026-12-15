package com.thebear.cafeteria.dominio.pedidos;

import com.thebear.cafeteria.dominio.DatosInvalidosException;
import com.thebear.cafeteria.dominio.bebidas.ArticuloBase;
import com.thebear.cafeteria.dominio.bebidas.ArticuloVendible;
import com.thebear.cafeteria.dominio.bebidas.ExtraDecorador;
import com.thebear.cafeteria.dominio.bebidas.TipoExtra;
import com.thebear.cafeteria.dominio.clientes.ClienteLealtad;
import com.thebear.cafeteria.dominio.menu.Menu;
import com.thebear.cafeteria.dominio.menu.Producto;
import com.thebear.cafeteria.util.Moneda;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Patrón <b>Builder</b>: arma un {@link Pedido} paso a paso y valida todas las reglas al
 * final, en {@link #construir()}.
 *
 * <p>Reglas: al menos 1 y como máximo {@value #LINEAS_MAXIMAS} líneas; cantidad de 1 a
 * {@value #CANTIDAD_MAXIMA}; solo productos existentes y disponibles; extras solo en bebidas y
 * como máximo {@value TipoExtra#MAXIMO_POR_BEBIDA} por bebida, sin repetir.</p>
 */
public final class ConstructorPedido {

    /** Máximo de líneas por pedido. */
    public static final int LINEAS_MAXIMAS = 20;

    /** Máximo de unidades por línea. */
    public static final int CANTIDAD_MAXIMA = 10;

    /** Menú donde se buscan los productos. */
    private final Menu menu;

    /** Id que tendrá el pedido. */
    private final String id;

    /** Momento de registro. */
    private final Instant ahora;

    /** Líneas agregadas. */
    private final List<LineaPedido> lineas = new ArrayList<>();

    /** Cliente de lealtad, o {@code null}. */
    private ClienteLealtad cliente;

    /** Si es para llevar. */
    private boolean paraLlevar;

    /**
     * Empieza un pedido.
     *
     * @param menu  menú
     * @param id    id asignado al pedido
     * @param ahora momento de registro
     */
    public ConstructorPedido(Menu menu, String id, Instant ahora) {
        this.menu = Objects.requireNonNull(menu, "Falta el menú");
        this.id = Objects.requireNonNull(id, "Falta el id");
        this.ahora = Objects.requireNonNull(ahora, "Falta la fecha");
    }

    /**
     * Asocia un cliente de lealtad (aplica su descuento).
     *
     * @param clienteLealtad cliente, o {@code null} para venta de mostrador
     * @return este constructor
     */
    public ConstructorPedido paraCliente(ClienteLealtad clienteLealtad) {
        this.cliente = clienteLealtad;
        return this;
    }

    /**
     * Indica si es para llevar.
     *
     * @param llevar {@code true} si es para llevar
     * @return este constructor
     */
    public ConstructorPedido paraLlevar(boolean llevar) {
        this.paraLlevar = llevar;
        return this;
    }

    /**
     * Agrega una línea.
     *
     * @param productoId    id del producto
     * @param cantidad      unidades
     * @param codigosExtras códigos de extras (solo bebidas)
     * @return este constructor
     * @throws DatosInvalidosException si el producto, la cantidad o los extras no son válidos
     */
    public ConstructorPedido agregar(String productoId, int cantidad, List<String> codigosExtras) {
        Producto producto = menu.buscar(productoId)
                .orElseThrow(() -> new DatosInvalidosException("El producto " + productoId + " no existe en el menú"));
        if (!producto.disponible()) {
            throw new DatosInvalidosException(producto.nombre() + " no está disponible hoy");
        }
        if (cantidad < 1 || cantidad > CANTIDAD_MAXIMA) {
            throw new DatosInvalidosException("La cantidad debe ser de 1 a " + CANTIDAD_MAXIMA);
        }
        List<String> codigos = codigosExtras == null ? List.of() : codigosExtras;
        if (!codigos.isEmpty() && !producto.admiteExtras()) {
            throw new DatosInvalidosException(producto.nombre() + " no admite extras");
        }
        if (codigos.size() > TipoExtra.MAXIMO_POR_BEBIDA) {
            throw new DatosInvalidosException("Máximo " + TipoExtra.MAXIMO_POR_BEBIDA + " extras por bebida");
        }
        if (codigos.stream().distinct().count() != codigos.size()) {
            throw new DatosInvalidosException("No se puede repetir un extra en la misma bebida");
        }
        ArticuloVendible articulo = new ArticuloBase(producto);
        for (String codigo : codigos) {
            TipoExtra extra = TipoExtra.desdeCodigo(codigo)
                    .orElseThrow(() -> new DatosInvalidosException("Extra desconocido: " + codigo));
            articulo = new ExtraDecorador(articulo, extra);
        }
        lineas.add(new LineaPedido(producto.id(), articulo.descripcion(), articulo.extras(), cantidad,
                articulo.precioCentavos()));
        return this;
    }

    /**
     * Valida y construye el pedido en estado RECIBIDO.
     *
     * @return el pedido
     * @throws DatosInvalidosException si no hay líneas o hay demasiadas
     */
    public Pedido construir() {
        if (lineas.isEmpty()) {
            throw new DatosInvalidosException("El pedido debe tener al menos un producto");
        }
        if (lineas.size() > LINEAS_MAXIMAS) {
            throw new DatosInvalidosException("Máximo " + LINEAS_MAXIMAS + " líneas por pedido");
        }
        long subtotal = lineas.stream().mapToLong(LineaPedido::importeCentavos).sum();
        int porcentaje = cliente == null ? 0 : cliente.nivel().descuento();
        long descuento = Moneda.porcentaje(subtotal, porcentaje);
        String nombre = cliente == null ? "Mostrador" : cliente.nombre();
        return new Pedido(id, cliente == null ? null : cliente.id(), nombre, lineas, paraLlevar, subtotal, porcentaje,
                descuento, subtotal - descuento, ahora, List.of(new CambioEstado(EstadoPedido.RECIBIDO, ahora)), 0);
    }
}
