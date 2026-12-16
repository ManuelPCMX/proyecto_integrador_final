package com.thebear.cafeteria.persistencia;

import com.thebear.cafeteria.apoyo.Datos;
import com.thebear.cafeteria.dominio.clientes.ClienteLealtad;
import com.thebear.cafeteria.dominio.pedidos.EstadoPedido;
import com.thebear.cafeteria.dominio.pedidos.Pedido;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * RF-12 · Los datos se conservan entre reinicios y los archivos se escriben de forma segura.
 */
public class PersistenciaTest {

    /** Carpeta temporal. */
    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    /** Crea la prueba. */
    public PersistenciaTest() {
    }

    /** Sin archivos, se crean desde la semilla: menú de 12 productos y 3 clientes. */
    @Test
    public void creaDatosDesdeLaSemilla() {
        AlmacenJson almacen = new AlmacenJson(carpeta.getRoot().toPath().resolve("datos"));
        assertEquals(12, new RepositorioMenu(almacen).cargar().productos().size());
        assertEquals(3, new RepositorioClientes(almacen).contar());
        assertTrue(new RepositorioEmpleados(almacen).buscar("marta.gerente").isPresent());
        assertEquals(0, new RepositorioPedidos(almacen).listar().size());
    }

    /** Un pedido guardado se recupera igual tras "reiniciar" (crear otro repositorio). */
    @Test
    public void pedidosSobrevivenAlReinicio() {
        AlmacenJson almacen = new AlmacenJson(carpeta.getRoot().toPath());
        RepositorioPedidos repo = new RepositorioPedidos(almacen);
        Pedido p = Datos.pedidoLatte(repo.siguienteId());
        p.avanzar(Datos.AHORA.plus(Duration.ofMinutes(2)));
        repo.guardar(p);
        Pedido recuperado = new RepositorioPedidos(new AlmacenJson(carpeta.getRoot().toPath())).buscar("P-0001").orElseThrow();
        assertEquals(EstadoPedido.EN_PREPARACION, recuperado.estado());
        assertEquals(p.totalCentavos(), recuperado.totalCentavos());
        assertEquals(p.lineas(), recuperado.lineas());
        assertEquals(p.historial(), recuperado.historial());
        assertEquals("P-0002", new RepositorioPedidos(almacen).siguienteId());
    }

    /** Los clientes se guardan con su hash, y los ids son consecutivos. */
    @Test
    public void clientesSobrevivenAlReinicio() {
        AlmacenJson almacen = new AlmacenJson(carpeta.getRoot().toPath());
        RepositorioClientes repo = new RepositorioClientes(almacen);
        String id = repo.siguienteId();
        assertEquals("C-0004", id);
        repo.guardar(new ClienteLealtad(id, "Luis Pérez", "luis@correo.mx", "5511112222", "pbkdf2$1000$a$b", 25));
        ClienteLealtad c = new RepositorioClientes(new AlmacenJson(carpeta.getRoot().toPath())).buscar(id).orElseThrow();
        assertEquals(25, c.puntos());
        assertEquals("pbkdf2$1000$a$b", c.hashContrasena());
        assertTrue(repo.buscarPorCorreo("LUIS@correo.mx").isPresent());
    }

    /**
     * La escritura no deja archivos temporales, y un archivo dañado se reporta con claridad.
     *
     * @throws IOException si falla el acceso al disco
     */
    @Test
    public void escrituraSeguraYArchivoDanado() throws IOException {
        Path raiz = carpeta.getRoot().toPath();
        RepositorioPedidos repo = new RepositorioPedidos(new AlmacenJson(raiz));
        repo.guardar(Datos.pedidoLatte("P-0001"));
        try (var archivos = Files.list(raiz)) {
            assertFalse(archivos.anyMatch(a -> a.toString().endsWith(".tmp")));
        }
        Files.writeString(raiz.resolve("pedidos.json"), "[{\"id\": ", StandardCharsets.UTF_8);
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> new RepositorioPedidos(new AlmacenJson(raiz)));
        assertTrue(e.getMessage().contains("dañado"));
    }

    /** Cambiar la contraseña de un empleado reemplaza su hash y conserva a los demás. */
    @Test
    public void cambiaLaContrasenaDeUnEmpleado() {
        AlmacenJson almacen = new AlmacenJson(carpeta.getRoot().toPath());
        RepositorioEmpleados repo = new RepositorioEmpleados(almacen);
        com.thebear.cafeteria.dominio.clientes.ServicioContrasenas s = new com.thebear.cafeteria.dominio.clientes.ServicioContrasenas(1_000);
        assertTrue(repo.sinContrasena().contains("ana.barista"));
        assertTrue(repo.cambiarHash("ana.barista", s.calcularHash("NuevaClave2027")));
        assertFalse(repo.sinContrasena().contains("ana.barista"));
        assertTrue(s.verificar("NuevaClave2027", repo.buscar("ana.barista").orElseThrow().hashContrasena()));
        assertFalse(s.verificar("OtraClave2027", repo.buscar("ana.barista").orElseThrow().hashContrasena()));
        assertTrue(repo.buscar("marta.gerente").isPresent());
        assertFalse(repo.cambiarHash("nadie", "x"));
    }
}
