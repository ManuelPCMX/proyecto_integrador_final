package com.thebear.cafeteria.dominio.personal;

import java.util.Objects;

/**
 * Empleado que usa el sistema.
 *
 * @param usuario        nombre de usuario para iniciar sesión
 * @param nombre         nombre para mostrar
 * @param rol            rol
 * @param hashContrasena hash de la contraseña (nunca sale por la API)
 */
public record Empleado(String usuario, String nombre, Rol rol, String hashContrasena) {

    /**
     * Valida los datos.
     *
     * @param usuario        nombre de usuario para iniciar sesión
     * @param nombre         nombre para mostrar
     * @param rol            rol
     * @param hashContrasena hash de la contraseña (nunca sale por la API)
     * @throws NullPointerException si falta algún dato
     */
    public Empleado {
        Objects.requireNonNull(usuario, "Falta el usuario");
        Objects.requireNonNull(nombre, "Falta el nombre");
        Objects.requireNonNull(rol, "Falta el rol");
        Objects.requireNonNull(hashContrasena, "Falta el hash");
    }

    /**
     * Texto seguro (sin el hash).
     *
     * @return por ejemplo "Ana Torres (BARISTA)"
     */
    @Override
    public String toString() {
        return nombre + " (" + rol + ")";
    }
}
