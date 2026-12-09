package com.example.distribuidorapansur.Model;

public abstract class Pedido implements Despachable{

    protected String codigo;
    protected int cantidad;
    protected String prioridad;
    protected String estado;
    protected Cliente cliente;

    public Pedido(String codigo, int cantidad, String prioridad, String estado, Cliente cliente) {
        this.codigo = codigo;
        this.cantidad = cantidad;
        this.prioridad = prioridad;
        this.cliente = cliente;
        this.estado = "Registrado";
    }

    public double costoEnvio() {
        if (prioridad.equals("urgente")) {
            return 4000;
        }
        return 0;
    }

    public void avanzar() {
        if (estado.equals("Registrado")) {
            estado = "En preparacion";
        } else if (estado.equals("En preparacion")){
            estado = "En reparto";
        } else if (estado.equals("En reparto")){
            estado = "Entregado";
        }
    }

    public String getCodigo() { return codigo; }
    public int getCantidad() { return cantidad; }
    public String getPrioridad() { return prioridad; }
    public String getEstado() { return estado; }
    public Cliente getCliente() { return cliente; }
    public void setEstado(String estado) { this.estado = estado; }
    public abstract String getTipo();

}
