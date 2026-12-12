package com.example.distribuidorapansur.Model.Enum;

public enum VariedadPan {
    MARRAQUETA("Marraqueta"),
    HALLULLA("Hallulla"),
    MOLDE("Molde");

    private final String etiqueta;
    VariedadPan(String etiqueta) { this.etiqueta = etiqueta; }

    @Override
    public String toString() { return etiqueta; }
}
