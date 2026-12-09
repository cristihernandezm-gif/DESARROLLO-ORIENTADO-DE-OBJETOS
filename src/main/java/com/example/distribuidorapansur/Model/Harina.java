package com.example.distribuidorapansur.Model;

public class Harina extends Pedido{

    private String tipoHarina;
    private double peso;

    public Harina(String codigo, int cantidad, String prioridad, Cliente cliente, String tipoHarina, double peso) {
        super(codigo, cantidad, prioridad, cliente);
        this.tipoHarina = tipoHarina;
        this.peso = peso;
    }

    public double calcularCostoTotal() {
        double total = 1200 * peso * cantidad;
        if (tipoHarina.equals("Fuerza")) {
            total = total + 3000;
        }
        return total + costoEnvio();
    }

    public String generarGuia() {
        return "GUIA " + codigo + "Harina " + tipoHarina + " Total $" + (int) calcularCostoTotal();
    }

    public String getTipo() { return "Harina"; }
    public String getTipoHarina(){ return tipoHarina; }
    public double getPeso() { return peso; }
}
