package com.thebear.cafeteria.dominio.pedidos;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * <b>Sujeto</b> del patrón Observer: avisa a los oyentes suscritos de cada cambio de estado.
 *
 * <p>Si un oyente falla, se registra el error y se sigue avisando a los demás: un fallo en el
 * aviso por correo no debe impedir que el pedido avance.</p>
 */
public final class PublicadorPedidos {

    /** Bitácora. */
    private static final Logger BITACORA = Logger.getLogger(PublicadorPedidos.class.getName());

    /** Oyentes suscritos. */
    private final List<OyentePedido> oyentes = new CopyOnWriteArrayList<>();

    /** Crea el publicador sin oyentes. */
    public PublicadorPedidos() {
    }

    /**
     * Suscribe un oyente.
     *
     * @param oyente oyente
     */
    public void suscribir(OyentePedido oyente) {
        oyentes.add(Objects.requireNonNull(oyente, "Falta el oyente"));
    }

    /**
     * Avisa a todos los oyentes.
     *
     * @param pedido   pedido que cambió
     * @param anterior estado anterior
     */
    public void publicar(Pedido pedido, EstadoPedido anterior) {
        for (OyentePedido oyente : oyentes) {
            try {
                oyente.alCambiarEstado(pedido, anterior);
            } catch (RuntimeException error) {
                BITACORA.log(Level.WARNING, "Un oyente falló al procesar el pedido " + pedido.id(), error);
            }
        }
    }
}
