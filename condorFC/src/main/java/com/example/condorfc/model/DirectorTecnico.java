package com.example.condorfc.model;

public class DirectorTecnico {
    private String rut;
    private String nombreCompleto;
    private String licencia;
    private String telefono;

    public DirectorTecnico(String rut, String nombreCompleto, String licencia, String telefono) {
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.licencia = licencia;
        this.telefono = telefono;
    }

    public DirectorTecnico() {
    }

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getLicencia() { return licencia; }
    public void setLicencia(String licencia) { this.licencia = licencia; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}