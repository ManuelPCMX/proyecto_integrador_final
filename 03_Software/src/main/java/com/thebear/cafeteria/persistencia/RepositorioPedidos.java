package com.thebear.cafeteria.persistencia;

import com.thebear.cafeteria.dominio.pedidos.CambioEstado;
import com.thebear.cafeteria.dominio.pedidos.EstadoPedido;
import com.thebear.cafeteria.dominio.pedidos.LineaPedido;
import com.thebear.cafeteria.dominio.pedidos.Pedido;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Guarda y recupera pedidos en {@code pedidos.json}.
 */
public final class RepositorioPedidos {

    /** Archivo de pedidos. */
    public static final String ARCHIVO = "pedidos.json";

    /** Almacén. */
    private final AlmacenJson almacen;

    /** Pedidos en memoria, por id. */
    private final Map<String, Pedido> pedidos = new LinkedHashMap<>();

    /**
     * Crea el repositorio y carga los pedidos guardados.
     *
     * @param almacen almacén JSON
     */
    public RepositorioPedidos(AlmacenJson almacen) {
        this.almacen = Objects.requireNonNull(almacen, "Falta el almacén");
        for (Object elemento : almacen.leerArreglo(ARCHIVO)) {
            Pedido pedido = desdeMapa((Map<?, ?>) elemento);
            pedidos.put(pedido.id(), pedido);
        }
    }

    /**
     * Busca por id.
     *
     * @param id identificador
     * @return el pedido, o vacío
     */
    public synchronized Optional<Pedido> buscar(String id) {
        return Optional.ofNullable(pedidos.get(id));
    }

    /**
     * Todos los pedidos, en orden de registro.
     *
     * @return copia de la lista
     */
    public synchronized List<Pedido> listar() {
        return new ArrayList<>(pedidos.values());
    }

    /**
     * Siguiente id libre.
     *
     * @return por ejemplo "P-0012"
     */
    public synchronized String siguienteId() {
        int mayor = pedidos.keySet().stream().mapToInt(id -> Integer.parseInt(id.substring(2))).max().orElse(0);
        return String.format("P-%04d", mayor + 1);
    }

    /**
     * Guarda (inserta o actualiza) un pedido y escribe el archivo.
     *
     * @param pedido pedido
     */
    public synchronized void guardar(Pedido pedido) {
        pedidos.put(pedido.id(), pedido);
        almacen.guardarArreglo(ARCHIVO, pedidos.values().stream().map(RepositorioPedidos::aMapa).toList());
    }

    /**
     * Convierte un pedido en mapa JSON.
     *
     * @param p pedido
     * @return mapa
     */
    private static Map<String, Object> aMapa(Pedido p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.id());
        m.put("clienteId", p.clienteId());
        m.put("nombreCliente", p.nombreCliente());
        m.put("paraLlevar", p.paraLlevar());
        List<Map<String, Object>> lineas = new ArrayList<>();
        for (LineaPedido l : p.lineas()) {
            Map<String, Object> ml = new LinkedHashMap<>();
            ml.put("productoId", l.productoId());
            ml.put("descripcion", l.descripcion());
            ml.put("extras", l.extras());
            ml.put("cantidad", l.cantidad());
            ml.put("precioUnitarioCentavos", l.precioUnitarioCentavos());
            lineas.add(ml);
        }
        m.put("lineas", lineas);
        m.put("subtotalCentavos", p.subtotalCentavos());
        m.put("descuentoPorcentaje", p.descuentoPorcentaje());
        m.put("descuentoCentavos", p.descuentoCentavos());
        m.put("totalCentavos", p.totalCentavos());
        m.put("creado", p.creado().toString());
        List<Map<String, Object>> historial = new ArrayList<>();
        for (CambioEstado c : p.historial()) {
            historial.add(new LinkedHashMap<>(Map.of("estado", c.estado().name(), "momento", c.momento().toString())));
        }
        m.put("historial", historial);
        m.put("puntosOtorgados", p.puntosOtorgados());
        return m;
    }

    /**
     * Reconstruye un pedido desde un mapa JSON.
     *
     * @param m mapa
     * @return el pedido
     */
    private static Pedido desdeMapa(Map<?, ?> m) {
        List<LineaPedido> lineas = new ArrayList<>();
        for (Object o : Campos.lista(m, "lineas")) {
            Map<?, ?> ml = (Map<?, ?>) o;
            List<String> extras = Campos.lista(ml, "extras").stream().map(String::valueOf).toList();
            lineas.add(new LineaPedido(Campos.texto(ml, "productoId"), Campos.texto(ml, "descripcion"), extras,
                    (int) Campos.numero(ml, "cantidad"), Campos.numero(ml, "precioUnitarioCentavos")));
        }
        List<CambioEstado> historial = new ArrayList<>();
        for (Object o : Campos.lista(m, "historial")) {
            Map<?, ?> mc = (Map<?, ?>) o;
            historial.add(new CambioEstado(EstadoPedido.valueOf(Campos.texto(mc, "estado")),
                    Instant.parse(Campos.texto(mc, "momento"))));
        }
        return new Pedido(Campos.texto(m, "id"), Campos.textoOpcional(m, "clienteId"), Campos.texto(m, "nombreCliente"),
                lineas, Campos.booleano(m, "paraLlevar"), Campos.numero(m, "subtotalCentavos"),
                (int) Campos.numero(m, "descuentoPorcentaje"), Campos.numero(m, "descuentoCentavos"),
                Campos.numero(m, "totalCentavos"), Instant.parse(Campos.texto(m, "creado")), historial,
                (int) Campos.numero(m, "puntosOtorgados"));
    }
}
