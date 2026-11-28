package modelo;

import estrategias.DescuentoStrategy;
import estrategias.SinDescuento;
import observadores.PedidoObserver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pedido base. Es el "Product" del Factory Method, el "Context" del Strategy
 * y el "Subject" del Observer.
 */
public abstract class Pedido {
    private static int contador = 0;

    private final int id = ++contador;
    private final Cliente cliente;
    private final List<ItemPedido> items = new ArrayList<>();
    private final List<PedidoObserver> observadores = new ArrayList<>();
    private DescuentoStrategy descuento = new SinDescuento();
    private Estado estado = Estado.CREADO;

    protected Pedido(Cliente cliente) {
        this.cliente = cliente;
    }

    // ---- Items y cálculo (Strategy) ----

    public void agregarItem(Producto producto, int cantidad) {
        if (estado != Estado.CREADO) {
            throw new IllegalStateException(
                    "Solo se pueden agregar productos a un pedido en estado CREADO");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        items.add(new ItemPedido(producto, cantidad));
    }

    public void setDescuento(DescuentoStrategy descuento) {
        this.descuento = descuento;
    }

    public DescuentoStrategy getDescuento() {
        return descuento;
    }

    public double montoDescuento() {
        return descuento.calcular(subtotal(), unidades());
    }

    public double subtotal() {
        return items.stream().mapToDouble(ItemPedido::subtotal).sum();
    }

    public int unidades() {
        return items.stream().mapToInt(ItemPedido::cantidad).sum();
    }

    /** El pedido no sabe QUÉ descuento aplica; delega en la estrategia. */
    public double total() {
        double conDescuento = subtotal() - montoDescuento();
        return conDescuento + costoAdicional();
    }

    /** Variación por tipo de pedido (Factory Method crea la subclase adecuada). */
    protected abstract double costoAdicional();

    public abstract String tipo();

    // ---- Estado y notificaciones (Observer) ----

    public void suscribir(PedidoObserver o) {
        observadores.add(o);
    }

    public void cambiarEstado(Estado nuevo) {
        if (!estado.puedePasarA(nuevo)) {
            throw new IllegalStateException(
                    "Transición inválida: " + estado + " -> " + nuevo);
        }
        Estado anterior = estado;
        estado = nuevo;
        for (PedidoObserver o : observadores) {
            o.onEstadoCambiado(this, anterior, nuevo);
        }
    }

    public int getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Estado getEstado() { return estado; }
    public List<ItemPedido> getItems() { return Collections.unmodifiableList(items); }
}
