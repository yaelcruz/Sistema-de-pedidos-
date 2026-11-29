package fabricas;

import modelo.Cliente;
import modelo.Pedido;
import observadores.PedidoObserver;

import java.util.List;

/**
 * Factory Method: el metodo {@link #crearPedido} lo implementa cada subclase;
 * {@link #crear} fija lo comun (suscribir observadores) sin que el cliente
 * dependa de las clases concretas de pedido.
 */
public abstract class PedidoFactory {
    private final List<PedidoObserver> observadoresPorDefecto;

    protected PedidoFactory(List<PedidoObserver> observadoresPorDefecto) {
        this.observadoresPorDefecto = observadoresPorDefecto;
    }

    protected abstract Pedido crearPedido(Cliente cliente);

    public final Pedido crear(Cliente cliente) {
        Pedido pedido = crearPedido(cliente);
        observadoresPorDefecto.forEach(pedido::suscribir);
        return pedido;
    }
}
