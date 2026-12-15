package com.thebear.cafeteria.web.seguridad;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Bloquea un usuario después de varios intentos fallidos de inicio de sesión, durante un tiempo.
 * Protege contra ataques de fuerza bruta (RNF-03).
 */
public final class LimitadorIntentos {

    /** Intentos fallidos permitidos antes del bloqueo. */
    private final int intentosMaximos;

    /** Duración del bloqueo. */
    private final Duration bloqueo;

    /** Reloj. */
    private final Clock reloj;

    /** Intentos fallidos por usuario. */
    private final Map<String, Integer> fallos = new HashMap<>();

    /** Fin del bloqueo por usuario. */
    private final Map<String, Instant> bloqueadosHasta = new HashMap<>();

    /**
     * Crea el limitador.
     *
     * @param intentosMaximos intentos permitidos
     * @param bloqueo         duración del bloqueo
     * @param reloj           reloj
     */
    public LimitadorIntentos(int intentosMaximos, Duration bloqueo, Clock reloj) {
        this.intentosMaximos = intentosMaximos;
        this.bloqueo = Objects.requireNonNull(bloqueo);
        this.reloj = Objects.requireNonNull(reloj);
    }

    /**
     * Indica si el usuario está bloqueado ahora.
     *
     * @param usuario usuario
     * @return {@code true} si está bloqueado
     */
    public synchronized boolean estaBloqueado(String usuario) {
        Instant hasta = bloqueadosHasta.get(usuario);
        if (hasta == null) {
            return false;
        }
        if (Instant.now(reloj).isBefore(hasta)) {
            return true;
        }
        bloqueadosHasta.remove(usuario);
        fallos.remove(usuario);
        return false;
    }

    /**
     * Registra un intento fallido; al llegar al máximo, bloquea.
     *
     * @param usuario usuario
     */
    public synchronized void registrarFallo(String usuario) {
        int total = fallos.merge(usuario, 1, Integer::sum);
        if (total >= intentosMaximos) {
            bloqueadosHasta.put(usuario, Instant.now(reloj).plus(bloqueo));
        }
    }

    /**
     * Registra un inicio de sesión correcto (reinicia el contador).
     *
     * @param usuario usuario
     */
    public synchronized void registrarExito(String usuario) {
        fallos.remove(usuario);
        bloqueadosHasta.remove(usuario);
    }
}
