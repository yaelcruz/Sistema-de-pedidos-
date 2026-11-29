package estrategias;

/** Strategy: una regla de descuento intercambiable. Devuelve el monto a restar. */
public interface DescuentoStrategy {
    double calcular(double subtotal, int unidades);

    String descripcion();
}
