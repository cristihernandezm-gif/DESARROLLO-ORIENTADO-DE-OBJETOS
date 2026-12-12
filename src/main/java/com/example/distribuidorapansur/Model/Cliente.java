package com.example.distribuidorapansur.Model;

import com.example.distribuidorapansur.Model.Enum.TipoLocal;

public class Cliente {

    private int idCliente;
    private String rut;
    private String nombreComercial;
    private TipoLocal tipoLocal;
    private String telefono;

    public Cliente(int idCliente, String rut, String nombreComercial, TipoLocal tipoLocal, String telefono) {
        this.idCliente = idCliente;
        this.rut = rut;
        this.nombreComercial = nombreComercial;
        this.tipoLocal = tipoLocal;
        this.telefono = telefono;
    }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public String getNombreComercial() { return nombreComercial; }
    public void setNombreComercial(String nombreComercial) { this.nombreComercial = nombreComercial; }

    public TipoLocal getTipoLocal() { return tipoLocal; }
    public void setTipoLocal(TipoLocal tipoLocal) { this.tipoLocal = tipoLocal; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    @Override
    public String toString() {
        return nombreComercial + " (" + rut + ")";
    }
}
