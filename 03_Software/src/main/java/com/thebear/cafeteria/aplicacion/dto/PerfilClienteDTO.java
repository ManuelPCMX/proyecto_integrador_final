package com.thebear.cafeteria.aplicacion.dto;

/**
 * DTO del perfil de un cliente de lealtad. <b>No</b> incluye teléfono ni hash de la contraseña;
 * el correo va enmascarado.
 *
 * @param id                identificador
 * @param nombre            nombre
 * @param correo            correo enmascarado, por ejemplo "a***@correo.mx"
 * @param nivel             "BRONCE", "PLATA" u "ORO"
 * @param puntos            puntos acumulados
 * @param descuento         descuento del nivel, por ejemplo "10 %"
 * @param faltanSiguiente   puntos que faltan para el siguiente nivel (0 si ya es Oro)
 */
public record PerfilClienteDTO(String id, String nombre, String correo, String nivel, int puntos, String descuento,
                               int faltanSiguiente) {
}
