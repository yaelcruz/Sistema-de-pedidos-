package estrategias;

/** 10% si se compran 10 o más unidades; 5% desde 5; nada por debajo. */
public class DescuentoPorVolumen implements DescuentoStrategy {
    @Override public double calcular(double subtotal, int unidades) {
        if (unidades >= 10) return subtotal * 0.10;
        if (unidades >= 5) return subtotal * 0.05;
        return 0;
    }

    @Override public String descripcion() { return "Descuento por volumen"; }
}
