package com.example.condorfc.repository;

import com.example.condorfc.model.DirectorTecnico;
import com.example.condorfc.model.Futbolista;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClubRepository {
    private final FutbolistaDAO futbolistaDAO;
    private final DirectorTecnicoDAO dtDAO;

    public ClubRepository() {
        this.futbolistaDAO = new FutbolistaDAOImpl();
        this.dtDAO = new DirectorTecnicoDAOImpl();
    }

    // Aplica Regla R4: si un DT tiene 3 o más futbolistas asociados, se descuenta 10% a cada uno
    public List<Futbolista> listarFutbolistasConR4() throws SQLException {
        List<Futbolista> lista = futbolistaDAO.listarTodos();

        Map<String, Integer> conteoPorDT = new HashMap<>();
        for (Futbolista f : lista) {
            String rut = f.getDirectorTecnico().getRut();
            conteoPorDT.put(rut, conteoPorDT.getOrDefault(rut, 0) + 1);
        }

        for (Futbolista f : lista) {
            int totalDelDT = conteoPorDT.getOrDefault(f.getDirectorTecnico().getRut(), 0);
            f.setAplicaDescuentoR4(totalDelDT >= 3);
        }

        return lista;
    }

    public void registrarFutbolista(Futbolista f) throws SQLException {
        futbolistaDAO.insertar(f);
    }

    public void actualizarFutbolista(Futbolista f) throws SQLException {
        futbolistaDAO.actualizar(f);
    }

    public void eliminarFutbolista(String codigoFicha) throws SQLException {
        futbolistaDAO.eliminar(codigoFicha);
    }

    public List<DirectorTecnico> listarDirectoresTecnicos() throws SQLException {
        return dtDAO.listarTodos();
    }

    public void registrarDirectorTecnico(DirectorTecnico dt) throws SQLException {
        dtDAO.insertar(dt);
    }
}