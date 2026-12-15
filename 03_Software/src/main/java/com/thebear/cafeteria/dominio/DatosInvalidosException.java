package com.thebear.cafeteria.dominio;

/**
 * Los datos recibidos no son válidos (formato, rango, campo obligatorio). La API responde
 * {@code 400 Bad Request}.
 */
public final class DatosInvalidosException extends RuntimeException {

    /** Versión de serialización. */
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción.
     *
     * @param mensaje explicación para el usuario
     */
    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}
