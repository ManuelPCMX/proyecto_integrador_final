package com.thebear.cafeteria.apoyo;

import com.thebear.cafeteria.dominio.clientes.ServicioContrasenas;
import com.thebear.cafeteria.persistencia.AlmacenJson;
import com.thebear.cafeteria.persistencia.RepositorioEmpleados;
import com.thebear.cafeteria.dominio.clientes.ClienteLealtad;
import com.thebear.cafeteria.dominio.menu.Categoria;
import com.thebear.cafeteria.dominio.menu.Menu;
import com.thebear.cafeteria.dominio.menu.Producto;
import com.thebear.cafeteria.dominio.pedidos.ConstructorPedido;
import com.thebear.cafeteria.dominio.pedidos.Pedido;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

/**
 * Datos ficticios compartidos por las pruebas.
 */
public final class Datos {

    /** Instante fijo de las pruebas: 15/12/2026 16:00 UTC (10:00 en Ciudad de México). */
    public static final Instant AHORA = Instant.parse("2026-12-15T16:00:00Z");

    /** Constructor privado. */
    private Datos() {
    }

    /**
     * Menú de prueba.
     *
     * @return menú con 3 bebidas (una no disponible) y 2 alimentos
     */
    public static Menu menu() {
        return new Menu(List.of(
                new Producto("B-01", "Espresso", Categoria.BEBIDA, 4_500, true),
                new Producto("B-03", "Latte de la casa", Categoria.BEBIDA, 6_800, true),
                new Producto("B-08", "Mocha", Categoria.BEBIDA, 7_500, false),
                new Producto("A-01", "Croissant de mantequilla", Categoria.ALIMENTO, 4_500, true),
                new Producto("A-02", "Sándwich mediterráneo", Categoria.ALIMENTO, 11_500, true)));
    }

    /**
     * Cliente con los puntos indicados.
     *
     * @param puntos puntos
     * @return el cliente
     */
    public static ClienteLealtad cliente(int puntos) {
        return new ClienteLealtad("C-0001", "Laura Gómez", "laura@correo.mx", "5512345678", "pbkdf2$1000$x$y", puntos);
    }

    /**
     * Pedido simple de un latte, sin cliente.
     *
     * @param id id del pedido
     * @return el pedido en estado RECIBIDO
     */
    public static Pedido pedidoLatte(String id) {
        return new ConstructorPedido(menu(), id, AHORA).agregar("B-03", 1, List.of()).construir();
    }

    /** Contraseña de prueba del barista; se genera en cada ejecución (no es una credencial real). */
    public static final String CLAVE_BARISTA = "Prueba" + Long.toString(System.nanoTime(), 36) + "b1";

    /** Contraseña de prueba de la gerente; se genera en cada ejecución. */
    public static final String CLAVE_GERENTE = "Prueba" + Long.toString(System.nanoTime() + 7, 36) + "g2";

    /**
     * Crea la carpeta de datos desde la semilla (que no trae contraseñas) y asigna las de prueba.
     *
     * @param carpetaDatos carpeta de datos
     */
    public static void asignarContrasenas(Path carpetaDatos) {
        RepositorioEmpleados repo = new RepositorioEmpleados(new AlmacenJson(carpetaDatos));
        ServicioContrasenas s = new ServicioContrasenas(1_000);
        repo.cambiarHash("ana.barista", s.calcularHash(CLAVE_BARISTA));
        repo.cambiarHash("marta.gerente", s.calcularHash(CLAVE_GERENTE));
    }
}
