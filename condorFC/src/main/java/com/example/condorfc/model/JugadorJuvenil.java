package com.example.condorfc.model;

import java.time.LocalDate;

public class JugadorJuvenil extends Futbolista {
    private String categoriaFormativa;  // Sub-17, Sub-19, Proyección
    private int porcentajeAsistencia;   // Entre 0 y 100

    public JugadorJuvenil(String codigoFicha, String nombreCompleto, int edad, int dorsal,
                          String estado, LocalDate fechaIngreso, DirectorTecnico directorTecnico,
                          String categoriaFormativa, int porcentajeAsistencia) {
        super(codigoFicha, nombreCompleto, edad, dorsal, estado, fechaIngreso, directorTecnico);
        this.categoriaFormativa = categoriaFormativa;
        this.porcentajeAsistencia = porcentajeAsistencia;
    }

    public JugadorJuvenil(String codigoFicha, String nombreCompleto, int edad, int dorsal, String estado, LocalDate fechaIngreso, DirectorTecnico directorTecnico) {
        super(codigoFicha, nombreCompleto, edad, dorsal, estado, fechaIngreso, directorTecnico);
    }

    public JugadorJuvenil() {
    }

    public String getCategoriaFormativa() { return categoriaFormativa; }
    public void setCategoriaFormativa(String categoriaFormativa) { this.categoriaFormativa = categoriaFormativa; }

    public int getPorcentajeAsistencia() { return porcentajeAsistencia; }
    public void setPorcentajeAsistencia(int porcentajeAsistencia) { this.porcentajeAsistencia = porcentajeAsistencia; }


    @Override
    public int calcularRemuneracionBase() {
        int viatico;
        switch (categoriaFormativa) {
            case "Sub-17":
                viatico = 150000;
                break;
            case "Sub-19":
                viatico = 220000;
                break;
            case "Proyección":
                viatico = 350000;
                break;
            default:
                viatico = 0;
        }
        if (porcentajeAsistencia >= 90) {
            viatico += 50000;
        }
        return viatico;
    }

    @Override
    public String getTipoContrato() {
        return "Juvenil (" + categoriaFormativa + ")";
    }


}