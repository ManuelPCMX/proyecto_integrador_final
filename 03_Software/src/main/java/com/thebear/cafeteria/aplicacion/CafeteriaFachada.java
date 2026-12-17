package com.thebear.cafeteria.aplicacion;

import com.thebear.cafeteria.aplicacion.dto.MenuDTO;
import com.thebear.cafeteria.aplicacion.dto.PedidoDTO;
import com.thebear.cafeteria.aplicacion.dto.PerfilClienteDTO;
import com.thebear.cafeteria.aplicacion.dto.ReporteDTO;
import com.thebear.cafeteria.aplicacion.dto.SolicitudCliente;
import com.thebear.cafeteria.aplicacion.dto.SolicitudLinea;
import com.thebear.cafeteria.aplicacion.dto.SolicitudPedido;
import com.thebear.cafeteria.aplicacion.mapeo.Mapeadores;
import com.thebear.cafeteria.dominio.DatosInvalidosException;
import com.thebear.cafeteria.dominio.NoEncontradoException;
import com.thebear.cafeteria.dominio.ReglaNegocioException;
import com.thebear.cafeteria.dominio.bebidas.TipoExtra;
import com.thebear.cafeteria.dominio.clientes.ClienteLealtad;
import com.thebear.cafeteria.dominio.clientes.ServicioContrasenas;
import com.thebear.cafeteria.dominio.menu.Menu;
import com.thebear.cafeteria.dominio.pedidos.ConstructorPedido;
import com.thebear.cafeteria.dominio.pedidos.EstadoPedido;
import com.thebear.cafeteria.dominio.pedidos.Pedido;
import com.thebear.cafeteria.dominio.pedidos.PublicadorPedidos;
import com.thebear.cafeteria.dominio.personal.Empleado;
import com.thebear.cafeteria.dominio.reportes.ServicioReportes;
import com.thebear.cafeteria.notificaciones.PantallaBarra;
import com.thebear.cafeteria.persistencia.RepositorioClientes;
import com.thebear.cafeteria.persistencia.RepositorioPedidos;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Patrón <b>Facade</b>: punto de entrada único de la capa de aplicación.
 *
 * <p>Los controladores web solo conocen esta clase. Cada método es un caso de uso: valida la
 * entrada, coordina dominio y persistencia, publica los eventos y devuelve <b>DTO</b> (nunca
 * entidades).</p>
 */
public final class CafeteriaFachada {

    /** Formato del id de cliente. */
    private static final Pattern ID_CLIENTE = Pattern.compile("C-\\d{4}");

    /** Formato del id de pedido. */
    private static final Pattern ID_PEDIDO = Pattern.compile("P-\\d{4}");

    /** Formato de correo (simplificado). */
    private static final Pattern CORREO = Pattern.compile("^[A-Za-z0-9._%+-]{1,64}@[A-Za-z0-9.-]{1,180}\\.[A-Za-z]{2,10}$");

    /** Formato de nombre: letras, espacios, apóstrofo y guion. */
    private static final Pattern NOMBRE = Pattern.compile("^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ' -]{2,60}$");

    /** Menú. */
    private final Menu menu;

    /** Pedidos. */
    private final RepositorioPedidos pedidos;

    /** Clientes. */
    private final RepositorioClientes clientes;

    /** Hash de contraseñas de clientes. */
    private final ServicioContrasenas contrasenas;

    /** Reportes (el proxy protegido). */
    private final ServicioReportes reportes;

    /** Publicador de cambios de estado. */
    private final PublicadorPedidos publicador;

    /** Pantalla de la barra. */
    private final PantallaBarra pantalla;

    /** Reloj con la zona de la cafetería. */
    private final Clock reloj;

