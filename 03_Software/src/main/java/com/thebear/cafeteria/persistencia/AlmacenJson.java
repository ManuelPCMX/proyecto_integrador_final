package com.thebear.cafeteria.persistencia;

import com.thebear.cafeteria.util.Json;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;

/**
 * Almacén de archivos JSON en una carpeta de datos.
 *
 * <p><b>Escritura atómica</b>: escribe en un archivo temporal y luego lo mueve sobre el original,
 * así un corte a mitad de la escritura no deja un archivo dañado. Si un archivo no existe, lo
 * crea a partir de la <b>semilla</b> incluida en la aplicación ({@code /semilla/*.json}).</p>
 */
public final class AlmacenJson {

    /** Carpeta de datos. */
    private final Path carpeta;

    /**
     * Crea el almacén.
     *
     * @param carpeta carpeta de datos (se crea si no existe)
     */
    public AlmacenJson(Path carpeta) {
        this.carpeta = Objects.requireNonNull(carpeta, "Falta la carpeta de datos");
    }

    /**
     * Carpeta de datos.
     *
     * @return la ruta
     */
    public Path carpeta() {
        return carpeta;
    }

    /**
     * Lee un archivo que contiene un arreglo JSON.
     *
     * @param nombre nombre del archivo, por ejemplo "pedidos.json"
     * @return los elementos del arreglo
     * @throws UncheckedIOException si no se puede leer
     * @throws IllegalStateException si el contenido no es un arreglo JSON válido
     */
    public synchronized List<Object> leerArreglo(String nombre) {
        Path archivo = carpeta.resolve(nombre);
        try {
            if (!Files.exists(archivo)) {
                crearDesdeSemilla(nombre);
            }
            Object valor = Json.leer(Files.readString(archivo, StandardCharsets.UTF_8));
            if (!(valor instanceof List<?> lista)) {
                throw new IllegalStateException(nombre + " debe contener un arreglo JSON");
            }
            return List.copyOf(lista.stream().map(o -> (Object) o).toList());
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + archivo, e);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("El archivo " + archivo + " está dañado: " + e.getMessage(), e);
        }
    }

    /**
     * Guarda un arreglo JSON de forma atómica.
     *
     * @param nombre    nombre del archivo
     * @param elementos elementos (mapas, listas, textos o números)
     * @throws UncheckedIOException si no se puede escribir
     */
    public synchronized void guardarArreglo(String nombre, List<?> elementos) {
        Path archivo = carpeta.resolve(nombre);
        try {
            Files.createDirectories(carpeta);
            Path temporal = Files.createTempFile(carpeta, nombre, ".tmp");
            Files.writeString(temporal, Json.escribirLegible(elementos), StandardCharsets.UTF_8);
            try {
                Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar " + archivo, e);
        }
    }

    /**
     * Copia la semilla de un archivo a la carpeta de datos; si no hay semilla, crea un arreglo vacío.
     *
     * @param nombre nombre del archivo
     * @throws IOException si no se puede escribir
     */
    private void crearDesdeSemilla(String nombre) throws IOException {
        Files.createDirectories(carpeta);
        try (InputStream semilla = AlmacenJson.class.getResourceAsStream("/semilla/" + nombre)) {
            if (semilla != null) {
                Files.copy(semilla, carpeta.resolve(nombre));
            } else {
                Files.writeString(carpeta.resolve(nombre), "[]\n", StandardCharsets.UTF_8);
            }
        }
    }
}
