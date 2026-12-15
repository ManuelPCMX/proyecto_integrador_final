package com.thebear.cafeteria.dominio.pedidos;

import com.thebear.cafeteria.dominio.ReglaNegocioException;

/**
 * Patrón <b>State</b>: comportamiento del pedido en cada fase de su ciclo de vida.
 *
 * <p>Cada fase sabe a qué fase pasa al avanzar, si se puede cancelar y qué texto mostrar en el
 * botón de la barra. Así las reglas de cada estado viven en un solo lugar, en vez de repetirse
 * en {@code switch} dentro de {@link Pedido} y del mapeador.</p>
 */
public sealed interface FaseDelPedido
        permits FaseDelPedido.Recibido, FaseDelPedido.EnPreparacion, FaseDelPedido.Listo,
        FaseDelPedido.Entregado, FaseDelPedido.Cancelado {

    /**
     * Código del estado (el que se guarda y se muestra).
     *
     * @return el estado
     */
    EstadoPedido codigo();

    /**
     * Fase a la que pasa el pedido al avanzar.
     *
     * @param id id del pedido, para el mensaje de error
     * @return la siguiente fase
     * @throws ReglaNegocioException si la fase es final
     */
    FaseDelPedido siguiente(String id);

    /**
     * Indica si en esta fase se puede cancelar.
     *
     * @return {@code true} si se puede cancelar
     */
    default boolean puedeCancelarse() {
        return false;
    }

    /**
     * Texto del botón para avanzar desde esta fase.
     *
     * @return el texto, o {@code null} si la fase es final
     */
    default String accionSiguiente() {
        return null;
    }

    /**
     * Indica si la fase es final (ya no cambia).
     *
     * @return {@code true} si es final
     */
    default boolean esFinal() {
        return false;
    }

    /**
     * Fase a la que pasa el pedido al cancelar.
     *
     * @param id id del pedido, para el mensaje de error
     * @return la fase cancelada
     * @throws ReglaNegocioException si en esta fase no se puede cancelar
     */
    default FaseDelPedido cancelar(String id) {
        if (!puedeCancelarse()) {
            throw new ReglaNegocioException("El pedido " + id + " ya está " + codigo().name().toLowerCase().replace('_', ' ')
                    + "; no se puede cancelar");
        }
        return Cancelado.INSTANCIA;
    }

    /**
     * Fase que corresponde a un código guardado.
     *
     * @param estado código
     * @return la fase
     */
    static FaseDelPedido de(EstadoPedido estado) {
        return switch (estado) {
            case RECIBIDO -> Recibido.INSTANCIA;
            case EN_PREPARACION -> EnPreparacion.INSTANCIA;
            case LISTO -> Listo.INSTANCIA;
            case ENTREGADO -> Entregado.INSTANCIA;
            case CANCELADO -> Cancelado.INSTANCIA;
        };
    }

    /** Fase inicial: registrado en caja. */
    final class Recibido implements FaseDelPedido {

        /** Única instancia (la fase no tiene datos propios). */
        static final Recibido INSTANCIA = new Recibido();

        /** Constructor privado: usar {@link #INSTANCIA}. */
        private Recibido() {
        }

        /** {@inheritDoc} */
        @Override
        public EstadoPedido codigo() {
            return EstadoPedido.RECIBIDO;
        }

        /** {@inheritDoc} */
        @Override
        public FaseDelPedido siguiente(String id) {
            return EnPreparacion.INSTANCIA;
        }

        /** {@inheritDoc} */
        @Override
        public boolean puedeCancelarse() {
            return true;
        }

        /** {@inheritDoc} */
        @Override
        public String accionSiguiente() {
            return "Iniciar preparación";
        }
    }

    /** La barra o la cocina lo están preparando. */
    final class EnPreparacion implements FaseDelPedido {

        /** Única instancia. */
        static final EnPreparacion INSTANCIA = new EnPreparacion();

        /** Constructor privado: usar {@link #INSTANCIA}. */
        private EnPreparacion() {
        }

        /** {@inheritDoc} */
        @Override
        public EstadoPedido codigo() {
            return EstadoPedido.EN_PREPARACION;
        }

        /** {@inheritDoc} */
        @Override
        public FaseDelPedido siguiente(String id) {
            return Listo.INSTANCIA;
        }

        /** {@inheritDoc} */
        @Override
        public boolean puedeCancelarse() {
            return true;
        }

        /** {@inheritDoc} */
        @Override
        public String accionSiguiente() {
            return "Marcar como listo";
        }
    }

    /** Listo para entregar: ya no se cancela. */
    final class Listo implements FaseDelPedido {

        /** Única instancia. */
        static final Listo INSTANCIA = new Listo();

        /** Constructor privado: usar {@link #INSTANCIA}. */
        private Listo() {
        }

        /** {@inheritDoc} */
        @Override
        public EstadoPedido codigo() {
            return EstadoPedido.LISTO;
        }

        /** {@inheritDoc} */
        @Override
        public FaseDelPedido siguiente(String id) {
            return Entregado.INSTANCIA;
        }

        /** {@inheritDoc} */
        @Override
        public String accionSiguiente() {
            return "Entregar";
        }
    }

    /** Entregado al cliente (final). */
    final class Entregado implements FaseDelPedido {

        /** Única instancia. */
        static final Entregado INSTANCIA = new Entregado();

        /** Constructor privado: usar {@link #INSTANCIA}. */
        private Entregado() {
        }

        /** {@inheritDoc} */
        @Override
        public EstadoPedido codigo() {
            return EstadoPedido.ENTREGADO;
        }

        /** {@inheritDoc} */
        @Override
        public FaseDelPedido siguiente(String id) {
            throw new ReglaNegocioException("El pedido " + id + " ya fue entregado");
        }

        /** {@inheritDoc} */
        @Override
        public boolean esFinal() {
            return true;
        }
    }

    /** Cancelado (final). */
    final class Cancelado implements FaseDelPedido {

        /** Única instancia. */
        static final Cancelado INSTANCIA = new Cancelado();

        /** Constructor privado: usar {@link #INSTANCIA}. */
        private Cancelado() {
        }

        /** {@inheritDoc} */
        @Override
        public EstadoPedido codigo() {
            return EstadoPedido.CANCELADO;
        }

        /** {@inheritDoc} */
        @Override
        public FaseDelPedido siguiente(String id) {
            throw new ReglaNegocioException("El pedido " + id + " está cancelado");
        }

        /** {@inheritDoc} */
        @Override
        public boolean esFinal() {
            return true;
        }
    }
}
