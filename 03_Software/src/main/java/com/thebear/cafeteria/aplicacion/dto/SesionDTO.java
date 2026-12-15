package com.thebear.cafeteria.aplicacion.dto;

/**
 * DTO de la sesión iniciada (sin el hash ni el token).
 *
 * @param usuario usuario
 * @param nombre  nombre para mostrar
 * @param rol     "BARISTA" o "GERENTE"
 */
public record SesionDTO(String usuario, String nombre, String rol) {
}
