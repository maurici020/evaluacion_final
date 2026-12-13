package com.example.condorfc.repository;

import com.example.condorfc.model.Futbolista;
import java.sql.SQLException;
import java.util.List;

public interface FutbolistaDAO {
    List<Futbolista> listarTodos() throws SQLException;
    void insertar(Futbolista futbolista) throws SQLException;
    void actualizar(Futbolista futbolista) throws SQLException;
    void eliminar(String codigoFicha) throws SQLException;
}
