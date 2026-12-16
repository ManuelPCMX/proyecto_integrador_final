package com.thebear.cafeteria.web.seguridad;

import com.thebear.cafeteria.dominio.clientes.ServicioContrasenas;
import com.thebear.cafeteria.dominio.personal.Empleado;
import com.thebear.cafeteria.persistencia.RepositorioEmpleados;

import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Inicio de sesión del personal (RF-01).
 *
 * <ul>
 *   <li>Mensaje de error único ("usuario o contraseña incorrectos"), para no revelar qué usuarios existen.</li>
 *   <li>Si el usuario no existe, igual se calcula un hash, para que el tiempo de respuesta no lo delate.</li>
 *   <li>Tras varios fallos, el usuario queda bloqueado un tiempo.</li>
 * </ul>
 */
public final class ServicioAutenticacion {

    /** Bitácora de auditoría. */
    private static final Logger AUDITORIA = Logger.getLogger("thebear.auditoria");

    /** Mensaje genérico de error. */
    public static final String CREDENCIALES_INCORRECTAS = "Usuario o contraseña incorrectos";

    /** Personal. */
    private final RepositorioEmpleados empleados;

    /** Verificación de contraseñas. */
    private final ServicioContrasenas contrasenas;

    /** Limitador de intentos. */
    private final LimitadorIntentos limitador;

    /** Hash ficticio para igualar tiempos cuando el usuario no existe. */
    private final String hashFicticio;

    /**
     * Crea el servicio.
     *
     * @param empleados   repositorio del personal
     * @param contrasenas servicio de contraseñas
     * @param limitador   limitador de intentos
     */
    public ServicioAutenticacion(RepositorioEmpleados empleados, ServicioContrasenas contrasenas,
                                 LimitadorIntentos limitador) {
        this.empleados = Objects.requireNonNull(empleados);
        this.contrasenas = Objects.requireNonNull(contrasenas);
        this.limitador = Objects.requireNonNull(limitador);
        this.hashFicticio = contrasenas.calcularHash("valor-ficticio-para-tiempos-1");
    }

    /**
     * Verifica las credenciales.
     *
     * @param usuario    usuario
     * @param contrasena contraseña
     * @return el empleado autenticado
     * @throws NoAutenticadoException  si las credenciales son incorrectas
     * @throws CuentaBloqueadaException si el usuario está bloqueado
     */
    public Empleado iniciarSesion(String usuario, String contrasena) {
        String clave = usuario == null ? "" : usuario.trim().toLowerCase();
        if (clave.isEmpty() || contrasena == null || contrasena.isEmpty() || clave.length() > 60 || contrasena.length() > 128) {
            throw new NoAutenticadoException(CREDENCIALES_INCORRECTAS);
        }
        if (limitador.estaBloqueado(clave)) {
            AUDITORIA.warning(() -> "Intento de acceso a cuenta bloqueada: " + clave);
            throw new CuentaBloqueadaException("Demasiados intentos fallidos. Espere unos minutos e intente de nuevo");
        }
        Optional<Empleado> empleado = empleados.buscar(clave);
        boolean correcta = contrasenas.verificar(contrasena, empleado.map(Empleado::hashContrasena).filter(h -> !h.isBlank()).orElse(hashFicticio));
        if (empleado.isEmpty() || !correcta) {
            limitador.registrarFallo(clave);
            AUDITORIA.warning(() -> "Inicio de sesión fallido: " + clave);
            throw new NoAutenticadoException(CREDENCIALES_INCORRECTAS);
        }
        limitador.registrarExito(clave);
        AUDITORIA.info(() -> "Inicio de sesión: " + clave);
        return empleado.get();
    }
}