    /**
     * Crea la fachada.
     *
     * @param menu        menú
     * @param pedidos     repositorio de pedidos
     * @param clientes    repositorio de clientes
     * @param contrasenas servicio de contraseñas
     * @param reportes    servicio de reportes (protegido)
     * @param publicador  publicador de eventos
     * @param pantalla    pantalla de la barra
     * @param reloj       reloj
     */
    public CafeteriaFachada(Menu menu, RepositorioPedidos pedidos, RepositorioClientes clientes,
                            ServicioContrasenas contrasenas, ServicioReportes reportes, PublicadorPedidos publicador,
                            PantallaBarra pantalla, Clock reloj) {
        this.menu = Objects.requireNonNull(menu);
        this.pedidos = Objects.requireNonNull(pedidos);
        this.clientes = Objects.requireNonNull(clientes);
        this.contrasenas = Objects.requireNonNull(contrasenas);
        this.reportes = Objects.requireNonNull(reportes);
        this.publicador = Objects.requireNonNull(publicador);
        this.pantalla = Objects.requireNonNull(pantalla);
        this.reloj = Objects.requireNonNull(reloj);
    }

    // ------------------------------------------------------------------ menú

    /**
     * RF-02/RF-03: menú con precios y extras.
     *
     * @return el menú
     */
    public MenuDTO consultarMenu() {
        return new MenuDTO(menu.productos().stream().map(Mapeadores::producto).toList(),
                Arrays.stream(TipoExtra.values()).map(Mapeadores::extra).toList());
    }

    // ------------------------------------------------------------------ pedidos

    /**
     * RF-04/RF-05: registra un pedido (con descuento si hay cliente de lealtad).
     *
     * @param solicitud datos del pedido
     * @return el pedido registrado
     * @throws DatosInvalidosException si los datos no son válidos
     * @throws NoEncontradoException   si el cliente no existe
     */
    public synchronized PedidoDTO registrarPedido(SolicitudPedido solicitud) {
        if (solicitud == null) {
            throw new DatosInvalidosException("Faltan los datos del pedido");
        }
        Instant ahora = Instant.now(reloj);
        ConstructorPedido constructor = new ConstructorPedido(menu, pedidos.siguienteId(), ahora)
                .paraLlevar(solicitud.paraLlevar());
        String clienteId = solicitud.clienteId();
        if (clienteId != null && !clienteId.isBlank()) {
            constructor.paraCliente(buscarCliente(clienteId.trim()));
        }
        for (SolicitudLinea linea : solicitud.lineas()) {
            if (linea == null) {
                throw new DatosInvalidosException("Línea de pedido vacía");
            }
            constructor.agregar(linea.productoId(), linea.cantidad(), linea.extras());
        }
        Pedido pedido = constructor.construir();
        pedidos.guardar(pedido);
        return Mapeadores.pedido(pedido, reloj.getZone());
    }

    /**
     * Pedidos del día (activos primero).
     *
     * @return pedidos de hoy, en orden de registro
     */
    public List<PedidoDTO> pedidosDeHoy() {
        LocalDate hoy = LocalDate.now(reloj);
        return pedidos.listar().stream()
                .filter(p -> p.creado().atZone(reloj.getZone()).toLocalDate().equals(hoy))
                .map(p -> Mapeadores.pedido(p, reloj.getZone()))
                .toList();
    }

    /**
     * RF-06: avanza el pedido al siguiente estado y avisa a los observadores.
     *
     * @param id id del pedido
     * @return el pedido actualizado
     */
    public synchronized PedidoDTO avanzarPedido(String id) {
        Pedido pedido = buscarPedido(id);
        EstadoPedido anterior = pedido.estado();
        pedido.avanzar(Instant.now(reloj));
        publicador.publicar(pedido, anterior);
        pedidos.guardar(pedido);
        return Mapeadores.pedido(pedido, reloj.getZone());
    }

    /**
     * RF-06: cancela el pedido si todavía no está listo.
     *
     * @param id id del pedido
     * @return el pedido actualizado
     */
    public synchronized PedidoDTO cancelarPedido(String id) {
        Pedido pedido = buscarPedido(id);
        EstadoPedido anterior = pedido.estado();
        pedido.cancelar(Instant.now(reloj));
        publicador.publicar(pedido, anterior);
        pedidos.guardar(pedido);
        return Mapeadores.pedido(pedido, reloj.getZone());
    }

    /**
     * RF-07: avisos de la pantalla de la barra.
     *
     * @return avisos recientes
     */
    public List<String> avisosBarra() {
        return pantalla.avisos();
    }

