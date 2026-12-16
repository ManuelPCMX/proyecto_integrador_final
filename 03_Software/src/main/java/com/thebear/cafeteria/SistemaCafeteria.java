package com.thebear.cafeteria;

import com.thebear.cafeteria.aplicacion.AcumuladorPuntos;
import com.thebear.cafeteria.aplicacion.CafeteriaFachada;
import com.thebear.cafeteria.config.Configuracion;
import com.thebear.cafeteria.dominio.clientes.ServicioContrasenas;
import com.thebear.cafeteria.dominio.pedidos.PublicadorPedidos;
import com.thebear.cafeteria.dominio.reportes.GeneradorReportes;
import com.thebear.cafeteria.dominio.reportes.ReportesProtegidos;
import com.thebear.cafeteria.notificaciones.AvisoCorreoSimulado;
import com.thebear.cafeteria.notificaciones.PantallaBarra;
import com.thebear.cafeteria.persistencia.AlmacenJson;
import com.thebear.cafeteria.persistencia.RepositorioClientes;
import com.thebear.cafeteria.persistencia.RepositorioEmpleados;
import com.thebear.cafeteria.persistencia.RepositorioMenu;
import com.thebear.cafeteria.persistencia.RepositorioPedidos;
import com.thebear.cafeteria.web.ManejadorApi;
import com.thebear.cafeteria.web.ManejadorEstaticos;
import com.thebear.cafeteria.web.RutasApi;
import com.thebear.cafeteria.web.ServidorWeb;
import com.thebear.cafeteria.web.seguridad.LimitadorIntentos;
import com.thebear.cafeteria.web.seguridad.ServicioAutenticacion;
import com.thebear.cafeteria.web.seguridad.Sesiones;

import java.time.Clock;
import java.time.Duration;
import java.util.Objects;
import java.util.logging.Logger;

/**
 * <b>Raíz de composición</b>: crea y conecta todos los componentes una sola vez. Es el único lugar
 * que conoce las clases concretas; el resto del código depende de interfaces y de la fachada.
 */
public final class SistemaCafeteria {

    /** Archivo de la bitácora de correos simulados. */
    public static final String ARCHIVO_CORREOS = "correos-enviados.log";

    /** Configuración usada. */
    private final Configuracion configuracion;

    /** Fachada de la aplicación. */
    private final CafeteriaFachada fachada;

    /** Servidor web. */
    private final ServidorWeb servidor;

    /** Bitácora del sistema. */
    private static final Logger BITACORA = Logger.getLogger(SistemaCafeteria.class.getName());

    /** Repositorio del personal (para avisar de cuentas sin contraseña). */
    private final RepositorioEmpleados empleados;

    /**
     * Ensambla el sistema (sin arrancar el servidor).
     *
     * @param configuracion configuración
     * @param reloj         reloj con la zona horaria de la cafetería
     */
    public SistemaCafeteria(Configuracion configuracion, Clock reloj) {
        this.configuracion = Objects.requireNonNull(configuracion);
        AlmacenJson almacen = new AlmacenJson(configuracion.carpetaDatos());
        ServicioContrasenas contrasenas = new ServicioContrasenas(configuracion.iteracionesHash());
        RepositorioPedidos pedidos = new RepositorioPedidos(almacen);
        RepositorioClientes clientes = new RepositorioClientes(almacen);
        PantallaBarra pantalla = new PantallaBarra(reloj);
        PublicadorPedidos publicador = new PublicadorPedidos();
        publicador.suscribir(pantalla);
        publicador.suscribir(new AvisoCorreoSimulado(configuracion.carpetaDatos().resolve(ARCHIVO_CORREOS),
                clientes::buscar, reloj));
        publicador.suscribir(new AcumuladorPuntos(clientes));
        this.fachada = new CafeteriaFachada(new RepositorioMenu(almacen).cargar(), pedidos, clientes, contrasenas,
                new ReportesProtegidos(new GeneradorReportes(pedidos::listar, reloj.getZone())), publicador, pantalla,
                reloj);
        Sesiones sesiones = new Sesiones(Duration.ofMinutes(configuracion.minutosSesion()), reloj);
        this.empleados = new RepositorioEmpleados(almacen);
        ServicioAutenticacion autenticacion = new ServicioAutenticacion(empleados, contrasenas,
                new LimitadorIntentos(configuracion.intentosMaximos(), Duration.ofMinutes(configuracion.minutosBloqueo()),
                        reloj));
        ManejadorApi api = new ManejadorApi(RutasApi.crear(fachada, autenticacion, sesiones,
                () -> pedidos.listar().size()), sesiones);
        this.servidor = new ServidorWeb(configuracion.host(), configuracion.puerto(), api, new ManejadorEstaticos());
    }

    /** Arranca el servidor. */
    public void arrancar() {
        for (String usuario : empleados.sinContrasena()) {
            BITACORA.warning(() -> "El usuario " + usuario + " no tiene contraseña y no podrá entrar. Asígnela con: "
                    + "--cambiar-contrasena " + usuario);
        }
        servidor.arrancar();
    }

    /** Detiene el servidor. */
    public void detener() {
        servidor.detener();
    }

    /**
     * Puerto en que escucha.
     *
     * @return el puerto
     */
    public int puerto() {
        return servidor.puerto();
    }

    /**
     * Dirección de la interfaz web.
     *
     * @return por ejemplo "http://127.0.0.1:8080/"
     */
    public String direccion() {
        return "http://" + configuracion.host() + ":" + puerto() + "/";
    }

    /**
     * Fachada (para pruebas de integración).
     *
     * @return la fachada
     */
    public CafeteriaFachada fachada() {
        return fachada;
    }
}
