package com.thebear.cafeteria.dominio.clientes;

/**
 * Nivel del programa de lealtad, según los puntos acumulados.
 */
public enum NivelLealtad {

    /** Menos de 300 puntos: sin descuento. */
    BRONCE(0, 0),

    /** De 300 a 999 puntos: 5 % de descuento. */
    PLATA(300, 5),

    /** 1000 puntos o más: 10 % de descuento. */
    ORO(1_000, 10);

    /** Puntos mínimos del nivel. */
    private final int puntosMinimos;

    /** Descuento en porcentaje. */
    private final int descuento;

    /**
     * Crea el nivel.
     *
     * @param puntosMinimos puntos mínimos
     * @param descuento     descuento en porcentaje
     */
    NivelLealtad(int puntosMinimos, int descuento) {
        this.puntosMinimos = puntosMinimos;
        this.descuento = descuento;
    }

    /**
     * Descuento del nivel.
     *
     * @return porcentaje de descuento
     */
    public int descuento() {
        return descuento;
    }

    /**
     * Puntos mínimos del nivel.
     *
     * @return puntos
     */
    public int puntosMinimos() {
        return puntosMinimos;
    }

    /**
     * Nivel que corresponde a una cantidad de puntos.
     *
     * @param puntos puntos acumulados
     * @return el nivel
     */
    public static NivelLealtad paraPuntos(int puntos) {
        NivelLealtad resultado = BRONCE;
        for (NivelLealtad nivel : values()) {
            if (puntos >= nivel.puntosMinimos) {
                resultado = nivel;
            }
        }
        return resultado;
    }
}
