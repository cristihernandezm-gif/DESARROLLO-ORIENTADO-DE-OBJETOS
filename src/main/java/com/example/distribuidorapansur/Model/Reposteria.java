package com.example.distribuidorapansur.Model;

public class Reposteria extends Pedido {

    private Reposteria(String codigo, int cantidad, String prioridad, Cliente cliente, String categoria, boolean frio) {
        super(codigo, cantidad, prioridad, cliente);
        this.categoria = categoria;
        this.frio = frio;
    }

    public double calcularCostoTotal(){
        double total = 15000 * cantidad;
        if (frio) {
            total = total + 5000;
        }
        return total + costoEnvio();
    }

    public String generarGuia() {
        return "GUIA " + codigo + "Reposteria " + categoria + " Total $" + (int) calcularCostoTotal();
    }
    public String getTipo() { return "Reposteria"; }
    public String getCategoria() { return categoria; }
    public boolean isFrio() { return frio; }

}
