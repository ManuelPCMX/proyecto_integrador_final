package com.thebear.cafeteria.dominio;

/**
 * El usuario no tiene permiso para la operación. La API responde {@code 403 Forbidden}.
 */
public final class AccesoDenegadoException extends RuntimeException {

    /** Versión de serialización. */
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción.
     *
     * @param mensaje explicación para el usuario
     */
    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
