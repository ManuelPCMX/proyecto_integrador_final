package com.thebear.cafeteria.dominio.reportes;

import com.thebear.cafeteria.dominio.AccesoDenegadoException;
import com.thebear.cafeteria.dominio.personal.Empleado;
import com.thebear.cafeteria.dominio.personal.Rol;

import java.time.LocalDate;
import java.util.Objects;
import java.util.logging.Logger;

/**
 * <b>Proxy de protección</b>: misma interfaz que el generador real, pero solo deja pasar a la
 * gerencia y registra cada intento en la bitácora.
 */
public final class ReportesProtegidos implements ServicioReportes {

    /** Bitácora de auditoría. */
    private static final Logger AUDITORIA = Logger.getLogger("thebear.auditoria");

    /** Generador real. */
    private final ServicioReportes real;

    /**
     * Crea el proxy.
     *
     * @param real generador real
     */
    public ReportesProtegidos(ServicioReportes real) {
        this.real = Objects.requireNonNull(real, "Falta el generador real");
    }

    /** {@inheritDoc} */
    @Override
    public ReporteVentas ventasDelDia(Empleado solicitante, LocalDate dia) {
        if (solicitante == null || solicitante.rol() != Rol.GERENTE) {
            AUDITORIA.warning(() -> "Reporte de ventas DENEGADO a " + solicitante);
            throw new AccesoDenegadoException("Solo la gerencia puede consultar los reportes de ventas");
        }
        AUDITORIA.info(() -> "Reporte de ventas del " + dia + " consultado por " + solicitante);
        return real.ventasDelDia(solicitante, dia);
    }
}
