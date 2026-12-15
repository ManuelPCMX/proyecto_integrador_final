package com.thebear.cafeteria.dominio;

import com.thebear.cafeteria.apoyo.Datos;
import com.thebear.cafeteria.apoyo.RelojAjustable;
import com.thebear.cafeteria.dominio.pedidos.ConstructorPedido;
import com.thebear.cafeteria.dominio.pedidos.EstadoPedido;
import com.thebear.cafeteria.dominio.pedidos.Pedido;
import com.thebear.cafeteria.dominio.pedidos.PublicadorPedidos;
import com.thebear.cafeteria.dominio.personal.Empleado;
import com.thebear.cafeteria.dominio.personal.Rol;
import com.thebear.cafeteria.dominio.reportes.GeneradorReportes;
import com.thebear.cafeteria.dominio.reportes.ReporteVentas;
import com.thebear.cafeteria.dominio.reportes.ReportesProtegidos;
import com.thebear.cafeteria.dominio.reportes.ServicioReportes;
import com.thebear.cafeteria.notificaciones.AvisoCorreoSimulado;
import com.thebear.cafeteria.notificaciones.PantallaBarra;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * RF-07 y RF-11 · Patrones Observer (avisos) y Proxy (reportes protegidos).
 */
public class ReportesYObservadoresTest {

    /** Zona de la cafetería. */
    private static final ZoneId ZONA = ZoneId.of("America/Mexico_City");

    /** Gerente de prueba. */
    private static final Empleado GERENTE = new Empleado("g", "Gerente", Rol.GERENTE, "h");

    /** Barista de prueba. */
    private static final Empleado BARISTA = new Empleado("b", "Barista", Rol.BARISTA, "h");

    /** Carpeta temporal. */
    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    /** Crea la prueba. */
    public ReportesYObservadoresTest() {
    }

    /**
     * Avanza un pedido varias veces avisando al publicador.
     *
     * @param p          pedido
     * @param veces      cuántas veces avanzar
     * @param publicador publicador
     */
    private static void avanzar(Pedido p, int veces, PublicadorPedidos publicador) {
        for (int i = 0; i < veces; i++) {
            EstadoPedido anterior = p.estado();
            p.avanzar(Datos.AHORA.plus(Duration.ofMinutes(i + 1)));
            publicador.publicar(p, anterior);
        }
    }

    /** La pantalla de barra solo avisa cuando el pedido pasa a LISTO. */
    @Test
    public void pantallaAvisaSoloAlEstarListo() {
        PantallaBarra pantalla = new PantallaBarra(new RelojAjustable(Datos.AHORA, ZONA));
        PublicadorPedidos publicador = new PublicadorPedidos();
        publicador.suscribir(pantalla);
        Pedido p = Datos.pedidoLatte("P-0007");
        avanzar(p, 1, publicador);
        assertEquals(List.of(), pantalla.avisos());
        avanzar(p, 1, publicador);
        assertEquals(List.of("10:00 · Pedido P-0007 listo para Mostrador"), pantalla.avisos());
    }

    /**
     * El correo simulado se registra para clientes de lealtad, y un observador que falla no
     * impide avisar a los demás.
     *
     * @throws IOException si no se puede leer la bitácora
     */
    @Test
    public void correoSimuladoYTolerancia() throws IOException {
        Path log = carpeta.getRoot().toPath().resolve("correos.log");
        PublicadorPedidos publicador = new PublicadorPedidos();
        List<String> recibidos = new ArrayList<>();
        publicador.suscribir((p, anterior) -> {
            throw new IllegalStateException("Fallo simulado");
        });
        publicador.suscribir(new AvisoCorreoSimulado(log, id -> Optional.of(Datos.cliente(0)),
                new RelojAjustable(Datos.AHORA, ZONA)));
        publicador.suscribir((p, anterior) -> recibidos.add(p.estado().name()));
        Pedido p = new ConstructorPedido(Datos.menu(), "P-0009", Datos.AHORA).paraCliente(Datos.cliente(0))
                .agregar("B-01", 1, List.of()).construir();
        avanzar(p, 2, publicador);
        assertEquals(List.of("EN_PREPARACION", "LISTO"), recibidos);
        String correos = Files.readString(log, StandardCharsets.UTF_8);
        assertTrue(correos.contains("Para: laura@correo.mx | Asunto: Tu pedido P-0009 está listo"));
    }

    /** Proxy: un barista no puede ver el reporte; la gerente sí. */
    @Test
    public void proxyProtegeLosReportes() {
        ServicioReportes reportes = new ReportesProtegidos(new GeneradorReportes(List::of, ZONA));
        assertThrows(AccesoDenegadoException.class, () -> reportes.ventasDelDia(BARISTA, LocalDate.of(2026, 12, 15)));
        assertThrows(AccesoDenegadoException.class, () -> reportes.ventasDelDia(null, LocalDate.of(2026, 12, 15)));
        assertEquals(0, reportes.ventasDelDia(GERENTE, LocalDate.of(2026, 12, 15)).pedidosEntregados());
    }

    /** El reporte suma solo lo entregado del día y ordena los más vendidos. */
    @Test
    public void reporteSumaSoloLoEntregado() {
        PublicadorPedidos sinOyentes = new PublicadorPedidos();
        Pedido a = new ConstructorPedido(Datos.menu(), "P-0001", Datos.AHORA).agregar("B-03", 2, List.of())
                .agregar("A-01", 1, List.of()).construir();
        Pedido b = new ConstructorPedido(Datos.menu(), "P-0002", Datos.AHORA).agregar("B-03", 1, List.of("SHOT_EXTRA"))
                .construir();
        Pedido cancelado = Datos.pedidoLatte("P-0003");
        cancelado.cancelar(Datos.AHORA);
        Pedido enCurso = Datos.pedidoLatte("P-0004");
        Pedido otroDia = new ConstructorPedido(Datos.menu(), "P-0005", Datos.AHORA.minus(Duration.ofDays(1)))
                .agregar("A-02", 1, List.of()).construir();
        avanzar(a, 3, sinOyentes);
        avanzar(b, 3, sinOyentes);
        avanzar(otroDia, 3, sinOyentes);
        ReporteVentas r = new GeneradorReportes(() -> List.of(a, b, cancelado, enCurso, otroDia), ZONA)
                .ventasDelDia(GERENTE, LocalDate.of(2026, 12, 15));
        assertEquals(2, r.pedidosEntregados());
        assertEquals(1, r.pedidosCancelados());
        assertEquals(1, r.pedidosEnCurso());
        assertEquals(18_100 + 8_000, r.ventasCentavos());
        assertEquals(13_050, r.ticketPromedioCentavos());
        assertEquals("Latte de la casa", r.masVendidos().get(0).nombre());
        assertEquals(3, r.masVendidos().get(0).unidades());
    }
}
