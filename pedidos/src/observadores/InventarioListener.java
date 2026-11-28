package observadores;

import modelo.Estado;
import modelo.Inventario;
import modelo.ItemPedido;
import modelo.Pedido;

/** Descuenta el stock cuando el pedido se paga. */
public class InventarioListener implements PedidoObserver {
    private final Inventario inventario;

    public InventarioListener(Inventario inventario) {
        this.inventario = inventario;
    }

    @Override
    public void onEstadoCambiado(Pedido p, Estado anterior, Estado nuevo) {
        if (nuevo == Estado.PAGADO) {
            for (ItemPedido item : p.getItems()) {
                inventario.descontar(item.producto(), item.cantidad());
            }
            System.out.printf("  [Inventario] Stock actualizado por pedido #%d%n", p.getId());
        }
    }
}
