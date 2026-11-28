package fabricas;

import modelo.Cliente;
import modelo.Pedido;
import modelo.PedidoLocal;
import observadores.PedidoObserver;

import java.util.List;

public class PedidoLocalFactory extends PedidoFactory {
    public PedidoLocalFactory(List<PedidoObserver> observadores) { super(observadores); }

    @Override protected Pedido crearPedido(Cliente cliente) {
        return new PedidoLocal(cliente);
    }
}
