package com.thebear.cafeteria.persistencia;

import com.thebear.cafeteria.dominio.clientes.ClienteLealtad;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Guarda y recupera clientes de lealtad en {@code clientes.json}.
 */
public final class RepositorioClientes {

    /** Archivo de clientes. */
    public static final String ARCHIVO = "clientes.json";

    /** Almacén. */
    private final AlmacenJson almacen;

    /** Clientes en memoria, por id. */
    private final Map<String, ClienteLealtad> clientes = new LinkedHashMap<>();

    /**
     * Crea el repositorio y carga los clientes guardados.
     *
     * @param almacen almacén JSON
     */
    public RepositorioClientes(AlmacenJson almacen) {
        this.almacen = Objects.requireNonNull(almacen, "Falta el almacén");
        for (Object elemento : almacen.leerArreglo(ARCHIVO)) {
            Map<?, ?> m = (Map<?, ?>) elemento;
            ClienteLealtad cliente = new ClienteLealtad(Campos.texto(m, "id"), Campos.texto(m, "nombre"),
                    Campos.texto(m, "correo"), Campos.texto(m, "telefono"), Campos.texto(m, "hashContrasena"),
                    (int) Campos.numero(m, "puntos"));
            clientes.put(cliente.id(), cliente);
        }
    }

    /**
     * Busca por id.
     *
     * @param id identificador
     * @return el cliente, o vacío
     */
    public synchronized Optional<ClienteLealtad> buscar(String id) {
        return Optional.ofNullable(clientes.get(id));
    }

    /**
     * Busca por correo (sin distinguir mayúsculas).
     *
     * @param correo correo
     * @return el cliente, o vacío
     */
    public synchronized Optional<ClienteLealtad> buscarPorCorreo(String correo) {
        return clientes.values().stream().filter(c -> c.correo().equalsIgnoreCase(correo)).findFirst();
    }

    /**
     * Siguiente id libre.
     *
     * @return por ejemplo "C-0004"
     */
    public synchronized String siguienteId() {
        int mayor = clientes.keySet().stream().mapToInt(id -> Integer.parseInt(id.substring(2))).max().orElse(0);
        return String.format("C-%04d", mayor + 1);
    }

    /**
     * Guarda (inserta o actualiza) un cliente y escribe el archivo.
     *
     * @param cliente cliente
     */
    public synchronized void guardar(ClienteLealtad cliente) {
        clientes.put(cliente.id(), cliente);
        List<Map<String, Object>> datos = new ArrayList<>();
        for (ClienteLealtad c : clientes.values()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.id());
            m.put("nombre", c.nombre());
            m.put("correo", c.correo());
            m.put("telefono", c.telefono());
            m.put("hashContrasena", c.hashContrasena());
            m.put("puntos", c.puntos());
            datos.add(m);
        }
        almacen.guardarArreglo(ARCHIVO, datos);
    }

    /**
     * Cantidad de clientes.
     *
     * @return número de clientes
     */
    public synchronized int contar() {
        return clientes.size();
    }
}
