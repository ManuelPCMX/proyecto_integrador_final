package com.thebear.cafeteria.web;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Servidor HTTP de la aplicación, basado en el servidor que incluye el JDK
 * ({@code com.sun.net.httpserver}): sin dependencias externas.
 */
public final class ServidorWeb {

    /** Servidor HTTP. */
    private final HttpServer servidor;

    /** Hilos que atienden las peticiones. */
    private final ExecutorService hilos;

    /**
     * Crea el servidor (sin arrancarlo).
     *
     * @param host     interfaz, por ejemplo "127.0.0.1"
     * @param puerto   puerto (0 = uno libre)
     * @param api      manejador de la API
     * @param estaticos manejador de la interfaz web
     */
    public ServidorWeb(String host, int puerto, ManejadorApi api, ManejadorEstaticos estaticos) {
        try {
            this.servidor = HttpServer.create(new InetSocketAddress(host, puerto), 50);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo abrir el puerto " + puerto + " (¿está ocupado?)", e);
        }
        this.servidor.createContext("/api/", api);
        this.servidor.createContext("/", estaticos);
        this.hilos = Executors.newFixedThreadPool(8);
        this.servidor.setExecutor(hilos);
    }

    /** Arranca el servidor. */
    public void arrancar() {
        servidor.start();
    }

    /** Detiene el servidor y libera el puerto. */
    public void detener() {
        servidor.stop(0);
        hilos.shutdownNow();
    }

    /**
     * Puerto real en que escucha.
     *
     * @return el puerto
     */
    public int puerto() {
        return servidor.getAddress().getPort();
    }
}
