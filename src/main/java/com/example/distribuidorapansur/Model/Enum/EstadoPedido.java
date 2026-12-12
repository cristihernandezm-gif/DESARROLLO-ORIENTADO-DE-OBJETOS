package com.example.distribuidorapansur.Model.Enum;

public enum EstadoPedido {
    REGISTRADO("Registrado"),
    EN_PREPARACION("En preparación"),
    EN_REPARTO("En reparto"),
    ENTREGADO("Entregado");

    private final String etiqueta;
    EstadoPedido(String etiqueta) { this.etiqueta = etiqueta; }

    public EstadoPedido siguiente() {
        return switch (this) {
            case REGISTRADO -> EN_PREPARACION;
            case EN_PREPARACION -> EN_REPARTO;
            case EN_REPARTO -> ENTREGADO;
            case ENTREGADO -> null;
        };
    }

    @Override public String toString() { return etiqueta; }
}