package com.thebear.cafeteria.notificaciones;

import com.thebear.cafeteria.dominio.pedidos.EstadoPedido;
import com.thebear.cafeteria.dominio.pedidos.OyentePedido;
import com.thebear.cafeteria.dominio.pedidos.Pedido;

import java.time.Clock;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/**
 * <b>Observador</b>: la pantalla de la barra muestra los avisos de "pedido listo".
 *
 * <p>Guarda en memoria los últimos {@value #MAXIMO_AVISOS} avisos; la interfaz web los consulta.</p>
 */
public final class PantallaBarra implements OyentePedido {

    /** Avisos que se conservan. */
    public static final int MAXIMO_AVISOS = 20;

    /** Formato de hora. */
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    /** Reloj, para la hora del aviso. */
    private final Clock reloj;

    /** Avisos, del más reciente al más antiguo. */
    private final Deque<String> avisos = new ArrayDeque<>();

    /**
     * Crea la pantalla.
     *
     * @param reloj reloj con la zona de la cafetería
     */
    public PantallaBarra(Clock reloj) {
        this.reloj = Objects.requireNonNull(reloj, "Falta el reloj");
    }

    /** {@inheritDoc} */
    @Override
    public synchronized void alCambiarEstado(Pedido pedido, EstadoPedido anterior) {
        if (pedido.estado() == EstadoPedido.LISTO) {
            avisos.addFirst(LocalTime.now(reloj).format(HORA) + " · Pedido " + pedido.id() + " listo para "
                    + pedido.nombreCliente());
            while (avisos.size() > MAXIMO_AVISOS) {
                avisos.removeLast();
            }
        }
    }

    /**
     * Avisos actuales.
     *
     * @return copia de los avisos, del más reciente al más antiguo
     */
    public synchronized List<String> avisos() {
        return new ArrayList<>(avisos);
    }
}
