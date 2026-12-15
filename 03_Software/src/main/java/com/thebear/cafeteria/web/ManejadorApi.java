package com.thebear.cafeteria.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.thebear.cafeteria.dominio.AccesoDenegadoException;
import com.thebear.cafeteria.dominio.DatosInvalidosException;
import com.thebear.cafeteria.dominio.NoEncontradoException;
import com.thebear.cafeteria.dominio.ReglaNegocioException;
import com.thebear.cafeteria.dominio.personal.Empleado;
import com.thebear.cafeteria.dominio.personal.Rol;
import com.thebear.cafeteria.util.Json;
import com.thebear.cafeteria.web.seguridad.CuentaBloqueadaException;
import com.thebear.cafeteria.web.seguridad.NoAutenticadoException;
import com.thebear.cafeteria.web.seguridad.Sesiones;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;

/**
 * Atiende {@code /api/*}: busca la ruta, exige sesión y rol, aplica la protección CSRF,
 * convierte excepciones en códigos HTTP y agrega las cabeceras de seguridad.
 */
public final class ManejadorApi implements HttpHandler {

    /** Bitácora. */
    private static final Logger BITACORA = Logger.getLogger(ManejadorApi.class.getName());

    /** Nombre de la cookie de sesión. */
    public static final String COOKIE_SESION = "thebear_sesion";

    /** Cabecera obligatoria en peticiones que modifican datos (protección CSRF). */
    public static final String CABECERA_CSRF = "x-thebear";

    /** Rutas registradas. */
    private final List<Ruta> rutas;

    /** Sesiones. */
    private final Sesiones sesiones;

    /**
     * Crea el manejador.
     *
     * @param rutas    rutas de la API
     * @param sesiones sesiones
     */
    public ManejadorApi(List<Ruta> rutas, Sesiones sesiones) {
        this.rutas = List.copyOf(rutas);
        this.sesiones = Objects.requireNonNull(sesiones);
    }

    /** {@inheritDoc} */
    @Override
    public void handle(HttpExchange intercambio) throws IOException {
        Respuesta respuesta;
        try {
            respuesta = atender(Peticion.leer(intercambio));
        } catch (DatosInvalidosException e) {
            respuesta = error(400, e.getMessage());
        } catch (NoAutenticadoException e) {
            respuesta = error(401, e.getMessage());
        } catch (AccesoDenegadoException e) {
            respuesta = error(403, e.getMessage());
        } catch (NoEncontradoException e) {
            respuesta = error(404, e.getMessage());
        } catch (ReglaNegocioException e) {
            respuesta = error(409, e.getMessage());
        } catch (CuentaBloqueadaException e) {
            respuesta = error(429, e.getMessage());
        } catch (ErrorHttp e) {
            respuesta = error(e.codigo(), e.getMessage());
        } catch (RuntimeException e) {
            BITACORA.log(Level.SEVERE, "Error inesperado en " + intercambio.getRequestURI().getPath(), e);
            respuesta = error(500, "Ocurrió un error interno. Intente de nuevo; si persiste, avise a soporte");
        }
        enviar(intercambio, respuesta);
    }

    /**
     * Busca la ruta y la ejecuta.
     *
     * @param peticion petición
     * @return respuesta
     */
    private Respuesta atender(Peticion peticion) {
        boolean rutaExiste = false;
        for (Ruta ruta : rutas) {
            Matcher coincidencia = ruta.patron().matcher(peticion.ruta());
            if (!coincidencia.matches()) {
                continue;
            }
            rutaExiste = true;
            if (!ruta.metodo().equals(peticion.metodo())) {
                continue;
            }
            List<String> variables = new ArrayList<>();
            for (int i = 1; i <= coincidencia.groupCount(); i++) {
                variables.add(coincidencia.group(i));
            }
            Peticion conVariables = peticion.conVariables(variables);
            Optional<String> token = peticion.cookie(COOKIE_SESION);
            Optional<Empleado> empleado = token.flatMap(sesiones::buscar);
            if (!"GET".equals(peticion.metodo()) && !"1".equals(peticion.cabeceras().get(CABECERA_CSRF))) {
                throw new ErrorHttp(403, "Petición rechazada: falta la cabecera de protección CSRF");
            }
            if (ruta.rolMinimo() != null) {
                Empleado quien = empleado.orElseThrow(() -> new NoAutenticadoException("Inicie sesión para continuar"));
                if (ruta.rolMinimo() == Rol.GERENTE && quien.rol() != Rol.GERENTE) {
                    throw new AccesoDenegadoException("Esta acción requiere rol de gerente");
                }
            }
            return ruta.manejador().atender(conVariables, new ContextoPeticion(empleado, token));
        }
        if (rutaExiste) {
            throw new ErrorHttp(405, "Método no permitido para esta ruta");
        }
        throw new NoEncontradoException("La ruta " + peticion.ruta() + " no existe");
    }

    /**
     * Respuesta de error con mensaje.
     *
     * @param codigo  código HTTP
     * @param mensaje mensaje
     * @return respuesta
     */
    private static Respuesta error(int codigo, String mensaje) {
        return new Respuesta(codigo, Map.of("error", mensaje == null ? "Error" : mensaje), Map.of());
    }

    /**
     * Escribe la respuesta con las cabeceras de seguridad.
     *
     * @param intercambio intercambio
     * @param respuesta   respuesta
     * @throws IOException si falla la escritura
     */
    private static void enviar(HttpExchange intercambio, Respuesta respuesta) throws IOException {
        CabecerasSeguridad.aplicar(intercambio.getResponseHeaders());
        intercambio.getResponseHeaders().set("Cache-Control", "no-store");
        respuesta.cabeceras().forEach((k, v) -> intercambio.getResponseHeaders().add(k, v));
        if (respuesta.cuerpo() == null) {
            intercambio.sendResponseHeaders(respuesta.codigo(), -1);
            intercambio.close();
            return;
        }
        byte[] bytes = Json.escribir(ConversorJson.convertir(respuesta.cuerpo())).getBytes(StandardCharsets.UTF_8);
        intercambio.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        intercambio.sendResponseHeaders(respuesta.codigo(), bytes.length);
        try (OutputStream salida = intercambio.getResponseBody()) {
            salida.write(bytes);
        }
    }
}
