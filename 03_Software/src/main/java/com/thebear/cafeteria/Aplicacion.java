package com.thebear.cafeteria;

import com.thebear.cafeteria.config.Configuracion;
import com.thebear.cafeteria.dominio.clientes.ServicioContrasenas;
import com.thebear.cafeteria.persistencia.AlmacenJson;
import com.thebear.cafeteria.persistencia.RepositorioClientes;
import com.thebear.cafeteria.persistencia.RepositorioEmpleados;
import com.thebear.cafeteria.persistencia.RepositorioMenu;
import com.thebear.cafeteria.persistencia.RepositorioPedidos;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.ZoneId;
import java.util.logging.Logger;

/**
 * Punto de entrada: {@code java -jar thebear-cafeteria.jar [--config ruta] [--inicializar-datos]}.
 */
public final class Aplicacion {

    /** Bitácora. */
    private static final Logger BITACORA = Logger.getLogger(Aplicacion.class.getName());

    /** Zona horaria de la cafetería. */
    public static final ZoneId ZONA = ZoneId.of("America/Mexico_City");

    /** Constructor privado: solo el método {@code main}. */
    private Aplicacion() {
    }

    /**
     * Arranca la aplicación.
     *
     * @param args {@code --config ruta} para otro archivo de configuración;
     *             {@code --inicializar-datos} para crear los archivos de datos y salir;
     *             {@code --cambiar-contrasena usuario} para cambiar la contraseña de un empleado;
     *             {@code --version} para mostrar la versión
     * @throws IOException si no se puede leer la configuración
     */
    public static void main(String[] args) throws IOException {
        Path archivoConfig = Path.of("config", "aplicacion.properties");
        boolean soloInicializar = false;
        String usuarioACambiar = null;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--config" -> archivoConfig = Path.of(args[++i]);
                case "--inicializar-datos" -> soloInicializar = true;
                case "--cambiar-contrasena" -> usuarioACambiar = args[++i];
                case "--version" -> {
                    System.out.println("The Bear · Sistema de cafetería " + Configuracion.VERSION);
                    return;
                }
                default -> {
                    System.err.println("Opción desconocida: " + args[i]);
                    System.exit(2);
                }
            }
        }
        Configuracion configuracion = Configuracion.cargar(archivoConfig);
        if (soloInicializar) {
            inicializarDatos(configuracion);
            return;
        }
        if (usuarioACambiar != null) {
            System.exit(cambiarContrasena(configuracion, usuarioACambiar) ? 0 : 1);
        }
        SistemaCafeteria sistema = new SistemaCafeteria(configuracion, Clock.system(ZONA));
        sistema.arrancar();
        Runtime.getRuntime().addShutdownHook(new Thread(sistema::detener));
        BITACORA.info(() -> "Datos en " + configuracion.carpetaDatos().toAbsolutePath());
        System.out.println("The Bear · Sistema de cafetería " + Configuracion.VERSION + " listo en " + sistema.direccion());
        System.out.println("Presione Ctrl+C para detener.");
    }

    /**
     * Crea los archivos de datos a partir de la semilla (si no existen) y valida que se puedan leer.
     *
     * @param configuracion configuración
     */
    private static void inicializarDatos(Configuracion configuracion) {
        AlmacenJson almacen = new AlmacenJson(configuracion.carpetaDatos());
        int productos = new RepositorioMenu(almacen).cargar().productos().size();
        int clientes = new RepositorioClientes(almacen).contar();
        int pedidos = new RepositorioPedidos(almacen).listar().size();
        new RepositorioEmpleados(almacen).buscar("");
        System.out.println("Datos listos en " + configuracion.carpetaDatos().toAbsolutePath() + ": " + productos
                + " productos, " + clientes + " clientes, " + pedidos + " pedidos.");
    }

    /**
     * Cambia la contraseña de un empleado. La lee de la consola sin mostrarla (o de la entrada
     * estándar si no hay consola, por ejemplo en scripts) y la valida con la política.
     *
     * @param configuracion configuración
     * @param usuario       usuario del empleado
     * @return {@code true} si se cambió
     * @throws IOException si no se puede leer la entrada
     */
    private static boolean cambiarContrasena(Configuracion configuracion, String usuario) throws IOException {
        String nueva;
        java.io.Console consola = System.console();
        if (consola != null) {
            char[] leida = consola.readPassword("Nueva contraseña para %s: ", usuario);
            nueva = leida == null ? "" : new String(leida);
        } else {
            nueva = new java.io.BufferedReader(new java.io.InputStreamReader(System.in,
                    java.nio.charset.StandardCharsets.UTF_8)).readLine();
        }
        try {
            ServicioContrasenas.validarPolitica(nueva);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return false;
        }
        boolean cambiada = new RepositorioEmpleados(new AlmacenJson(configuracion.carpetaDatos()))
                .cambiarHash(usuario, new ServicioContrasenas(configuracion.iteracionesHash()).calcularHash(nueva));
        System.out.println(cambiada ? "Contraseña de " + usuario + " actualizada." : "No existe el usuario " + usuario);
        return cambiada;
    }
}