    // ------------------------------------------------------------------ clientes

    /**
     * RF-08: registra un cliente de lealtad.
     *
     * @param solicitud datos del cliente
     * @return el perfil creado
     * @throws DatosInvalidosException si los datos no son válidos
     * @throws ReglaNegocioException   si el correo ya está registrado
     */
    public synchronized PerfilClienteDTO registrarCliente(SolicitudCliente solicitud) {
        if (solicitud == null) {
            throw new DatosInvalidosException("Faltan los datos del cliente");
        }
        String nombre = texto(solicitud.nombre()).replaceAll("\\s+", " ");
        if (!NOMBRE.matcher(nombre).matches()) {
            throw new DatosInvalidosException("El nombre debe tener de 2 a 60 letras");
        }
        String correo = texto(solicitud.correo()).toLowerCase();
        if (!CORREO.matcher(correo).matches()) {
            throw new DatosInvalidosException("El correo no es válido");
        }
        String telefono = texto(solicitud.telefono()).replaceAll("[\\s()-]", "");
        // Opcional desde la validación con usuarios (SC-07): si se captura, debe ser válido.
        if (!telefono.isEmpty() && !telefono.matches("\\+?\\d{10,13}")) {
            throw new DatosInvalidosException("El teléfono debe tener de 10 a 13 dígitos (o dejarse vacío)");
        }
        try {
            ServicioContrasenas.validarPolitica(solicitud.contrasena());
        } catch (IllegalArgumentException e) {
            throw new DatosInvalidosException(e.getMessage());
        }
        if (clientes.buscarPorCorreo(correo).isPresent()) {
            throw new ReglaNegocioException("Ya existe un cliente con ese correo");
        }
        ClienteLealtad cliente = new ClienteLealtad(clientes.siguienteId(), nombre, correo, telefono,
                contrasenas.calcularHash(solicitud.contrasena()), 0);
        clientes.guardar(cliente);
        return Mapeadores.perfil(cliente);
    }

    /**
     * RF-09: consulta el perfil de un cliente por id o por correo.
     *
     * @param criterio id ("C-0001") o correo
     * @return el perfil
     */
    public PerfilClienteDTO consultarCliente(String criterio) {
        String valor = texto(criterio);
        if (valor.contains("@")) {
            return clientes.buscarPorCorreo(valor).map(Mapeadores::perfil)
                    .orElseThrow(() -> new NoEncontradoException("No hay un cliente con ese correo"));
        }
        return Mapeadores.perfil(buscarCliente(valor));
    }

    // ------------------------------------------------------------------ reportes

    /**
     * RF-11: reporte de ventas de hoy (el proxy exige rol de gerente).
     *
     * @param solicitante empleado con sesión
     * @return el reporte
     */
    public ReporteDTO reporteDeHoy(Empleado solicitante) {
        return Mapeadores.reporte(reportes.ventasDelDia(solicitante, LocalDate.now(reloj)));
    }

    // ------------------------------------------------------------------ auxiliares

    /**
     * Busca un cliente validando el formato del id.
     *
     * @param id id
     * @return el cliente
     */
    private ClienteLealtad buscarCliente(String id) {
        if (!ID_CLIENTE.matcher(id).matches()) {
            throw new DatosInvalidosException("El id de cliente debe tener el formato C-0000");
        }
        return clientes.buscar(id).orElseThrow(() -> new NoEncontradoException("No existe el cliente " + id));
    }

    /**
     * Busca un pedido validando el formato del id.
     *
     * @param id id
     * @return el pedido
     */
    private Pedido buscarPedido(String id) {
        if (id == null || !ID_PEDIDO.matcher(id).matches()) {
            throw new DatosInvalidosException("El id de pedido debe tener el formato P-0000");
        }
        return pedidos.buscar(id).orElseThrow(() -> new NoEncontradoException("No existe el pedido " + id));
    }

    /**
     * Texto recortado; {@code null} se toma como vacío.
     *
     * @param valor texto
     * @return texto sin espacios al inicio ni al final
     */
    private static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
