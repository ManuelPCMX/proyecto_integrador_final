package com.thebear.cafeteria.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lector y escritor JSON mínimo (RFC 8259), sin dependencias externas.
 *
 * <p>Convierte texto JSON en {@link Map} (objetos, con el orden original), {@link List}
 * (arreglos), {@link String}, {@link Long} o {@link Double} (números), {@link Boolean} y
 * {@code null}; y al revés.</p>
 */
public final class Json {

    /** Profundidad máxima de anidamiento aceptada, para evitar desbordes con entradas maliciosas. */
    public static final int PROFUNDIDAD_MAXIMA = 32;

    /** Texto que se está leyendo. */
    private final String texto;

    /** Posición actual de lectura. */
    private int posicion;

    /**
     * Crea un lector para un texto.
     *
     * @param texto texto JSON
     */
    private Json(String texto) {
        this.texto = texto;
    }

    /**
     * Lee un texto JSON.
     *
     * @param texto texto JSON
     * @return el valor leído
     * @throws IllegalArgumentException si el texto no es JSON válido
     */
    public static Object leer(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("JSON vacío");
        }
        Json lector = new Json(texto);
        lector.saltarEspacios();
        Object valor = lector.valor(0);
        lector.saltarEspacios();
        if (lector.posicion != texto.length()) {
            throw lector.error("Hay texto de más después del JSON");
        }
        return valor;
    }

    /**
     * Lee un texto que debe ser un objeto JSON.
     *
     * @param texto texto JSON
     * @return el objeto como mapa
     * @throws IllegalArgumentException si no es un objeto JSON válido
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> leerObjeto(String texto) {
        Object valor = leer(texto);
        if (!(valor instanceof Map)) {
            throw new IllegalArgumentException("Se esperaba un objeto JSON");
        }
        return (Map<String, Object>) valor;
    }

    /**
     * Escribe un valor como JSON compacto.
     *
     * @param valor mapa, colección, texto, número, booleano o {@code null}
     * @return texto JSON
     */
    public static String escribir(Object valor) {
        StringBuilder salida = new StringBuilder();
        escribir(valor, salida, -1, 0);
        return salida.toString();
    }

    /**
     * Escribe un valor como JSON con sangría (para archivos legibles).
     *
     * @param valor valor a escribir
     * @return texto JSON con sangría de 2 espacios
     */
    public static String escribirLegible(Object valor) {
        StringBuilder salida = new StringBuilder();
        escribir(valor, salida, 2, 0);
        return salida.append('\n').toString();
    }

    // ------------------------------------------------------------------ escritura

    /**
     * Escribe un valor en el búfer.
     *
     * @param valor   valor
     * @param salida  búfer
     * @param sangria espacios por nivel, o -1 para compacto
     * @param nivel   nivel actual
     */
    private static void escribir(Object valor, StringBuilder salida, int sangria, int nivel) {
        if (valor == null) {
            salida.append("null");
        } else if (valor instanceof String texto) {
            comillas(texto, salida);
        } else if (valor instanceof Number || valor instanceof Boolean) {
            salida.append(valor);
        } else if (valor instanceof Map<?, ?> mapa) {
            salida.append('{');
            boolean primero = true;
            for (Map.Entry<?, ?> entrada : mapa.entrySet()) {
                salida.append(primero ? "" : ",");
                salto(salida, sangria, nivel + 1);
                comillas(String.valueOf(entrada.getKey()), salida);
                salida.append(sangria >= 0 ? ": " : ":");
                escribir(entrada.getValue(), salida, sangria, nivel + 1);
                primero = false;
            }
            if (!mapa.isEmpty()) {
                salto(salida, sangria, nivel);
            }
            salida.append('}');
        } else if (valor instanceof Collection<?> coleccion) {
            salida.append('[');
            boolean primero = true;
            for (Object elemento : coleccion) {
                salida.append(primero ? "" : ",");
                salto(salida, sangria, nivel + 1);
                escribir(elemento, salida, sangria, nivel + 1);
                primero = false;
            }
            if (!coleccion.isEmpty()) {
                salto(salida, sangria, nivel);
            }
            salida.append(']');
        } else {
            throw new IllegalArgumentException("Tipo no admitido en JSON: " + valor.getClass().getSimpleName());
        }
    }

    /**
     * Agrega un salto de línea con sangría, si se escribe en modo legible.
     *
     * @param salida  búfer
     * @param sangria espacios por nivel, o -1
     * @param nivel   nivel
     */
    private static void salto(StringBuilder salida, int sangria, int nivel) {
        if (sangria >= 0) {
            salida.append('\n').append(" ".repeat(sangria * nivel));
        }
    }

    /**
     * Escribe un texto entre comillas con los escapes necesarios.
     *
     * @param texto  texto
     * @param salida búfer
     */
    private static void comillas(String texto, StringBuilder salida) {
        salida.append('"');
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            switch (c) {
                case '"' -> salida.append("\\\"");
                case '\\' -> salida.append("\\\\");
                case '\n' -> salida.append("\\n");
                case '\r' -> salida.append("\\r");
                case '\t' -> salida.append("\\t");
                case '<' -> salida.append("\\u003c");
                case '>' -> salida.append("\\u003e");
                default -> {
                    if (c < 0x20) {
                        salida.append(String.format("\\u%04x", (int) c));
                    } else {
                        salida.append(c);
                    }
                }
            }
        }
        salida.append('"');
    }

    // ------------------------------------------------------------------ lectura

    /**
     * Lee un valor.
     *
     * @param profundidad nivel de anidamiento actual
     * @return el valor
     */
    private Object valor(int profundidad) {
        if (profundidad > PROFUNDIDAD_MAXIMA) {
            throw error("Demasiados niveles de anidamiento");
        }
        if (posicion >= texto.length()) {
            throw error("Fin inesperado del JSON");
        }
        char c = texto.charAt(posicion);
        return switch (c) {
            case '{' -> objeto(profundidad);
            case '[' -> arreglo(profundidad);
            case '"' -> cadena();
            case 't' -> literal("true", Boolean.TRUE);
            case 'f' -> literal("false", Boolean.FALSE);
            case 'n' -> literal("null", null);
            default -> {
                if (c == '-' || Character.isDigit(c)) {
                    yield numero();
                }
                throw error("Carácter inesperado '" + c + "'");
            }
        };
    }

    /**
     * Lee un objeto.
     *
     * @param profundidad nivel de anidamiento
     * @return el mapa
     */
    private Map<String, Object> objeto(int profundidad) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        posicion++;
        saltarEspacios();
        if (siguienteEs('}')) {
            posicion++;
            return mapa;
        }
        while (true) {
            saltarEspacios();
            if (!siguienteEs('"')) {
                throw error("Se esperaba el nombre de un campo");
            }
            String clave = cadena();
            saltarEspacios();
            esperar(':');
            saltarEspacios();
            mapa.put(clave, valor(profundidad + 1));
            saltarEspacios();
            if (siguienteEs(',')) {
                posicion++;
            } else {
                esperar('}');
                return mapa;
            }
        }
    }

    /**
     * Lee un arreglo.
     *
     * @param profundidad nivel de anidamiento
     * @return la lista
     */
    private List<Object> arreglo(int profundidad) {
        List<Object> lista = new ArrayList<>();
        posicion++;
        saltarEspacios();
        if (siguienteEs(']')) {
            posicion++;
            return lista;
        }
        while (true) {
            saltarEspacios();
            lista.add(valor(profundidad + 1));
            saltarEspacios();
            if (siguienteEs(',')) {
                posicion++;
            } else {
                esperar(']');
                return lista;
            }
        }
    }

    /**
     * Lee una cadena entre comillas.
     *
     * @return el texto
     */
    private String cadena() {
        esperar('"');
        StringBuilder salida = new StringBuilder();
        while (posicion < texto.length()) {
            char c = texto.charAt(posicion++);
            if (c == '"') {
                return salida.toString();
            }
            if (c == '\\') {
                if (posicion >= texto.length()) {
                    break;
                }
                char escape = texto.charAt(posicion++);
                switch (escape) {
                    case '"', '\\', '/' -> salida.append(escape);
                    case 'b' -> salida.append('\b');
                    case 'f' -> salida.append('\f');
                    case 'n' -> salida.append('\n');
                    case 'r' -> salida.append('\r');
                    case 't' -> salida.append('\t');
                    case 'u' -> {
                        if (posicion + 4 > texto.length()) {
                            throw error("Escape \\u incompleto");
                        }
                        try {
                            salida.append((char) Integer.parseInt(texto.substring(posicion, posicion + 4), 16));
                        } catch (NumberFormatException e) {
                            throw error("Escape \\u no válido");
                        }
                        posicion += 4;
                    }
                    default -> throw error("Escape no válido \\" + escape);
                }
            } else if (c < 0x20) {
                throw error("Carácter de control dentro de una cadena");
            } else {
                salida.append(c);
            }
        }
        throw error("Cadena sin cerrar");
    }

    /**
     * Lee un número.
     *
     * @return {@link Long} si es entero, {@link Double} si tiene decimales o exponente
     */
    private Number numero() {
        int inicio = posicion;
        if (siguienteEs('-')) {
            posicion++;
        }
        boolean decimal = false;
        while (posicion < texto.length()) {
            char c = texto.charAt(posicion);
            if (Character.isDigit(c)) {
                posicion++;
            } else if (c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') {
                decimal = true;
                posicion++;
            } else {
                break;
            }
        }
        String numero = texto.substring(inicio, posicion);
        try {
            return decimal ? (Number) Double.parseDouble(numero) : (Number) Long.parseLong(numero);
        } catch (NumberFormatException e) {
            throw error("Número no válido: " + numero);
        }
    }

    /**
     * Lee un literal fijo.
     *
     * @param palabra literal esperado
     * @param valor   valor que representa
     * @return el valor
     */
    private Object literal(String palabra, Object valor) {
        if (!texto.startsWith(palabra, posicion)) {
            throw error("Valor no reconocido");
        }
        posicion += palabra.length();
        return valor;
    }

    /** Avanza sobre espacios en blanco. */
    private void saltarEspacios() {
        while (posicion < texto.length() && Character.isWhitespace(texto.charAt(posicion))) {
            posicion++;
        }
    }

    /**
     * Indica si el siguiente carácter es el dado.
     *
     * @param c carácter
     * @return {@code true} si coincide
     */
    private boolean siguienteEs(char c) {
        return posicion < texto.length() && texto.charAt(posicion) == c;
    }

    /**
     * Exige un carácter y avanza.
     *
     * @param c carácter esperado
     */
    private void esperar(char c) {
        if (!siguienteEs(c)) {
            throw error("Se esperaba '" + c + "'");
        }
        posicion++;
    }

    /**
     * Crea un error con la posición actual.
     *
     * @param mensaje descripción
     * @return la excepción
     */
    private IllegalArgumentException error(String mensaje) {
        return new IllegalArgumentException("JSON no válido (posición " + posicion + "): " + mensaje);
    }
}
