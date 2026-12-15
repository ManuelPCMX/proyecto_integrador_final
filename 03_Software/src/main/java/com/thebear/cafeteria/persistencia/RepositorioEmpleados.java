package com.thebear.cafeteria.persistencia;

import com.thebear.cafeteria.dominio.personal.Empleado;
import com.thebear.cafeteria.dominio.personal.Rol;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Lee el personal de {@code empleados.json}.
 */
public final class RepositorioEmpleados {

    /** Archivo del personal. */
    public static final String ARCHIVO = "empleados.json";

    /** Almacén. */
    private final AlmacenJson almacen;

    /**
     * Crea el repositorio.
     *
     * @param almacen almacén JSON
     */
    public RepositorioEmpleados(AlmacenJson almacen) {
        this.almacen = Objects.requireNonNull(almacen, "Falta el almacén");
    }

    /**
     * Busca un empleado por usuario.
     *
     * @param usuario nombre de usuario
     * @return el empleado, o vacío
     */
    public Optional<Empleado> buscar(String usuario) {
        for (Object elemento : almacen.leerArreglo(ARCHIVO)) {
            Map<?, ?> m = (Map<?, ?>) elemento;
            if (Campos.texto(m, "usuario").equals(usuario)) {
                return Optional.of(new Empleado(usuario, Campos.texto(m, "nombre"),
                        Rol.valueOf(Campos.texto(m, "rol")), Campos.texto(m, "hashContrasena")));
            }
        }
        return Optional.empty();
    }
}
