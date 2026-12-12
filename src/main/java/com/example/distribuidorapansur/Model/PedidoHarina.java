package com.example.distribuidorapansur.Model;

import com.example.distribuidorapansur.Model.Enum.EstadoPedido;
import com.example.distribuidorapansur.Model.Enum.PrioridadDespacho;
import com.example.distribuidorapansur.Model.Enum.TipoHarina;

public abstract class PedidoHarina extends Pedido {
    private static final double PRECIO_POR_KILO = 1200.0;
    private static final double RECARGO_HARINA_FUERZA = 3000.0;

    private TipoHarina tipoHarina;
    private int pesoSaco; // 10 a 50 kg

    public PedidoHarina(int idPedido, String codigo, int cantidad, PrioridadDespacho prioridad,
                        EstadoPedido estado, Cliente cliente, TipoHarina tipoHarina, int pesoSaco) {
        super(idPedido, codigo, cantidad, prioridad, estado, cliente);
        this.tipoHarina = tipoHarina;
        this.pesoSaco = pesoSaco;
    }

    public TipoHarina getTipoHarina() { return tipoHarina; }
    public void setTipoHarina(TipoHarina tipoHarina) { this.tipoHarina = tipoHarina; }

    public int getPesoSaco() { return pesoSaco; }
    public void setPesoSaco(int pesoSaco) { this.pesoSaco = pesoSaco; }

    @Override
    public String getTipoPedido() {
        return "HARINA";
    }

    @Override
    public String getDetalleEspecifico() {
        return "Harina " + tipoHarina + " (" + pesoSaco + " kg/saco)";
    }

    @Override
    public double calcularCostoEnvio() {
        double subtotal = PRECIO_POR_KILO * pesoSaco * getCantidad();
        if (tipoHarina == TipoHarina.FUERZA) {
            subtotal += RECARGO_HARINA_FUERZA;
        }
        return subtotal + calcularRecargoUrgencia();
    }

    @Override
    public String generarDetalleGuia() {
        return String.format(
                "GUÍA DE DESPACHO %s | Cliente: %s (%s)\nProducto: %d sacos de %s\nPrioridad: %s | Estado: %s\nTotal a cobrar: $%,.0f",
                getCodigo(), getCliente().getNombreComercial(), getCliente().getTipoLocal(),
                getCantidad(), getDetalleEspecifico(), getPrioridad(), getEstado(), calcularCostoEnvio()
        );
    }}
