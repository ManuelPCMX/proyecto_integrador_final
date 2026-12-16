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
     *             {@code --preparar-primer-uso} para asignar las contraseñas que falten;
     *             {@code --version} para mostrar la versión
     * @throws IOException si no se puede leer la configuración
     */
    public static void main(String[] args) throws IOException {
        Path archivoConfig = Path.of("config", "aplicacion.properties");
        boolean soloInicializar = false;
        String usuarioACambiar = null;
        boolean primerUso = false;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--config" -> archivoConfig = Path.of(args[++i]);
                case "--inicializar-datos" -> soloInicializar = true;
                case "--cambiar-contrasena" -> usuarioACambiar = args[++i];
                case "--preparar-primer-uso" -> primerUso = true;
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
        if (primerUso) {
            System.exit(prepararPrimerUso(configuracion) ? 0 : 1);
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
        String nueva = leerContrasena("Nueva contraseña para " + usuario + ": ");
        if (System.console() != null && !nueva.equals(leerContrasena("Repítala para confirmar: "))) {
            System.err.println("Las contraseñas no coinciden.");
            return false;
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

    /** Entrada estándar compartida cuando no hay consola (por ejemplo, en scripts y pruebas). */
    private static java.io.BufferedReader entrada;

    /**
     * Lee una contraseña sin mostrarla en la consola; sin consola, la lee de la entrada estándar.
     *
     * @param mensaje texto que se muestra antes de leer
     * @return la contraseña leída (vacía si no hay más entrada)
     * @throws IOException si no se puede leer la entrada
     */
    private static String leerContrasena(String mensaje) throws IOException {
        java.io.Console consola = System.console();
        if (consola != null) {
            char[] leida = consola.readPassword("%s", mensaje);
            return leida == null ? "" : new String(leida);
        }
        if (entrada == null) {
            entrada = new java.io.BufferedReader(new java.io.InputStreamReader(System.in, java.nio.charset.StandardCharsets.UTF_8));
        }
        String linea = entrada.readLine();
        return linea == null ? "" : linea;
    }

    /**
     * Primer uso: pide la contraseña de cada empleado que todavía no tiene una (hasta 3 intentos por
     * empleado). Si todos ya tienen contraseña, no hace nada.
     *
     * @param configuracion configuración
     * @return {@code true} si al terminar todos los empleados tienen contraseña
     * @throws IOException si no se puede leer la entrada
     */
    private static boolean prepararPrimerUso(Configuracion configuracion) throws IOException {
        RepositorioEmpleados empleados = new RepositorioEmpleados(new AlmacenJson(configuracion.carpetaDatos()));
        java.util.List<String> pendientes = empleados.sinContrasena();
        if (pendientes.isEmpty()) {
            return true;
        }
        System.out.println("Primer uso: asigne una contraseña a cada cuenta del personal.");
        System.out.println("Debe tener de 8 a 64 caracteres, con al menos una letra y un número. No se verá al escribirla.");
        for (String usuario : pendientes) {
            boolean lista = false;
            for (int intento = 1; intento <= 3 && !lista; intento++) {
                lista = cambiarContrasena(configuracion, usuario);
            }
            if (!lista) {
                System.err.println("No se asignó la contraseña de " + usuario + ". Vuelva a intentarlo.");
                return false;
            }
        }
        return true;
    }
}
