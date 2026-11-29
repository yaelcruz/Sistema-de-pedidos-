package modelo;

/** Recogida en tienda: sin costo adicional. */
public class PedidoLocal extends Pedido {
    public PedidoLocal(Cliente cliente) { super(cliente); }

    @Override protected double costoAdicional() { return 0; }
    @Override public String tipo() { return "LOCAL"; }
}
