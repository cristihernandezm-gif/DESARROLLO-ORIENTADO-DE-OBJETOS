package com.example.distribuidorapansur.Model.Enum;

public enum TipoHarina {
    BLANCA("Blanca"),
    INTEGRAL("Integral"),
    FUERZA("Fuerza");

    private final String etiqueta;
    TipoHarina(String etiqueta) { this.etiqueta = etiqueta; }

    @Override
    public String toString() { return etiqueta; }
}
