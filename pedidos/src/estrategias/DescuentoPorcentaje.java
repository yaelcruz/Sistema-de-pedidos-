package estrategias;

/** Porcentaje fijo sobre el subtotal (cupón, cliente frecuente, etc.). */
public class DescuentoPorcentaje implements DescuentoStrategy {
    private final double porcentaje;

    public DescuentoPorcentaje(double porcentaje) {
        this.porcentaje = porcentaje;
    }

    @Override public double calcular(double subtotal, int unidades) {
        return subtotal * porcentaje / 100.0;
    }

    @Override public String descripcion() { return porcentaje + "% de descuento"; }
}
