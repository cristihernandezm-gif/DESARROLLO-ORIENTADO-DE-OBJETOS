package com.example.distribuidorapansur.Model;

import com.example.distribuidorapansur.Model.Enum.EstadoPedido;
import com.example.distribuidorapansur.Model.Enum.PrioridadDespacho;

public abstract class Pedido implements Despachable {
    public static final double RECARGO_URGENTE = 4000.0;

    private int idPedido;
    private String codigo;
    private int cantidad;
    private PrioridadDespacho prioridad;
    private EstadoPedido estado;
    private Cliente cliente; // Colaboración entre objetos (IE 1.3.1)

    public Pedido(int idPedido, String codigo, int cantidad, PrioridadDespacho prioridad, EstadoPedido estado, Cliente cliente) {
        this.idPedido = idPedido;
        this.codigo = codigo;
        this.cantidad = cantidad;
        this.prioridad = prioridad;
        this.estado = estado;
        this.cliente = cliente;
    }

    protected double calcularRecargoUrgencia() {
        return prioridad == PrioridadDespacho.URGENTE ? RECARGO_URGENTE : 0.0;
    }

    // Sobrecarga de metodo (IE 1.2.1): permite obtener el costo con un porcentaje de descuento promocional
    public double calcularCostoEnvio(double porcentajeDescuento) {
        double costoTotal = calcularCostoEnvio();
        if (porcentajeDescuento <= 0 || porcentajeDescuento > 100) {
            return costoTotal;
        }
        return costoTotal - (costoTotal * (porcentajeDescuento / 100.0));
    }

    public abstract String getTipoPedido();
    public abstract String getDetalleEspecifico();

    public int getIdPedido() { return idPedido; }
    public void setIdPedido(int idPedido) { this.idPedido = idPedido; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public PrioridadDespacho getPrioridad() { return prioridad; }
    public void setPrioridad(PrioridadDespacho prioridad) { this.prioridad = prioridad; }

    public EstadoPedido getEstado() { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public abstract String generarDetalleGuia();
}
