package fabricas;

import modelo.Cliente;
import modelo.Pedido;
import modelo.PedidoDomicilio;
import observadores.PedidoObserver;

import java.util.List;

public class PedidoDomicilioFactory extends PedidoFactory {
    private final double costoEnvio;

    public PedidoDomicilioFactory(List<PedidoObserver> observadores, double costoEnvio) {
        super(observadores);
        this.costoEnvio = costoEnvio;
    }

    @Override protected Pedido crearPedido(Cliente cliente) {
        return new PedidoDomicilio(cliente, costoEnvio);
    }
}
