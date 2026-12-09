package com.example.distribuidorapansur.Model;

public class Pan extends Pedido{

    private String variedad;
    private String formato;

    public Pan(String codigo, int cantidad, String prioridad, Cliente cliente, String variedad, String formato) {
        super(codigo, cantidad, prioridad, cliente);
        this.variedad = variedad;
        this.formato = formato;
    }

    public double calcularCostoTotal(){
        double total = 2000 * cantidad;
        if (formato.equals("Precocido")) {
            total = total - 300;
        }
        return total + costoEnvio();
    }

    public String generarGuia(){
        return "GUIA" + codigo + " Pan " + variedad + " Total $" + (int) calcularCostoTotal();
    }
    public String getTipo( ) { return "Pan"; }
    public String getVariedad() { return variedad; }
    public String getFormato() { return formato;
    }
