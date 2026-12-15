package com.thebear.cafeteria.dominio.personal;

/**
 * Rol del personal; determina qué puede hacer en el sistema.
 */
public enum Rol {

    /** Toma pedidos, cambia su estado y registra clientes. */
    BARISTA,

    /** Todo lo del barista, más los reportes de ventas. */
    GERENTE
}
