package com.example.distribuidorapansur.Model;

import com.example.distribuidorapansur.Model.Enum.CategoriaReposteria;
import com.example.distribuidorapansur.Model.Enum.EstadoPedido;
import com.example.distribuidorapansur.Model.Enum.PrioridadDespacho;

public abstract class PedidoReposteria extends Pedido {
    private static final double PRECIO_POR_BANDEJA = 15000.0;
    private static final double RECARGO_CADENA_FRIO = 5000.0;

    private CategoriaReposteria categoria;
    private boolean requiereCadenaFrio;

    public PedidoReposteria(int idPedido, String codigo, int cantidad, PrioridadDespacho prioridad,
                            EstadoPedido estado, Cliente cliente, CategoriaReposteria categoria, boolean requiereCadenaFrio) {
        super(idPedido, codigo, cantidad, prioridad, estado, cliente);
        this.categoria = categoria;
        this.requiereCadenaFrio = requiereCadenaFrio;
    }

    public CategoriaReposteria getCategoria() { return categoria; }
    public void setCategoria(CategoriaReposteria categoria) { this.categoria = categoria; }

    public boolean isRequiereCadenaFrio() { return requiereCadenaFrio; }
    public void setRequiereCadenaFrio(boolean requiereCadenaFrio) { this.requiereCadenaFrio = requiereCadenaFrio; }

    @Override
    public String getTipoPedido() {
        return "REPOSTERIA";
    }

    @Override
    public String getDetalleEspecifico() {
        return categoria + (requiereCadenaFrio ? " (Con cadena de frío)" : " (Sin cadena de frío)");
    }

    @Override
    public double calcularCostoEnvio() {
        double subtotal = PRECIO_POR_BANDEJA * getCantidad();
        if (requiereCadenaFrio) {
            subtotal += RECARGO_CADENA_FRIO;
        }
        return subtotal + calcularRecargoUrgencia();
    }

    @Override
    public String generarDetalleGuia() {
        return String.format(
                "GUÍA DE DESPACHO %s | Cliente: %s (%s)\nProducto: %d unid./bandejas de %s\nPrioridad: %s | Estado: %s\nTotal a cobrar: $%,.0f",
                getCodigo(), getCliente().getNombreComercial(), getCliente().getTipoLocal(),
                getCantidad(), getDetalleEspecifico(), getPrioridad(), getEstado(), calcularCostoEnvio()
        );
    }
}
