package com.thebear.cafeteria.persistencia;

import java.util.List;
import java.util.Map;

/**
 * Lectura tipada de campos de un mapa JSON, con mensajes claros si falta algo.
 */
final class Campos {

    /** Constructor privado: solo métodos estáticos. */
    private Campos() {
    }

    /**
     * Lee un texto obligatorio.
     *
     * @param mapa  objeto JSON
     * @param clave campo
     * @return el texto
     */
    static String texto(Map<?, ?> mapa, String clave) {
        Object valor = mapa.get(clave);
        if (!(valor instanceof String texto)) {
            throw new IllegalStateException("Falta el campo de texto '" + clave + "'");
        }
        return texto;
    }

    /**
     * Lee un texto opcional.
     *
     * @param mapa  objeto JSON
     * @param clave campo
     * @return el texto o {@code null}
     */
    static String textoOpcional(Map<?, ?> mapa, String clave) {
        Object valor = mapa.get(clave);
        return valor instanceof String texto ? texto : null;
    }

    /**
     * Lee un número entero obligatorio.
     *
     * @param mapa  objeto JSON
     * @param clave campo
     * @return el número
     */
    static long numero(Map<?, ?> mapa, String clave) {
        Object valor = mapa.get(clave);
        if (!(valor instanceof Number numero)) {
            throw new IllegalStateException("Falta el campo numérico '" + clave + "'");
        }
        return numero.longValue();
    }

    /**
     * Lee un booleano.
     *
     * @param mapa  objeto JSON
     * @param clave campo
     * @return el valor ({@code false} si falta)
     */
    static boolean booleano(Map<?, ?> mapa, String clave) {
        return Boolean.TRUE.equals(mapa.get(clave));
    }

    /**
     * Lee una lista.
     *
     * @param mapa  objeto JSON
     * @param clave campo
     * @return la lista (vacía si falta)
     */
    static List<?> lista(Map<?, ?> mapa, String clave) {
        Object valor = mapa.get(clave);
        return valor instanceof List<?> lista ? lista : List.of();
    }
}
