package com.thebear.cafeteria.web.seguridad;

/**
 * No hay sesión válida, o las credenciales son incorrectas. La API responde {@code 401}.
 */
public final class NoAutenticadoException extends RuntimeException {

    /** Versión de serialización. */
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción.
     *
     * @param mensaje mensaje para el usuario
     */
    public NoAutenticadoException(String mensaje) {
        super(mensaje);
    }
}
