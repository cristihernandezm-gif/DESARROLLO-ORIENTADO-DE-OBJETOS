package com.example.distribuidorapansur.Model.Enum;

public enum FormatoPan {
    FRESCO("Fresco"),
    PRECOCIDO("Precocido");

    private final String etiqueta;
    FormatoPan(String etiqueta) { this.etiqueta = etiqueta; }
    @Override public String toString() { return etiqueta; }
}
