package com.thebear.cafeteria.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Configuración de la aplicación, leída de un archivo {@code .properties}.
 *
 * <p>Cada valor puede sobrescribirse con una variable de entorno: {@code puerto} con
 * {@code THEBEAR_PUERTO}, {@code carpeta.datos} con {@code THEBEAR_CARPETA_DATOS}, etc.
 * (mayúsculas, puntos cambiados por guion bajo y prefijo {@code THEBEAR_}).</p>
 *
 * @param host               interfaz de red donde escucha el servidor
 * @param puerto             puerto HTTP
 * @param carpetaDatos       carpeta de los archivos JSON de datos
 * @param minutosSesion      minutos de inactividad antes de cerrar una sesión
 * @param intentosMaximos    intentos fallidos de inicio de sesión antes del bloqueo
 * @param minutosBloqueo     minutos que dura el bloqueo
 * @param iteracionesHash    iteraciones de PBKDF2 para contraseñas
 */
public record Configuracion(String host, int puerto, Path carpetaDatos, int minutosSesion, int intentosMaximos,
                            int minutosBloqueo, int iteracionesHash) {

    /** Versión de la aplicación (se actualiza en cada liberación). */
    public static final String VERSION = "1.0.0";

    /**
     * Valida los valores.
     *
     * @param host               interfaz de red donde escucha el servidor
     * @param puerto             puerto HTTP
     * @param carpetaDatos       carpeta de los archivos JSON de datos
     * @param minutosSesion      minutos de inactividad antes de cerrar una sesión
     * @param intentosMaximos    intentos fallidos de inicio de sesión antes del bloqueo
     * @param minutosBloqueo     minutos que dura el bloqueo
     * @param iteracionesHash    iteraciones de PBKDF2 para contraseñas
     * @throws IllegalArgumentException si algún valor está fuera de rango
     */
    public Configuracion {
        if (puerto < 0 || puerto > 65_535) {
            throw new IllegalArgumentException("Puerto fuera de rango: " + puerto);
        }
        if (minutosSesion < 1 || intentosMaximos < 1 || minutosBloqueo < 1) {
            throw new IllegalArgumentException("Los minutos de sesión, intentos y minutos de bloqueo deben ser positivos");
        }
        if (iteracionesHash < 1_000) {
            throw new IllegalArgumentException("Se requieren al menos 1000 iteraciones de hash");
        }
    }

    /**
     * Configuración por defecto (la misma que {@code config/aplicacion.properties.ejemplo}).
     *
     * @return configuración por defecto
     */
    public static Configuracion porDefecto() {
        return new Configuracion("127.0.0.1", 8080, Path.of("datos"), 30, 5, 5, 310_000);
    }

    /**
     * Lee la configuración de un archivo; si no existe, usa los valores por defecto. Después
     * aplica las variables de entorno.
     *
     * @param archivo ruta del archivo {@code .properties}
     * @return la configuración
     * @throws IOException si el archivo existe pero no se puede leer
     */
    public static Configuracion cargar(Path archivo) throws IOException {
        Properties propiedades = new Properties();
        try (InputStream base = Configuracion.class.getResourceAsStream("/aplicacion.properties")) {
            if (base != null) {
                propiedades.load(new java.io.InputStreamReader(base, StandardCharsets.UTF_8));
            }
        }
        if (archivo != null && Files.exists(archivo)) {
            try (Reader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
                propiedades.load(lector);
            }
        }
        Configuracion d = porDefecto();
        return new Configuracion(
                valor(propiedades, "host", d.host()),
                Integer.parseInt(valor(propiedades, "puerto", String.valueOf(d.puerto()))),
                Path.of(valor(propiedades, "carpeta.datos", d.carpetaDatos().toString())),
                Integer.parseInt(valor(propiedades, "sesion.minutos", String.valueOf(d.minutosSesion()))),
                Integer.parseInt(valor(propiedades, "acceso.intentos.maximos", String.valueOf(d.intentosMaximos()))),
                Integer.parseInt(valor(propiedades, "acceso.minutos.bloqueo", String.valueOf(d.minutosBloqueo()))),
                Integer.parseInt(valor(propiedades, "hash.iteraciones", String.valueOf(d.iteracionesHash()))));
    }

    /**
     * Copia de esta configuración con otra carpeta de datos y puerto (útil en pruebas).
     *
     * @param carpeta carpeta de datos
     * @param nuevoPuerto puerto (0 = cualquiera libre)
     * @return la nueva configuración
     */
    public Configuracion conDatosYPuerto(Path carpeta, int nuevoPuerto) {
        return new Configuracion(host, nuevoPuerto, carpeta, minutosSesion, intentosMaximos, minutosBloqueo,
                iteracionesHash);
    }

    /**
     * Busca un valor: primero la variable de entorno, luego el archivo, luego el valor por defecto.
     *
     * @param propiedades valores del archivo
     * @param clave       clave, por ejemplo "carpeta.datos"
     * @param porDefecto  valor por defecto
     * @return el valor
     */
    private static String valor(Properties propiedades, String clave, String porDefecto) {
        String variable = System.getenv("THEBEAR_" + clave.toUpperCase().replace('.', '_'));
        if (variable != null && !variable.isBlank()) {
            return variable.trim();
        }
        return propiedades.getProperty(clave, porDefecto).trim();
    }
}
