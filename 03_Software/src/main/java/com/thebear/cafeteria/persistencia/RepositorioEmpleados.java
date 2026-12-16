package com.thebear.cafeteria.persistencia;

import com.thebear.cafeteria.dominio.personal.Empleado;
import com.thebear.cafeteria.dominio.personal.Rol;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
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
     * Reemplaza el hash de la contraseña de un empleado y guarda el archivo.
     *
     * @param usuario    usuario
     * @param nuevoHash  hash nuevo (formato de {@code ServicioContrasenas})
     * @return {@code true} si el usuario existía
     */
    public boolean cambiarHash(String usuario, String nuevoHash) {
        List<Map<String, Object>> datos = new ArrayList<>();
        boolean encontrado = false;
        for (Object elemento : almacen.leerArreglo(ARCHIVO)) {
            Map<String, Object> m = new LinkedHashMap<>();
            ((Map<?, ?>) elemento).forEach((k, v) -> m.put(String.valueOf(k), v));
            if (usuario.equals(m.get("usuario"))) {
                m.put("hashContrasena", nuevoHash);
                encontrado = true;
            }
            datos.add(m);
        }
        if (encontrado) {
            almacen.guardarArreglo(ARCHIVO, datos);
        }
        return encontrado;
    }

    /**
     * Usuarios que todavía no tienen contraseña asignada (instalación nueva).
     *
     * @return usuarios sin contraseña, en el orden del archivo
     */
    public List<String> sinContrasena() {
        List<String> usuarios = new ArrayList<>();
        for (Object elemento : almacen.leerArreglo(ARCHIVO)) {
            Map<?, ?> m = (Map<?, ?>) elemento;
            if (Campos.texto(m, "hashContrasena").isBlank()) {
                usuarios.add(Campos.texto(m, "usuario"));
            }
        }
        return usuarios;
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
