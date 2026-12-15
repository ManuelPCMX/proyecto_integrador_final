package com.thebear.cafeteria.dominio;

/**
 * La operación es válida en formato, pero una regla del negocio la impide en el estado actual
 * (por ejemplo, cancelar un pedido ya entregado). La API responde {@code 409 Conflict}.
 */
public final class ReglaNegocioException extends RuntimeException {

    /** Versión de serialización. */
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción.
     *
     * @param mensaje explicación para el usuario
     */
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
