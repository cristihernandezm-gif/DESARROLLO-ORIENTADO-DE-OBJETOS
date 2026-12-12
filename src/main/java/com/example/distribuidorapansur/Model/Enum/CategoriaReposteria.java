package com.example.distribuidorapansur.Model.Enum;

public enum CategoriaReposteria {
    TORTAS("Tortas"),
    PASTELES("Pasteles"),
    FACTURAS("Facturas");

    private final String etiqueta;
    CategoriaReposteria(String etiqueta) { this.etiqueta = etiqueta; }
    @Override public String toString() { return etiqueta; }
}
