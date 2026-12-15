package com.thebear.cafeteria.util;

import org.junit.Test;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas unitarias del lector/escritor JSON.
 */
public class JsonTest {

    /** Crea la prueba. */
    public JsonTest() {
    }

    /** Lee objetos, arreglos, números, booleanos y null. */
    @Test
    public void leeTodosLosTipos() {
        Map<String, Object> m = Json.leerObjeto("{\"a\": 1, \"b\": 2.5, \"c\": [true, false, null], \"d\": \"té\"}");
        assertEquals(1L, m.get("a"));
        assertEquals(2.5, m.get("b"));
        assertEquals(Arrays.asList(true, false, null), m.get("c"));
        assertEquals("té", m.get("d"));
    }

    /** Escribir y volver a leer da lo mismo (ida y vuelta). */
    @Test
    public void idaYVuelta() {
        Map<String, Object> original = new LinkedHashMap<>();
        original.put("texto", "comillas \" barra \\ salto\n y unicode ñ");
        original.put("lista", List.of(1L, 2L, 3L));
        original.put("nulo", null);
        assertEquals(original, Json.leerObjeto(Json.escribir(original)));
        assertEquals(original, Json.leerObjeto(Json.escribirLegible(original)));
    }

    /** Escapa los signos de etiqueta HTML para evitar inyecciones al incrustar JSON. */
    @Test
    public void escapaSignosHtml() {
        String json = Json.escribir(Map.of("x", "<script>"));
        assertTrue(json.contains("\\u003cscript\\u003e"));
        assertEquals("<script>", Json.leerObjeto(json).get("x"));
    }

    /** Rechaza JSON mal formado con un mensaje claro. */
    @Test
    public void rechazaJsonInvalido() {
        for (String malo : List.of("", "{", "{\"a\":}", "[1,]", "{\"a\":1} extra", "{'a':1}", "\"sin cerrar", "tru")) {
            assertThrows(malo, IllegalArgumentException.class, () -> Json.leer(malo));
        }
        assertNull(Json.leer("null"));
    }

    /** Limita la profundidad para evitar desbordes con entradas maliciosas. */
    @Test
    public void limitaLaProfundidad() {
        String profundo = "[".repeat(Json.PROFUNDIDAD_MAXIMA + 5) + "]".repeat(Json.PROFUNDIDAD_MAXIMA + 5);
        assertThrows(IllegalArgumentException.class, () -> Json.leer(profundo));
    }
}
