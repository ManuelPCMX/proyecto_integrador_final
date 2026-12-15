package com.thebear.cafeteria.integracion;

import com.thebear.cafeteria.SistemaCafeteria;
import com.thebear.cafeteria.apoyo.ClienteHttp;
import com.thebear.cafeteria.config.Configuracion;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.file.Path;
import java.time.Clock;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * RNF-01 y RNF-06 · Rendimiento medible: tiempo de arranque y tiempo de respuesta del menú.
 */
public class RendimientoTest {

    /** Carpeta temporal. */
    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    /** Crea la prueba. */
    public RendimientoTest() {
    }

    /** RNF-06: el sistema arranca en menos de 3 s; RNF-01: el p95 de GET /api/menu es menor a 200 ms. */
    @Test
    public void arranqueYTiempoDeRespuesta() {
        Path datos = carpeta.getRoot().toPath().resolve("datos");
        long inicio = System.nanoTime();
        SistemaCafeteria sistema = new SistemaCafeteria(new Configuracion("127.0.0.1", 0, datos, 30, 5, 5, 1_000),
                Clock.system(ZoneId.of("America/Mexico_City")));
        sistema.arrancar();
        long arranqueMs = (System.nanoTime() - inicio) / 1_000_000;
        try {
            ClienteHttp cliente = new ClienteHttp("http://127.0.0.1:" + sistema.puerto());
            cliente.get("/api/menu");
            List<Long> tiempos = new ArrayList<>();
            for (int i = 0; i < 100; i++) {
                long t = System.nanoTime();
                assertEquals(200, cliente.get("/api/menu").codigo());
                tiempos.add((System.nanoTime() - t) / 1_000_000);
            }
            Collections.sort(tiempos);
            long p95 = tiempos.get(94);
            System.out.println("[RNF] arranque=" + arranqueMs + " ms; GET /api/menu p95=" + p95 + " ms (100 peticiones)");
            assertTrue("Arranque " + arranqueMs + " ms", arranqueMs < 3_000);
            assertTrue("p95 " + p95 + " ms", p95 < 200);
        } finally {
            sistema.detener();
        }
    }
}
