package com.thebear.cafeteria.dominio.reportes;

import com.thebear.cafeteria.dominio.personal.Empleado;

import java.time.LocalDate;

/**
 * <b>Sujeto</b> del patrón Proxy: genera reportes de ventas. Lo implementan el generador real y
 * el proxy que controla el acceso.
 */
public interface ServicioReportes {

    /**
     * Genera el reporte de ventas de un día.
     *
     * @param solicitante empleado que lo pide
     * @param dia         día del reporte
     * @return el reporte
     * @throws com.thebear.cafeteria.dominio.AccesoDenegadoException si el solicitante no tiene permiso
     */
    ReporteVentas ventasDelDia(Empleado solicitante, LocalDate dia);
}
