package com.thebear.cafeteria.web.seguridad;

import com.thebear.cafeteria.dominio.personal.Empleado;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sesiones del personal en memoria. Cada sesión se identifica con un token aleatorio de 256
 * bits y expira tras un tiempo de inactividad (RNF-04).
 */
public final class Sesiones {

    /** Generador aleatorio criptográfico. */
    private static final SecureRandom ALEATORIO = new SecureRandom();

    /** Datos de una sesión. */
    private record Sesion(Empleado empleado, Instant ultimoAcceso) {
    }

    /** Sesiones por token. */
    private final Map<String, Sesion> sesiones = new ConcurrentHashMap<>();

    /** Tiempo de inactividad permitido. */
    private final Duration inactividad;

    /** Reloj. */
    private final Clock reloj;

    /**
     * Crea el almacén de sesiones.
     *
     * @param inactividad tiempo de inactividad antes de expirar
     * @param reloj       reloj
     */
    public Sesiones(Duration inactividad, Clock reloj) {
        this.inactividad = Objects.requireNonNull(inactividad);
        this.reloj = Objects.requireNonNull(reloj);
    }

    /**
     * Abre una sesión.
     *
     * @param empleado empleado autenticado
     * @return token de la sesión
     */
    public String abrir(Empleado empleado) {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sesiones.put(token, new Sesion(empleado, Instant.now(reloj)));
        return token;
    }

    /**
     * Busca la sesión de un token y renueva su último acceso.
     *
     * @param token token, puede ser {@code null}
     * @return el empleado, o vacío si no hay sesión o expiró
     */
    public Optional<Empleado> buscar(String token) {
        if (token == null) {
            return Optional.empty();
        }
        Sesion sesion = sesiones.get(token);
        if (sesion == null) {
            return Optional.empty();
        }
        Instant ahora = Instant.now(reloj);
        if (Duration.between(sesion.ultimoAcceso(), ahora).compareTo(inactividad) > 0) {
            sesiones.remove(token);
            return Optional.empty();
        }
        sesiones.put(token, new Sesion(sesion.empleado(), ahora));
        return Optional.of(sesion.empleado());
    }

    /**
     * Cierra una sesión.
     *
     * @param token token
     */
    public void cerrar(String token) {
        if (token != null) {
            sesiones.remove(token);
        }
    }

    /**
     * Minutos de inactividad permitidos.
     *
     * @return duración
     */
    public Duration inactividad() {
        return inactividad;
    }
}
