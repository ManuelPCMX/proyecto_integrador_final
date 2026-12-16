package com.thebear.cafeteria.seguridad;

import com.thebear.cafeteria.apoyo.Datos;
import com.thebear.cafeteria.apoyo.RelojAjustable;
import com.thebear.cafeteria.dominio.clientes.ServicioContrasenas;
import com.thebear.cafeteria.dominio.personal.Empleado;
import com.thebear.cafeteria.dominio.personal.Rol;
import com.thebear.cafeteria.persistencia.AlmacenJson;
import com.thebear.cafeteria.persistencia.RepositorioEmpleados;
import com.thebear.cafeteria.web.seguridad.CuentaBloqueadaException;
import com.thebear.cafeteria.web.seguridad.LimitadorIntentos;
import com.thebear.cafeteria.web.seguridad.NoAutenticadoException;
import com.thebear.cafeteria.web.seguridad.ServicioAutenticacion;
import com.thebear.cafeteria.web.seguridad.Sesiones;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.time.Duration;
import java.time.ZoneId;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * RF-01, RNF-03 y RNF-04 · Inicio de sesión, bloqueo por intentos y expiración de sesiones.
 */
public class SeguridadTest {

    /** Carpeta temporal. */
    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    /** Reloj ajustable. */
    private final RelojAjustable reloj = new RelojAjustable(Datos.AHORA, ZoneId.of("America/Mexico_City"));

    /** Crea la prueba. */
    public SeguridadTest() {
    }

    /**
     * Servicio de autenticación sobre los datos de ejemplo.
     *
     * @return el servicio
     */
    private ServicioAutenticacion autenticacion() {
        Datos.asignarContrasenas(carpeta.getRoot().toPath());
        return new ServicioAutenticacion(new RepositorioEmpleados(new AlmacenJson(carpeta.getRoot().toPath())),
                new ServicioContrasenas(1_000), new LimitadorIntentos(5, Duration.ofMinutes(5), reloj));
    }

    /** Credenciales correctas devuelven al empleado; las incorrectas, un mensaje único. */
    @Test
    public void iniciaSesion() {
        ServicioAutenticacion auth = autenticacion();
        assertEquals(Rol.GERENTE, auth.iniciarSesion("marta.gerente", Datos.CLAVE_GERENTE).rol());
        assertEquals(Rol.BARISTA, auth.iniciarSesion(" ANA.BARISTA ", Datos.CLAVE_BARISTA).rol());
        NoAutenticadoException malaClave = assertThrows(NoAutenticadoException.class,
                () -> auth.iniciarSesion("ana.barista", "incorrecta1"));
        NoAutenticadoException noExiste = assertThrows(NoAutenticadoException.class,
                () -> auth.iniciarSesion("nadie", "incorrecta1"));
        assertEquals("No revela si el usuario existe", malaClave.getMessage(), noExiste.getMessage());
        assertThrows(NoAutenticadoException.class, () -> auth.iniciarSesion("", ""));
    }

    /** RNF-03: 5 intentos fallidos bloquean 5 minutos, incluso con la contraseña correcta. */
    @Test
    public void bloqueaTrasCincoFallos() {
        ServicioAutenticacion auth = autenticacion();
        for (int i = 0; i < 5; i++) {
            assertThrows(NoAutenticadoException.class, () -> auth.iniciarSesion("ana.barista", "mala-clave-1"));
        }
        assertThrows(CuentaBloqueadaException.class, () -> auth.iniciarSesion("ana.barista", Datos.CLAVE_BARISTA));
        reloj.adelantar(Duration.ofMinutes(4));
        assertThrows(CuentaBloqueadaException.class, () -> auth.iniciarSesion("ana.barista", Datos.CLAVE_BARISTA));
        reloj.adelantar(Duration.ofMinutes(2));
        assertEquals("ana.barista", auth.iniciarSesion("ana.barista", Datos.CLAVE_BARISTA).usuario());
    }

    /** RNF-04: la sesión expira tras 30 minutos sin actividad; el uso la renueva. */
    @Test
    public void sesionesExpiranPorInactividad() {
        Sesiones sesiones = new Sesiones(Duration.ofMinutes(30), reloj);
        Empleado ana = new Empleado("ana", "Ana", Rol.BARISTA, "h");
        String token = sesiones.abrir(ana);
        assertNotEquals(token, sesiones.abrir(ana));
        assertTrue(token.length() >= 43);
        reloj.adelantar(Duration.ofMinutes(29));
        assertTrue(sesiones.buscar(token).isPresent());
        reloj.adelantar(Duration.ofMinutes(29));
        assertTrue("El uso renovó la sesión", sesiones.buscar(token).isPresent());
        reloj.adelantar(Duration.ofMinutes(31));
        assertFalse(sesiones.buscar(token).isPresent());
        assertFalse(sesiones.buscar("token-inventado").isPresent());
        assertFalse(sesiones.buscar(null).isPresent());
    }

    /** Una instalación nueva no trae contraseñas: nadie entra hasta asignarlas. */
    @Test
    public void sinContrasenaAsignadaNadieEntra() {
        RepositorioEmpleados repo = new RepositorioEmpleados(new AlmacenJson(carpeta.getRoot().toPath()));
        assertEquals(java.util.List.of("ana.barista", "marta.gerente"), repo.sinContrasena());
        ServicioAutenticacion auth = new ServicioAutenticacion(repo, new ServicioContrasenas(1_000),
                new LimitadorIntentos(5, Duration.ofMinutes(5), reloj));
        assertThrows(NoAutenticadoException.class, () -> auth.iniciarSesion("ana.barista", ""));
        assertThrows(NoAutenticadoException.class, () -> auth.iniciarSesion("ana.barista", "cualquier1"));
    }
}
