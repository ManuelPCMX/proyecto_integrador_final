package com.thebear.cafeteria.aplicacion.dto;

/**
 * Datos de entrada para registrar un cliente de lealtad.
 *
 * @param nombre     nombre completo
 * @param correo     correo
 * @param telefono   teléfono
 * @param contrasena contraseña para la app de lealtad (se guarda solo su hash)
 */
public record SolicitudCliente(String nombre, String correo, String telefono, String contrasena) {

    /**
     * Texto seguro: no muestra la contraseña.
     *
     * @return representación sin la contraseña
     */
    @Override
    public String toString() {
        return "SolicitudCliente[" + nombre + "]";
    }
}
