package com.thebear.cafeteria.web;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Convierte DTO ({@code record}), listas y mapas en valores que {@link com.thebear.cafeteria.util.Json}
 * sabe escribir. Solo admite records: así es imposible serializar por error una entidad.
 */
final class ConversorJson {

    /** Constructor privado: solo métodos estáticos. */
    private ConversorJson() {
    }

    /**
     * Convierte un valor.
     *
     * @param valor DTO, lista, mapa, texto, número, booleano o {@code null}
     * @return valor apto para JSON
     * @throws IllegalArgumentException si encuentra un objeto que no es record
     */
    static Object convertir(Object valor) {
        if (valor == null || valor instanceof String || valor instanceof Number || valor instanceof Boolean) {
            return valor;
        }
        if (valor instanceof Map<?, ?> mapa) {
            Map<String, Object> salida = new LinkedHashMap<>();
            mapa.forEach((k, v) -> salida.put(String.valueOf(k), convertir(v)));
            return salida;
        }
        if (valor instanceof Collection<?> coleccion) {
            List<Object> salida = new ArrayList<>();
            coleccion.forEach(e -> salida.add(convertir(e)));
            return salida;
        }
        if (valor.getClass().isRecord()) {
            Map<String, Object> salida = new LinkedHashMap<>();
            for (RecordComponent componente : valor.getClass().getRecordComponents()) {
                try {
                    salida.put(componente.getName(), convertir(componente.getAccessor().invoke(valor)));
                } catch (IllegalAccessException | InvocationTargetException e) {
                    throw new IllegalStateException("No se pudo leer " + componente.getName(), e);
                }
            }
            return salida;
        }
        throw new IllegalArgumentException("Solo se serializan DTO (records), no " + valor.getClass().getSimpleName());
    }
}
