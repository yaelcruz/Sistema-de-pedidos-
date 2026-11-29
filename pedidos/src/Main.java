import estrategias.DescuentoPorVolumen;
import estrategias.DescuentoPorcentaje;
import estrategias.SinDescuento;
import fabricas.PedidoDomicilioFactory;
import fabricas.PedidoFactory;
import fabricas.PedidoLocalFactory;
import modelo.Cliente;
import modelo.Estado;
import modelo.Inventario;
import modelo.ItemPedido;
import modelo.Pedido;
import modelo.Producto;
import observadores.InventarioListener;
import observadores.NotificadorCliente;
import observadores.PedidoObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Aplicacion de consola interactiva del sistema de pedidos.
 * Todo (productos, pedidos, descuentos, estados) se ingresa por teclado.
 * Ejecutar con el argumento "demo" para ver la demostracion con valores fijos.
 */
public class Main {
    private static final Scanner in = new Scanner(System.in);

    private static final List<Producto> catalogo = new ArrayList<>();
    private static final List<Pedido> pedidos = new ArrayList<>();
    private static final Inventario inventario = new Inventario();
    private static final List<PedidoObserver> observadores = List.of(
            new NotificadorCliente(), new InventarioListener(inventario));

    private static double costoEnvio = 12000;
    private static PedidoFactory fabricaLocal = new PedidoLocalFactory(observadores);
    private static PedidoFactory fabricaDomicilio = new PedidoDomicilioFactory(observadores, costoEnvio);

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("demo")) {
            Demo.ejecutar();
            return;
        }
        cargarDatosIniciales();
        System.out.println("=== SISTEMA DE PEDIDOS ===");
        boolean salir = false;
        while (!salir) {
            mostrarMenu();
            int opcion = leerEntero("Opcion: ");
            try {
                switch (opcion) {
                    case 1 -> verCatalogo();
                    case 2 -> agregarProducto();
                    case 3 -> crearPedido();
                    case 4 -> agregarItemsAPedido();
                    case 5 -> elegirDescuento();
                    case 6 -> avanzarEstado();
                    case 7 -> verPedidos();
                    case 8 -> configurarEnvio();
                    case 9 -> Demo.ejecutar();
                    case 0 -> salir = true;
                    default -> System.out.println("Opcion no valida.");
                }
            } catch (IllegalStateException | IllegalArgumentException e) {
                System.out.println("  [ERROR] " + e.getMessage());
            }
        }
        System.out.println("Hasta pronto.");
    }

    // ---------------- Menu ----------------

    private static void mostrarMenu() {
        System.out.println("""

                --- MENU ---
                1. Ver catalogo e inventario
                2. Agregar producto al catalogo
                3. Crear pedido
                4. Agregar productos a un pedido
                5. Elegir descuento de un pedido
                6. Avanzar / cancelar estado de un pedido
                7. Ver pedidos
                8. Configurar costo de envio (domicilio)
                9. Ejecutar demostracion con valores fijos
                0. Salir""");
    }

    private static void cargarDatosIniciales() {
        registrar(new Producto("Bulto de cemento", 32000), 40);
        registrar(new Producto("Rollo de alambre", 18500), 15);
    }

    private static void registrar(Producto p, int stock) {
        catalogo.add(p);
        inventario.agregar(p, stock);
    }

    // ---------------- Opciones ----------------

    private static void verCatalogo() {
        System.out.println("\nCatalogo:");
        for (int i = 0; i < catalogo.size(); i++) {
            Producto p = catalogo.get(i);
            System.out.printf("  %d. %s  $%,.0f  (stock: %d)%n",
                    i + 1, p.nombre(), p.precio(), inventario.disponible(p));
        }
    }

    private static void agregarProducto() {
        String nombre = leerTexto("Nombre del producto: ");
        double precio = leerDecimal("Precio: ");
        int stock = leerEntero("Stock inicial: ");
        if (nombre.isBlank() || precio <= 0 || stock < 0) {
            throw new IllegalArgumentException("Datos invalidos: nombre, precio > 0 y stock >= 0");
        }
        registrar(new Producto(nombre, precio), stock);
        System.out.println("  [OK] Producto agregado.");
    }

    private static void crearPedido() {
        String nombre = leerTexto("Nombre del cliente: ");
        String email = leerTexto("Correo del cliente: ");
        int tipo = leerEntero("Tipo de pedido (1 = local, 2 = domicilio): ");
        Cliente cliente = new Cliente(nombre, email);
        // Factory Method: la fabrica decide que clase concreta crear.
        PedidoFactory fabrica = (tipo == 2) ? fabricaDomicilio : fabricaLocal;
        Pedido p = fabrica.crear(cliente);
        pedidos.add(p);
        System.out.printf("  [OK] Pedido #%d creado (%s).%n", p.getId(), p.tipo());
    }

    private static void agregarItemsAPedido() {
        Pedido p = elegirPedido();
        if (p == null) return;
        boolean seguir = true;
        while (seguir) {
            verCatalogo();
            int idx = leerEntero("Producto (numero, 0 para terminar): ");
            if (idx == 0) break;
            if (idx < 1 || idx > catalogo.size()) {
                System.out.println("  Producto no valido.");
                continue;
            }
            Producto prod = catalogo.get(idx - 1);
            int cant = leerEntero("Cantidad: ");
            p.agregarItem(prod, cant);
            if (cant > inventario.disponible(prod)) {
                System.out.println("  [AVISO] La cantidad supera el stock actual.");
            }
            System.out.printf("  [OK] Subtotal del pedido: $%,.0f%n", p.subtotal());
        }
    }

    private static void elegirDescuento() {
        Pedido p = elegirPedido();
        if (p == null) return;
        int op = leerEntero("Descuento (1 = ninguno, 2 = porcentaje, 3 = por volumen): ");
        // Strategy: se intercambia la regla sin tocar la clase Pedido.
        switch (op) {
            case 1 -> p.setDescuento(new SinDescuento());
            case 2 -> {
                double pct = leerDecimal("Porcentaje (0-100): ");
                if (pct < 0 || pct > 100) {
                    throw new IllegalArgumentException("El porcentaje debe estar entre 0 y 100");
                }
                p.setDescuento(new DescuentoPorcentaje(pct));
            }
            case 3 -> p.setDescuento(new DescuentoPorVolumen());
            default -> {
                System.out.println("  Opcion no valida.");
                return;
            }
        }
        System.out.printf("  [OK] %s. Total: $%,.0f%n", p.getDescuento().descripcion(), p.total());
    }

    private static void avanzarEstado() {
        Pedido p = elegirPedido();
        if (p == null) return;
        System.out.println("  Estado actual: " + p.getEstado());
        int op = leerEntero("Nuevo estado (1 = PAGADO, 2 = ENVIADO, 3 = ENTREGADO, 4 = CANCELADO): ");
        Estado nuevo = switch (op) {
            case 1 -> Estado.PAGADO;
            case 2 -> Estado.ENVIADO;
            case 3 -> Estado.ENTREGADO;
            case 4 -> Estado.CANCELADO;
            default -> null;
        };
        if (nuevo == null) {
            System.out.println("  Opcion no valida.");
            return;
        }
        // Observer: aqui se disparan las notificaciones y el descuento de stock.
        p.cambiarEstado(nuevo);
    }

    private static void verPedidos() {
        if (pedidos.isEmpty()) {
            System.out.println("\nNo hay pedidos todavia.");
            return;
        }
        for (Pedido p : pedidos) {
            System.out.printf("%nPedido #%d (%s) - %s - %s%n",
                    p.getId(), p.tipo(), p.getCliente().nombre(), p.getEstado());
            for (ItemPedido it : p.getItems()) {
                System.out.printf("   %d x %s = $%,.0f%n",
                        it.cantidad(), it.producto().nombre(), it.subtotal());
            }
            System.out.printf("   Subtotal: $%,.0f | %s: -$%,.0f | Total: $%,.0f%n",
                    p.subtotal(), p.getDescuento().descripcion(), p.montoDescuento(), p.total());
        }
    }

    private static void configurarEnvio() {
        double nuevo = leerDecimal("Nuevo costo de envio: ");
        if (nuevo < 0) throw new IllegalArgumentException("El costo no puede ser negativo");
        costoEnvio = nuevo;
        fabricaDomicilio = new PedidoDomicilioFactory(observadores, costoEnvio);
        System.out.printf("  [OK] Costo de envio: $%,.0f (aplica a pedidos nuevos)%n", costoEnvio);
    }

    // ---------------- Entrada ----------------

    private static Pedido elegirPedido() {
        if (pedidos.isEmpty()) {
            System.out.println("  No hay pedidos. Crea uno primero (opcion 3).");
            return null;
        }
        for (Pedido p : pedidos) {
            System.out.printf("  #%d  %s  %s  %s%n", p.getId(), p.tipo(), p.getCliente().nombre(), p.getEstado());
        }
        int id = leerEntero("Numero de pedido: ");
        for (Pedido p : pedidos) {
            if (p.getId() == id) return p;
        }
        System.out.println("  Pedido no encontrado.");
        return null;
    }

    private static String leerTexto(String msg) {
        System.out.print(msg);
        if (!in.hasNextLine()) { System.out.println(); System.exit(0); }
        return in.nextLine().trim();
    }

    private static int leerEntero(String msg) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(msg));
            } catch (NumberFormatException e) {
                System.out.println("  Ingresa un numero entero.");
            }
        }
    }

    private static double leerDecimal(String msg) {
        while (true) {
            try {
                return Double.parseDouble(leerTexto(msg).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("  Ingresa un numero.");
            }
        }
    }
}
