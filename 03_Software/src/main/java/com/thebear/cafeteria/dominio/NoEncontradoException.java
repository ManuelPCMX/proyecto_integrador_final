package com.thebear.cafeteria.dominio;

/**
 * El recurso solicitado no existe. La API responde {@code 404 Not Found}.
 */
public final class NoEncontradoException extends RuntimeException {

    /** Versión de serialización. */
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción.
     *
     * @param mensaje explicación para el usuario
     */
    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
