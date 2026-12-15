package com.thebear.cafeteria.dominio.pedidos;

import com.thebear.cafeteria.dominio.ReglaNegocioException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * <b>Entidad</b>: un pedido de la cafetería, con sus líneas, importes y estado.
 *
 * <p>Se crea con {@link ConstructorPedido} (patrón Builder). El estado avanza
 * RECIBIDO → EN_PREPARACION → LISTO → ENTREGADO, y puede cancelarse antes de estar listo.</p>
 */
public final class Pedido {

    /** Identificador, por ejemplo "P-0001". */
    private final String id;

    /** Cliente de lealtad, o {@code null} si es venta de mostrador. */
    private final String clienteId;

    /** Nombre para el aviso de "pedido listo". */
    private final String nombreCliente;

    /** Líneas del pedido. */
    private final List<LineaPedido> lineas;

    /** Si es para llevar. */
    private final boolean paraLlevar;

    /** Suma de las líneas. */
    private final long subtotalCentavos;

    /** Porcentaje de descuento aplicado por nivel de lealtad. */
    private final int descuentoPorcentaje;

    /** Descuento en centavos. */
    private final long descuentoCentavos;

    /** Total a pagar (IVA incluido). */
    private final long totalCentavos;

    /** Fecha y hora de registro. */
    private final Instant creado;

    /** Estado actual. */
    private EstadoPedido estado;

    /** Historial de cambios de estado. */
    private final List<CambioEstado> historial = new ArrayList<>();

    /** Puntos otorgados al entregar (0 hasta entonces). */
    private int puntosOtorgados;

    /**
     * Crea o reconstruye un pedido. Para pedidos nuevos, usar {@link ConstructorPedido}.
     *
     * @param id                  identificador
     * @param clienteId           cliente o {@code null}
     * @param nombreCliente       nombre para avisos
     * @param lineas              líneas (al menos una)
     * @param paraLlevar          si es para llevar
     * @param subtotalCentavos    subtotal
     * @param descuentoPorcentaje porcentaje de descuento
     * @param descuentoCentavos   descuento
     * @param totalCentavos       total
     * @param creado              fecha de registro
     * @param historial           cambios de estado (el último es el estado actual)
     * @param puntosOtorgados     puntos otorgados
     */
    public Pedido(String id, String clienteId, String nombreCliente, List<LineaPedido> lineas, boolean paraLlevar,
                  long subtotalCentavos, int descuentoPorcentaje, long descuentoCentavos, long totalCentavos,
                  Instant creado, List<CambioEstado> historial, int puntosOtorgados) {
        this.id = Objects.requireNonNull(id, "Falta el id");
        this.clienteId = clienteId;
        this.nombreCliente = Objects.requireNonNull(nombreCliente, "Falta el nombre del cliente");
        if (lineas == null || lineas.isEmpty()) {
            throw new IllegalArgumentException("El pedido necesita al menos una línea");
        }
        this.lineas = List.copyOf(lineas);
        this.paraLlevar = paraLlevar;
        this.subtotalCentavos = subtotalCentavos;
        this.descuentoPorcentaje = descuentoPorcentaje;
        this.descuentoCentavos = descuentoCentavos;
        this.totalCentavos = totalCentavos;
        this.creado = Objects.requireNonNull(creado, "Falta la fecha");
        if (historial == null || historial.isEmpty()) {
            throw new IllegalArgumentException("El pedido necesita al menos un estado");
        }
        this.historial.addAll(historial);
        this.estado = historial.get(historial.size() - 1).estado();
        this.puntosOtorgados = puntosOtorgados;
    }

