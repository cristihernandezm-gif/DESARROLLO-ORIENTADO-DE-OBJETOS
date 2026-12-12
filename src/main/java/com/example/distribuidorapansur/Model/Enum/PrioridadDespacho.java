package com.example.distribuidorapansur.Model.Enum;

public enum PrioridadDespacho {
    NORMAL("Normal"),
    URGENTE("Urgente");

    private final String etiqueta;
    PrioridadDespacho(String etiqueta) { this.etiqueta = etiqueta; }
    @Override
    public String toString() { return etiqueta; }
}

