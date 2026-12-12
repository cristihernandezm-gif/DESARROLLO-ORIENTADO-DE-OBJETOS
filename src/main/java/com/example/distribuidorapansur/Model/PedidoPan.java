package com.example.distribuidorapansur.Model;

import com.example.distribuidorapansur.Model.Enum.EstadoPedido;
import com.example.distribuidorapansur.Model.Enum.FormatoPan;
import com.example.distribuidorapansur.Model.Enum.PrioridadDespacho;
import com.example.distribuidorapansur.Model.Enum.VariedadPan;

public abstract class PedidoPan extends Pedido {
    private static final double PRECIO_BASE_KILO = 2000.0;
    private static final double DESCUENTO_PRECOCIDO_KILO = 300.0;

    private VariedadPan variedad;
    private FormatoPan formato;

    public PedidoPan(int idPedido, String codigo, int cantidad, PrioridadDespacho prioridad,
                     EstadoPedido estado, Cliente cliente, VariedadPan variedad, FormatoPan formato) {
        super(idPedido, codigo, cantidad, prioridad, estado, cliente);
        this.variedad = variedad;
        this.formato = formato;
    }

    public VariedadPan getVariedad() { return variedad; }
    public void setVariedad(VariedadPan variedad) { this.variedad = variedad; }

    public FormatoPan getFormato() { return formato; }
    public void setFormato(FormatoPan formato) { this.formato = formato; }

    @Override
    public String getTipoPedido() {
        return "PAN";
    }

    @Override
    public String getDetalleEspecifico() {
        return variedad + " - " + formato;
    }

    @Override
    public double calcularCostoEnvio() {
        double precioPorKilo = (formato == FormatoPan.PRECOCIDO)
                ? (PRECIO_BASE_KILO - DESCUENTO_PRECOCIDO_KILO)
                : PRECIO_BASE_KILO;
        return (precioPorKilo * getCantidad()) + calcularRecargoUrgencia();
    }

    @Override
    public String generarDetalleGuia() {
        return String.format(
                "GUÍA DE DESPACHO %s | Cliente: %s (%s)\nProducto: %d kg de Pan %s\nPrioridad: %s | Estado: %s\nTotal a cobrar: $%,.0f",
                getCodigo(), getCliente().getNombreComercial(), getCliente().getTipoLocal(),
                getCantidad(), getDetalleEspecifico(), getPrioridad(), getEstado(), calcularCostoEnvio()
        );
    }
}
