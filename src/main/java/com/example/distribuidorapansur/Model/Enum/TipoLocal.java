package com.example.distribuidorapansur.Model.Enum;

public enum TipoLocal {
    ALMACEN("Almacén"),
    RESTAURANTE("Restaurante"),
    CAFETERIA("Cafetería");

    private final String etiqueta;
    TipoLocal(String etiqueta) { this.etiqueta = etiqueta; }
    @Override public String toString() { return etiqueta; }
}