    /**
     * Avanza al siguiente estado.
     *
     * @param ahora momento del cambio
     * @throws ReglaNegocioException si el pedido ya está en un estado final
     */
    public void avanzar(Instant ahora) {
        switch (estado) {
            case RECIBIDO -> estado = EstadoPedido.EN_PREPARACION;
            case EN_PREPARACION -> estado = EstadoPedido.LISTO;
            case LISTO -> estado = EstadoPedido.ENTREGADO;
            case ENTREGADO -> throw new ReglaNegocioException("El pedido " + id + " ya fue entregado");
            case CANCELADO -> throw new ReglaNegocioException("El pedido " + id + " está cancelado");
            default -> throw new IllegalStateException("Estado desconocido: " + estado);
        }
        historial.add(new CambioEstado(estado, ahora));
    }

    /**
     * Cancela el pedido, si todavía no está listo.
     *
     * @param ahora momento del cambio
     * @throws ReglaNegocioException si ya está listo, entregado o cancelado
     */
    public void cancelar(Instant ahora) {
        if (estado == EstadoPedido.RECIBIDO || estado == EstadoPedido.EN_PREPARACION) {
            estado = EstadoPedido.CANCELADO;
            historial.add(new CambioEstado(estado, ahora));
        } else if (estado == EstadoPedido.LISTO) {
            throw new ReglaNegocioException("El pedido " + id + " ya está listo; no se puede cancelar");
        } else {
            throw new ReglaNegocioException("El pedido " + id + " ya está " + estado.name().toLowerCase()
                    + "; no se puede cancelar");
        }
    }

    /**
     * Indica si el pedido ya no cambia de estado.
     *
     * @return {@code true} si está entregado o cancelado
     */
    public boolean esFinal() {
        return estado == EstadoPedido.ENTREGADO || estado == EstadoPedido.CANCELADO;
    }

    /**
     * Indica si todavía se puede cancelar.
     *
     * @return {@code true} si está recibido o en preparación
     */
    public boolean puedeCancelarse() {
        return estado == EstadoPedido.RECIBIDO || estado == EstadoPedido.EN_PREPARACION;
    }

    /**
     * Registra los puntos otorgados al cliente al entregar.
     *
     * @param puntos puntos otorgados
     */
    public void registrarPuntos(int puntos) {
        this.puntosOtorgados = puntos;
    }

    /**
     * Identificador.
     *
     * @return el id
     */
    public String id() {
        return id;
    }

    /**
     * Cliente de lealtad.
     *
     * @return id del cliente, o {@code null}
     */
    public String clienteId() {
        return clienteId;
    }

    /**
     * Nombre para avisos.
     *
     * @return el nombre
     */
    public String nombreCliente() {
        return nombreCliente;
    }

    /**
     * Líneas.
     *
     * @return lista inmodificable
     */
    public List<LineaPedido> lineas() {
        return lineas;
    }

    /**
     * Si es para llevar.
     *
     * @return {@code true} si es para llevar
     */
    public boolean paraLlevar() {
        return paraLlevar;
    }

    /**
     * Subtotal.
     *
     * @return centavos
     */
    public long subtotalCentavos() {
        return subtotalCentavos;
    }

    /**
     * Porcentaje de descuento.
     *
     * @return porcentaje
     */
    public int descuentoPorcentaje() {
        return descuentoPorcentaje;
    }

    /**
     * Descuento.
     *
     * @return centavos
     */
    public long descuentoCentavos() {
        return descuentoCentavos;
    }

    /**
     * Total.
     *
     * @return centavos
     */
    public long totalCentavos() {
        return totalCentavos;
    }

    /**
     * Fecha de registro.
     *
     * @return el instante
     */
    public Instant creado() {
        return creado;
    }

    /**
     * Estado actual.
     *
     * @return el estado
     */
    public EstadoPedido estado() {
        return estado;
    }

    /**
     * Historial de cambios de estado.
     *
     * @return lista inmodificable
     */
    public List<CambioEstado> historial() {
        return Collections.unmodifiableList(historial);
    }

    /**
     * Puntos otorgados.
     *
     * @return puntos
     */
    public int puntosOtorgados() {
        return puntosOtorgados;
    }
}
