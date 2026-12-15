package com.thebear.cafeteria.persistencia;

import com.thebear.cafeteria.dominio.menu.Categoria;
import com.thebear.cafeteria.dominio.menu.Menu;
import com.thebear.cafeteria.dominio.menu.Producto;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Lee el menú de {@code menu.json}.
 */
public final class RepositorioMenu {

    /** Archivo del menú. */
    public static final String ARCHIVO = "menu.json";

    /** Almacén. */
    private final AlmacenJson almacen;

    /**
     * Crea el repositorio.
     *
     * @param almacen almacén JSON
     */
    public RepositorioMenu(AlmacenJson almacen) {
        this.almacen = Objects.requireNonNull(almacen, "Falta el almacén");
    }

    /**
     * Carga el menú.
     *
     * @return el menú
     */
    public Menu cargar() {
        List<Producto> productos = new ArrayList<>();
        for (Object elemento : almacen.leerArreglo(ARCHIVO)) {
            Map<?, ?> m = (Map<?, ?>) elemento;
            productos.add(new Producto(Campos.texto(m, "id"), Campos.texto(m, "nombre"),
                    Categoria.valueOf(Campos.texto(m, "categoria")), Campos.numero(m, "precioCentavos"),
                    Campos.booleano(m, "disponible")));
        }
        return new Menu(productos);
    }
}
