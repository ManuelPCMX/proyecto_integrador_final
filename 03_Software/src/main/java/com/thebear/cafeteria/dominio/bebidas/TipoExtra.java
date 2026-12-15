package com.thebear.cafeteria.dominio.bebidas;

import java.util.Optional;

/**
 * Extras que se pueden agregar a una bebida.
 */
public enum TipoExtra {

    /** Shot extra de espresso. */
    SHOT_EXTRA("shot extra", 1_200),

    /** Cambio a leche de avena. */
    LECHE_AVENA("leche de avena", 1_000),

    /** Jarabe de vainilla. */
    JARABE_VAINILLA("jarabe de vainilla", 800),

    /** Crema batida. */
    CREMA_BATIDA("crema batida", 900);

    /** Máximo de extras por bebida. */
    public static final int MAXIMO_POR_BEBIDA = 3;

    /** Nombre para el ticket. */
    private final String nombre;

    /** Precio en centavos. */
    private final long precioCentavos;

    /**
     * Crea el extra.
     *
     * @param nombre         nombre para el ticket
     * @param precioCentavos precio en centavos
     */
    TipoExtra(String nombre, long precioCentavos) {
        this.nombre = nombre;
        this.precioCentavos = precioCentavos;
    }

    /**
     * Nombre para el ticket.
     *
     * @return el nombre
     */
    public String nombre() {
        return nombre;
    }

    /**
     * Precio del extra.
     *
     * @return precio en centavos
     */
    public long precioCentavos() {
        return precioCentavos;
    }

    /**
     * Busca un extra por su código.
     *
     * @param codigo por ejemplo "SHOT_EXTRA"
     * @return el extra, o vacío si no existe
     */
    public static Optional<TipoExtra> desdeCodigo(String codigo) {
        for (TipoExtra tipo : values()) {
            if (tipo.name().equals(codigo)) {
                return Optional.of(tipo);
            }
        }
        return Optional.empty();
    }
}
