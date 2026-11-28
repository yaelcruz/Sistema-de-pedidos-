package modelo;

/** Ciclo de vida de un pedido. */
public enum Estado {
    CREADO, PAGADO, ENVIADO, ENTREGADO, CANCELADO;

    /** Transiciones permitidas: evita saltos absurdos (p. ej. CREADO -> ENTREGADO). */
    public boolean puedePasarA(Estado destino) {
        return switch (this) {
            case CREADO -> destino == PAGADO || destino == CANCELADO;
            case PAGADO -> destino == ENVIADO || destino == CANCELADO;
            case ENVIADO -> destino == ENTREGADO;
            case ENTREGADO, CANCELADO -> false;
        };
    }
}
