package com.thebear.cafeteria.web;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Respuesta de la API: código, cuerpo (objeto que se serializa a JSON) y cabeceras extra.
 *
 * @param codigo    código HTTP
 * @param cuerpo    objeto a serializar (record, mapa, lista) o {@code null} para respuesta vacía
 * @param cabeceras cabeceras adicionales (por ejemplo Set-Cookie)
 */
public record Respuesta(int codigo, Object cuerpo, Map<String, String> cabeceras) {

    /**
     * Respuesta 200 con cuerpo.
     *
     * @param cuerpo cuerpo
     * @return la respuesta
     */
    public static Respuesta ok(Object cuerpo) {
        return new Respuesta(200, cuerpo, Map.of());
    }

    /**
     * Respuesta 201 con cuerpo.
     *
     * @param cuerpo cuerpo
     * @return la respuesta
     */
    public static Respuesta creado(Object cuerpo) {
        return new Respuesta(201, cuerpo, Map.of());
    }

    /**
     * Respuesta 204 sin cuerpo.
     *
     * @return la respuesta
     */
    public static Respuesta sinContenido() {
        return new Respuesta(204, null, Map.of());
    }

    /**
     * Copia con una cabecera extra.
     *
     * @param nombre nombre de la cabecera
     * @param valor  valor
     * @return la nueva respuesta
     */
    public Respuesta conCabecera(String nombre, String valor) {
        Map<String, String> nuevas = new LinkedHashMap<>(cabeceras);
        nuevas.put(nombre, valor);
        return new Respuesta(codigo, cuerpo, nuevas);
    }
}
