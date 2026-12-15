package com.thebear.cafeteria.dominio.clientes;

import java.util.Objects;

/**
 * <b>Entidad</b>: cliente del programa de lealtad.
 *
 * <p>Guarda datos sensibles (teléfono y hash de la contraseña con su sal) que <b>nunca</b>
 * salen por la API: la API usa {@code PerfilClienteDTO}.</p>
 */
public final class ClienteLealtad {

    /** Puntos que se otorgan por cada $10 pagados. */
    public static final int PUNTOS_POR_DIEZ_PESOS = 1;

    /** Identificador, por ejemplo "C-0001". */
    private final String id;

    /** Nombre completo. */
    private final String nombre;

    /** Correo electrónico (único). */
    private final String correo;

    /** Teléfono (dato personal). */
    private final String telefono;

    /** Hash de la contraseña de la app de lealtad (dato sensible). */
    private final String hashContrasena;

    /** Puntos acumulados. */
    private int puntos;

    /**
     * Crea o reconstruye un cliente.
     *
     * @param id             identificador
     * @param nombre         nombre completo
     * @param correo         correo
     * @param telefono       teléfono
     * @param hashContrasena hash de la contraseña (formato de {@code ServicioContrasenas})
     * @param puntos         puntos acumulados
     */
    public ClienteLealtad(String id, String nombre, String correo, String telefono, String hashContrasena, int puntos) {
        this.id = Objects.requireNonNull(id, "Falta el id");
        this.nombre = Objects.requireNonNull(nombre, "Falta el nombre");
        this.correo = Objects.requireNonNull(correo, "Falta el correo");
        this.telefono = Objects.requireNonNull(telefono, "Falta el teléfono");
        this.hashContrasena = Objects.requireNonNull(hashContrasena, "Falta el hash");
        if (puntos < 0) {
            throw new IllegalArgumentException("Los puntos no pueden ser negativos");
        }
        this.puntos = puntos;
    }

    /**
     * Acumula puntos por un pago: {@value #PUNTOS_POR_DIEZ_PESOS} punto por cada $10.
     *
     * @param totalCentavos total pagado en centavos
     * @return puntos otorgados
     */
    public int acumularPorPago(long totalCentavos) {
        if (totalCentavos < 0) {
            throw new IllegalArgumentException("El total no puede ser negativo");
        }
        int otorgados = (int) (totalCentavos / 1_000) * PUNTOS_POR_DIEZ_PESOS;
        puntos += otorgados;
        return otorgados;
    }

    /**
     * Nivel actual.
     *
     * @return el nivel según los puntos
     */
    public NivelLealtad nivel() {
        return NivelLealtad.paraPuntos(puntos);
    }

    /**
     * Identificador.
     *
     * @return el id
     */
    public String id() {
        return id;
    }

    /**
     * Nombre.
     *
     * @return el nombre
     */
    public String nombre() {
        return nombre;
    }

    /**
     * Correo.
     *
     * @return el correo
     */
    public String correo() {
        return correo;
    }

    /**
     * Teléfono (uso interno).
     *
     * @return el teléfono
     */
    public String telefono() {
        return telefono;
    }

    /**
     * Hash de la contraseña (uso interno, para persistir y verificar).
     *
     * @return el hash
     */
    public String hashContrasena() {
        return hashContrasena;
    }

    /**
     * Puntos acumulados.
     *
     * @return los puntos
     */
    public int puntos() {
        return puntos;
    }

    /**
     * Texto seguro para bitácoras (sin datos sensibles).
     *
     * @return por ejemplo "ClienteLealtad[C-0001]"
     */
    @Override
    public String toString() {
        return "ClienteLealtad[" + id + "]";
    }
}
