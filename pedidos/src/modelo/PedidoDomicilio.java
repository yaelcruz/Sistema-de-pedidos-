package modelo;

/** Entrega a domicilio: suma un costo de envio fijo. */
public class PedidoDomicilio extends Pedido {
    private final double costoEnvio;

    public PedidoDomicilio(Cliente cliente, double costoEnvio) {
        super(cliente);
        this.costoEnvio = costoEnvio;
    }

    @Override protected double costoAdicional() { return costoEnvio; }
    @Override public String tipo() { return "DOMICILIO"; }
}
