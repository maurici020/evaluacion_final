package com.example.condorfc.repository;

import com.example.condorfc.model.DirectorTecnico;
import java.sql.SQLException;
import java.util.List;

public interface DirectorTecnicoDAO {
    List<DirectorTecnico> listarTodos() throws SQLException;
    void insertar(DirectorTecnico dt) throws SQLException;
}
