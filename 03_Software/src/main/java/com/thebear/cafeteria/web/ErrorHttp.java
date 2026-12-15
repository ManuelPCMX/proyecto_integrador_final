package com.thebear.cafeteria.web;

/**
 * Error de protocolo HTTP con su código (405, 413, 415, 403 por CSRF…).
 */
public final class ErrorHttp extends RuntimeException {

    /** Versión de serialización. */
    private static final long serialVersionUID = 1L;

    /** Código HTTP. */
    private final int codigo;

    /**
     * Crea el error.
     *
     * @param codigo  código HTTP
     * @param mensaje mensaje para el usuario
     */
    public ErrorHttp(int codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    /**
     * Código HTTP.
     *
     * @return el código
     */
    public int codigo() {
        return codigo;
    }
}
