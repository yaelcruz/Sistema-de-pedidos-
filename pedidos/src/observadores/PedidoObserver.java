package observadores;

import modelo.Estado;
import modelo.Pedido;

/** Observer: reacciona a los cambios de estado de un pedido. */
public interface PedidoObserver {
    void onEstadoCambiado(Pedido pedido, Estado anterior, Estado nuevo);
}
