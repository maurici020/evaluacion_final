package com.example.condorfc.model;

import java.time.LocalDate;

public class JugadorProfesional extends Futbolista {
    private int sueldoBase;       // Entre 500.000 y 15.000.000 CLP
    private int golesAsistencias; // Entre 0 y 50

    public JugadorProfesional(String codigoFicha, String nombreCompleto, int edad, int dorsal,
                              String estado, LocalDate fechaIngreso, DirectorTecnico directorTecnico,
                              int sueldoBase, int golesAsistencias) {
        super(codigoFicha, nombreCompleto, edad, dorsal, estado, fechaIngreso, directorTecnico);
        this.sueldoBase = sueldoBase;
        this.golesAsistencias = golesAsistencias;
    }

    public JugadorProfesional(String codigoFicha, String nombreCompleto, int edad, int dorsal, String estado, LocalDate fechaIngreso, DirectorTecnico directorTecnico) {
        super(codigoFicha, nombreCompleto, edad, dorsal, estado, fechaIngreso, directorTecnico);
    }

    public JugadorProfesional() {
    }

    public int getSueldoBase() { return sueldoBase; }
    public void setSueldoBase(int sueldoBase) { this.sueldoBase = sueldoBase; }

    public int getGolesAsistencias() { return golesAsistencias; }
    public void setGolesAsistencias(int golesAsistencias) { this.golesAsistencias = golesAsistencias; }

    @Override
    public int calcularRemuneracionBase() {
        return sueldoBase + (golesAsistencias * 80000);
    }

    @Override
    public String getTipoContrato() {
        return "Profesional";
    }


}