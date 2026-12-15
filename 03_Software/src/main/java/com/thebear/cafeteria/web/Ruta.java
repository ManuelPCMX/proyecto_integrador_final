package com.thebear.cafeteria.web;

import com.thebear.cafeteria.dominio.personal.Rol;

import java.util.regex.Pattern;

/**
 * Una ruta de la API.
 *
 * @param metodo      método HTTP
 * @param patron      expresión regular de la ruta (los grupos son variables)
 * @param rolMinimo   rol mínimo requerido, o {@code null} si es pública
 * @param manejador   lógica de la ruta
 */
public record Ruta(String metodo, Pattern patron, Rol rolMinimo, Manejador manejador) {

    /**
     * Lógica de una ruta.
     */
    @FunctionalInterface
    public interface Manejador {

        /**
         * Atiende la petición.
         *
         * @param peticion petición
         * @param contexto sesión y utilidades
         * @return respuesta
         */
        Respuesta atender(Peticion peticion, ContextoPeticion contexto);
    }
}
