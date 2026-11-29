package modelo;

public record ItemPedido(Producto producto, int cantidad) {
    public double subtotal() {
        return producto.precio() * cantidad;
    }
}
