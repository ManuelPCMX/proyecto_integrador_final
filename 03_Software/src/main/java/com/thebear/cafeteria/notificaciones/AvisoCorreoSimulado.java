package com.thebear.cafeteria.notificaciones;

import com.thebear.cafeteria.dominio.clientes.ClienteLealtad;
import com.thebear.cafeteria.dominio.pedidos.EstadoPedido;
import com.thebear.cafeteria.dominio.pedidos.OyentePedido;
import com.thebear.cafeteria.dominio.pedidos.Pedido;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * <b>Observador</b>: "envía" un correo al cliente de lealtad cuando su pedido está listo.
 *
 * <p>El envío es <b>simulado</b>: escribe una línea en {@code correos-enviados.log} dentro de la
 * carpeta de datos. No usa red ni credenciales.</p>
 */
public final class AvisoCorreoSimulado implements OyentePedido {

    /** Archivo donde se registran los correos. */
    private final Path archivo;

    /** Busca al cliente por id. */
    private final Function<String, Optional<ClienteLealtad>> buscarCliente;

    /** Reloj. */
    private final Clock reloj;

    /**
     * Crea el aviso.
     *
     * @param archivo       archivo de bitácora de correos
     * @param buscarCliente búsqueda de clientes por id
     * @param reloj         reloj
     */
    public AvisoCorreoSimulado(Path archivo, Function<String, Optional<ClienteLealtad>> buscarCliente, Clock reloj) {
        this.archivo = Objects.requireNonNull(archivo, "Falta el archivo");
        this.buscarCliente = Objects.requireNonNull(buscarCliente, "Falta la búsqueda de clientes");
        this.reloj = Objects.requireNonNull(reloj, "Falta el reloj");
    }

    /** {@inheritDoc} */
    @Override
    public void alCambiarEstado(Pedido pedido, EstadoPedido anterior) {
        if (pedido.estado() != EstadoPedido.LISTO || pedido.clienteId() == null) {
            return;
        }
        buscarCliente.apply(pedido.clienteId()).ifPresent(cliente -> {
            String linea = Instant.now(reloj) + " | Para: " + cliente.correo() + " | Asunto: Tu pedido "
                    + pedido.id() + " está listo en la barra de The Bear" + System.lineSeparator();
            try {
                Files.createDirectories(archivo.toAbsolutePath().getParent());
                Files.writeString(archivo, linea, StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND);
            } catch (IOException e) {
                throw new UncheckedIOException("No se pudo registrar el correo simulado", e);
            }
        });
    }
}
