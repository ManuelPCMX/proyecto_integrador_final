package com.thebear.cafeteria.aplicacion;

import com.thebear.cafeteria.dominio.pedidos.EstadoPedido;
import com.thebear.cafeteria.dominio.pedidos.OyentePedido;
import com.thebear.cafeteria.dominio.pedidos.Pedido;
import com.thebear.cafeteria.persistencia.RepositorioClientes;

import java.util.Objects;

/**
 * <b>Observador</b>: al entregar un pedido, acumula los puntos del cliente de lealtad.
 *
 * <p>Los puntos se otorgan al <b>entregar</b> (no al registrar), para no dar puntos por pedidos
 * que después se cancelan.</p>
 */
public final class AcumuladorPuntos implements OyentePedido {

    /** Repositorio de clientes. */
    private final RepositorioClientes clientes;

    /**
     * Crea el acumulador.
     *
     * @param clientes repositorio de clientes
     */
    public AcumuladorPuntos(RepositorioClientes clientes) {
        this.clientes = Objects.requireNonNull(clientes, "Falta el repositorio de clientes");
    }

    /** {@inheritDoc} */
    @Override
    public void alCambiarEstado(Pedido pedido, EstadoPedido anterior) {
        if (pedido.estado() != EstadoPedido.ENTREGADO || pedido.clienteId() == null) {
            return;
        }
        clientes.buscar(pedido.clienteId()).ifPresent(cliente -> {
            pedido.registrarPuntos(cliente.acumularPorPago(pedido.totalCentavos()));
            clientes.guardar(cliente);
        });
    }
}
