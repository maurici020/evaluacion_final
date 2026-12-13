package com.example.condorfc.model;

import java.time.LocalDate;

public abstract class Futbolista implements Convocable {
    private String codigoFicha;
    private String nombreCompleto;
    private int edad;
    private int dorsal;
    private String estado;
    private LocalDate fechaIngreso;
    private DirectorTecnico directorTecnico;
    private boolean aplicaDescuentoR4;

    public Futbolista(String codigoFicha, String nombreCompleto, int edad, int dorsal,
                      String estado, LocalDate fechaIngreso, DirectorTecnico directorTecnico) {
        this.codigoFicha = codigoFicha;
        this.nombreCompleto = nombreCompleto;
        this.edad = edad;
        this.dorsal = dorsal;
        this.estado = estado;
        this.fechaIngreso = fechaIngreso;
        this.directorTecnico = directorTecnico;
        this.aplicaDescuentoR4 = false;
    }

    public Futbolista() {
    }

    public String getCodigoFicha() { return codigoFicha; }
    public void setCodigoFicha(String codigoFicha) { this.codigoFicha = codigoFicha; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }

    public int getDorsal() { return dorsal; }
    public void setDorsal(int dorsal) { this.dorsal = dorsal; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }

    public DirectorTecnico getDirectorTecnico() { return directorTecnico; }
    public void setDirectorTecnico(DirectorTecnico directorTecnico) { this.directorTecnico = directorTecnico; }

    public boolean isAplicaDescuentoR4() { return aplicaDescuentoR4; }
    public void setAplicaDescuentoR4(boolean aplicaDescuentoR4) { this.aplicaDescuentoR4 = aplicaDescuentoR4; }

    public abstract int calcularRemuneracionBase();


    public int calcularRemuneracionMensual() {
        int base = calcularRemuneracionBase();
        if (aplicaDescuentoR4) {
            return (int) Math.round(base * 0.90);
        }
        return base;
    }


    public int calcularRemuneracionMensual(int bonoEspecial) {
        return calcularRemuneracionMensual() + bonoEspecial;
    }

    public abstract String getTipoContrato();

    @Override
    public boolean estaAptoParaJugar() {
        return !"Lesionado".equalsIgnoreCase(estado) && !"Transferido".equalsIgnoreCase(estado);
    }

    @Override
    public String generarFichaConvocatoria() {
        return String.format("Dorsal #%d | %s | %s | Remuneración: $%,d CLP | Apto: %s",
                dorsal, nombreCompleto, getTipoContrato(), calcularRemuneracionMensual(),
                estaAptoParaJugar() ? "SÍ" : "NO");
    }


}