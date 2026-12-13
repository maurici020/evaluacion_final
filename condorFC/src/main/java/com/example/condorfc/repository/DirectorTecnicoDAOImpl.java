package com.example.condorfc.repository;

import com.example.condorfc.model.DirectorTecnico;
import com.example.condorfc.utils.ConexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DirectorTecnicoDAOImpl implements DirectorTecnicoDAO {

    @Override
    public List<DirectorTecnico> listarTodos() throws SQLException {
        List<DirectorTecnico> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, licencia, telefono FROM director_tecnico ORDER BY nombre_completo";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new DirectorTecnico(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("licencia"),
                        rs.getString("telefono")
                ));
            }
        }
        return lista;
    }

    @Override
    public void insertar(DirectorTecnico dt) throws SQLException {
        String sql = "INSERT INTO director_tecnico (rut, nombre_completo, licencia, telefono) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dt.getRut());
            ps.setString(2, dt.getNombreCompleto());
            ps.setString(3, dt.getLicencia());
            ps.setString(4, dt.getTelefono());
            ps.executeUpdate();
        }
    }
}
