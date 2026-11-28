package estrategias;

public class SinDescuento implements DescuentoStrategy {
    @Override public double calcular(double subtotal, int unidades) { return 0; }
    @Override public String descripcion() { return "Sin descuento"; }
}
