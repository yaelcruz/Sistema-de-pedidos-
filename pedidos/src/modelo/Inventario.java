package modelo;

import java.util.HashMap;
import java.util.Map;

/** Stock por nombre de producto. Deliberadamente simple: no es el foco del proyecto. */
public class Inventario {
    private final Map<String, Integer> stock = new HashMap<>();

    public void agregar(Producto p, int cantidad) {
        stock.merge(p.nombre(), cantidad, Integer::sum);
    }

    public void descontar(Producto p, int cantidad) {
        int actual = stock.getOrDefault(p.nombre(), 0);
        if (actual < cantidad) {
            System.out.printf("  [Inventario] ALERTA: stock insuficiente de %s (hay %d, se piden %d)%n",
                    p.nombre(), actual, cantidad);
        }
        stock.put(p.nombre(), Math.max(0, actual - cantidad));
    }

    public int disponible(Producto p) {
        return stock.getOrDefault(p.nombre(), 0);
    }
}
