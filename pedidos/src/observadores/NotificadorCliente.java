package observadores;

import modelo.Estado;
import modelo.Pedido;

/** Simula el envío de un correo al cliente en cada cambio de estado. */
public class NotificadorCliente implements PedidoObserver {
    @Override
    public void onEstadoCambiado(Pedido p, Estado anterior, Estado nuevo) {
        System.out.printf("  [Email a %s] Tu pedido #%d pasó de %s a %s%n",
                p.getCliente().email(), p.getId(), anterior, nuevo);
    }
}
