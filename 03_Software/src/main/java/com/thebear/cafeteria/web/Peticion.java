package com.thebear.cafeteria.web;

import com.sun.net.httpserver.HttpExchange;
import com.thebear.cafeteria.util.Json;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Datos de una petición HTTP ya leídos y validados.
 *
 * @param metodo     método HTTP
 * @param ruta       ruta sin parámetros
 * @param parametros parámetros de la URL
 * @param cuerpo     cuerpo en texto (vacío si no hay)
 * @param cookies    cookies
 * @param cabeceras  cabeceras (en minúsculas)
 * @param variables  partes variables de la ruta (por ejemplo el id del pedido)
 */
public record Peticion(String metodo, String ruta, Map<String, String> parametros, String cuerpo,
                       Map<String, String> cookies, Map<String, String> cabeceras, List<String> variables) {

    /** Tamaño máximo del cuerpo, en bytes. */
    public static final int CUERPO_MAXIMO = 16 * 1024;

    /**
     * Lee una petición del intercambio HTTP.
     *
     * @param intercambio intercambio HTTP
     * @return la petición
     * @throws IOException si falla la lectura
     * @throws ErrorHttp   413 si el cuerpo es demasiado grande
     */
    public static Peticion leer(HttpExchange intercambio) throws IOException {
        Map<String, String> cabeceras = new LinkedHashMap<>();
        intercambio.getRequestHeaders().forEach((k, v) -> cabeceras.put(k.toLowerCase(), v.isEmpty() ? "" : v.get(0)));
        Map<String, String> cookies = new LinkedHashMap<>();
        String textoCookies = cabeceras.getOrDefault("cookie", "");
        for (String parte : textoCookies.split(";")) {
            int igual = parte.indexOf('=');
            if (igual > 0) {
                cookies.put(parte.substring(0, igual).trim(), parte.substring(igual + 1).trim());
            }
        }
        Map<String, String> parametros = new LinkedHashMap<>();
        String consulta = intercambio.getRequestURI().getRawQuery();
        if (consulta != null) {
            for (String par : consulta.split("&")) {
                int igual = par.indexOf('=');
                if (igual > 0) {
                    parametros.put(URLDecoder.decode(par.substring(0, igual), StandardCharsets.UTF_8),
                            URLDecoder.decode(par.substring(igual + 1), StandardCharsets.UTF_8));
                }
            }
        }
        String cuerpo = leerCuerpo(intercambio.getRequestBody());
        return new Peticion(intercambio.getRequestMethod(), intercambio.getRequestURI().getPath(), parametros, cuerpo,
                cookies, cabeceras, List.of());
    }

    /**
     * Lee el cuerpo con límite de tamaño.
     *
     * @param entrada flujo del cuerpo
     * @return el texto
     * @throws IOException si falla la lectura
     */
    private static String leerCuerpo(InputStream entrada) throws IOException {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        byte[] bufer = new byte[4096];
        int leidos;
        while ((leidos = entrada.read(bufer)) != -1) {
            salida.write(bufer, 0, leidos);
            if (salida.size() > CUERPO_MAXIMO) {
                throw new ErrorHttp(413, "La petición es demasiado grande (máximo 16 KB)");
            }
        }
        return salida.toString(StandardCharsets.UTF_8);
    }

    /**
     * Copia con las variables de la ruta.
     *
     * @param valores variables
     * @return la nueva petición
     */
    public Peticion conVariables(List<String> valores) {
        return new Peticion(metodo, ruta, parametros, cuerpo, cookies, cabeceras, List.copyOf(valores));
    }

    /**
     * Cuerpo como objeto JSON.
     *
     * @return el objeto
     * @throws com.thebear.cafeteria.dominio.DatosInvalidosException si no es un objeto JSON válido
     */
    public Map<String, Object> json() {
        try {
            return Json.leerObjeto(cuerpo.isBlank() ? "{}" : cuerpo);
        } catch (IllegalArgumentException e) {
            throw new com.thebear.cafeteria.dominio.DatosInvalidosException("El cuerpo de la petición no es JSON válido");
        }
    }

    /**
     * Valor de una cookie.
     *
     * @param nombre nombre
     * @return el valor, o vacío
     */
    public Optional<String> cookie(String nombre) {
        return Optional.ofNullable(cookies.get(nombre));
    }
}
