package com.thebear.cafeteria.web;

import com.thebear.cafeteria.dominio.personal.Empleado;

import java.util.Optional;

/**
 * Información de la sesión disponible para un manejador.
 *
 * @param empleado empleado con sesión, si hay
 * @param token    token de la sesión, si hay
 */
public record ContextoPeticion(Optional<Empleado> empleado, Optional<String> token) {
}
