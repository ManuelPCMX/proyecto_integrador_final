package com.thebear.cafeteria.web.seguridad;

/**
 * Demasiados intentos fallidos de inicio de sesión. La API responde {@code 429}.
 */
public final class CuentaBloqueadaException extends RuntimeException {

    /** Versión de serialización. */
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción.
     *
     * @param mensaje mensaje para el usuario
     */
    public CuentaBloqueadaException(String mensaje) {
        super(mensaje);
    }
}
