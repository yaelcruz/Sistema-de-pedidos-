import estrategias.DescuentoPorVolumen;
import estrategias.DescuentoPorcentaje;
import fabricas.PedidoDomicilioFactory;
import fabricas.PedidoFactory;
import fabricas.PedidoLocalFactory;
import modelo.Cliente;
import modelo.Estado;
import modelo.Inventario;
import modelo.Pedido;
import modelo.Producto;
import observadores.InventarioListener;
import observadores.NotificadorCliente;
import observadores.PedidoObserver;

import java.util.List;

/** Demo con valores predefinidos (la version anterior de Main). */
public class Demo {
    public static void ejecutar() {
        // Catalogo e inventario
        Producto cemento = new Producto("Bulto de cemento", 32000);
        Producto alambre = new Producto("Rollo de alambre", 18500);
        Inventario inventario = new Inventario();
        inventario.agregar(cemento, 40);
        inventario.agregar(alambre, 15);

        // Observadores compartidos por todas las fabricas
        List<PedidoObserver> observadores = List.of(
                new NotificadorCliente(),
                new InventarioListener(inventario));

        PedidoFactory local = new PedidoLocalFactory(observadores);
        PedidoFactory domicilio = new PedidoDomicilioFactory(observadores, 12000);

        // Pedido 1: local, descuento por volumen
        Pedido p1 = local.crear(new Cliente("Ana", "ana@mail.com"));
        p1.agregarItem(cemento, 10);
        p1.setDescuento(new DescuentoPorVolumen());
        imprimir(p1);
        avanzar(p1);

        // Pedido 2: domicilio, cupon del 15%
        Pedido p2 = domicilio.crear(new Cliente("Luis", "luis@mail.com"));
        p2.agregarItem(alambre, 3);
        p2.agregarItem(cemento, 2);
        p2.setDescuento(new DescuentoPorcentaje(15));
        imprimir(p2);
        avanzar(p2);

        // Transicion invalida: debe fallar
        try {
            p2.cambiarEstado(Estado.CANCELADO);
        } catch (IllegalStateException e) {
            System.out.println("\nError esperado: " + e.getMessage());
        }

        System.out.println("\nStock final cemento: " + inventario.disponible(cemento));
        System.out.println("Stock final alambre: " + inventario.disponible(alambre));
    }

    private static void imprimir(Pedido p) {
        System.out.printf("%nPedido #%d (%s) de %s%n", p.getId(), p.tipo(), p.getCliente().nombre());
        System.out.printf("  Subtotal: $%,.0f | Total: $%,.0f%n", p.subtotal(), p.total());
    }

    private static void avanzar(Pedido p) {
        p.cambiarEstado(Estado.PAGADO);
        p.cambiarEstado(Estado.ENVIADO);
        p.cambiarEstado(Estado.ENTREGADO);
    }
}
