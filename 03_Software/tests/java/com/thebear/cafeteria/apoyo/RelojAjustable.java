package com.thebear.cafeteria.apoyo;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

/**
 * Reloj de prueba que se puede adelantar a voluntad (para probar expiraciones y bloqueos sin esperar).
 */
public final class RelojAjustable extends Clock {

    /** Instante actual. */
    private Instant ahora;

    /** Zona horaria. */
    private final ZoneId zona;

    /**
     * Crea el reloj.
     *
     * @param inicio instante inicial
     * @param zona   zona horaria
     */
    public RelojAjustable(Instant inicio, ZoneId zona) {
        this.ahora = inicio;
        this.zona = zona;
    }

    /**
     * Adelanta el reloj.
     *
     * @param duracion cuánto adelantar
     */
    public synchronized void adelantar(Duration duracion) {
        ahora = ahora.plus(duracion);
    }

    /** {@inheritDoc} */
    @Override
    public ZoneId getZone() {
        return zona;
    }

    /** {@inheritDoc} */
    @Override
    public Clock withZone(ZoneId nuevaZona) {
        return new RelojAjustable(ahora, nuevaZona);
    }

    /** {@inheritDoc} */
    @Override
    public synchronized Instant instant() {
        return ahora;
    }
}
