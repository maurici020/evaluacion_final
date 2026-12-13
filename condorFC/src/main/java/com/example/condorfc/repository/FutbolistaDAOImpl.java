package com.example.condorfc.repository;

import com.example.condorfc.model.*;
import com.example.condorfc.utils.ConexionBD;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FutbolistaDAOImpl implements FutbolistaDAO {

    @Override
    public List<Futbolista> listarTodos() throws SQLException {
        List<Futbolista> lista = new ArrayList<>();
        String sql = "SELECT f.*, dt.nombre_completo AS dt_nombre, dt.licencia AS dt_licencia, dt.telefono AS dt_telefono " +
                "FROM futbolista f INNER JOIN director_tecnico dt ON f.rut_dt = dt.rut ORDER BY f.codigo_ficha";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                DirectorTecnico dt = new DirectorTecnico(
                        rs.getString("rut_dt"),
                        rs.getString("dt_nombre"),
                        rs.getString("dt_licencia"),
                        rs.getString("dt_telefono")
                );

                String codigo = rs.getString("codigo_ficha");
                String nombre = rs.getString("nombre_completo");
                int edad = rs.getInt("edad");
                int dorsal = rs.getInt("dorsal");
                String estado = rs.getString("estado");
                LocalDate fecha = rs.getDate("fecha_ingreso").toLocalDate();
                String tipo = rs.getString("tipo_jugador");

                if ("PROFESIONAL".equals(tipo)) {
                    lista.add(new JugadorProfesional(
                            codigo, nombre, edad, dorsal, estado, fecha, dt,
                            rs.getInt("sueldo_base"),
                            rs.getInt("goles_asistencias")
                    ));
                } else {
                    lista.add(new JugadorJuvenil(
                            codigo, nombre, edad, dorsal, estado, fecha, dt,
                            rs.getString("categoria_formativa"),
                            rs.getInt("porcentaje_asistencia")
                    ));
                }
            }
        }
        return lista;
    }

    @Override
    public void insertar(Futbolista f) throws SQLException {
        String sql = "INSERT INTO futbolista (codigo_ficha, nombre_completo, edad, dorsal, estado, fecha_ingreso, " +
                "tipo_jugador, rut_dt, sueldo_base, goles_asistencias, categoria_formativa, porcentaje_asistencia) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, f.getCodigoFicha());
            ps.setString(2, f.getNombreCompleto());
            ps.setInt(3, f.getEdad());
            ps.setInt(4, f.getDorsal());
            ps.setString(5, f.getEstado());
            ps.setDate(6, Date.valueOf(f.getFechaIngreso()));
            ps.setString(8, f.getDirectorTecnico().getRut());

            if (f instanceof JugadorProfesional) {
                JugadorProfesional jp = (JugadorProfesional) f;
                ps.setString(7, "PROFESIONAL");
                ps.setInt(9, jp.getSueldoBase());
                ps.setInt(10, jp.getGolesAsistencias());
                ps.setNull(11, Types.VARCHAR);
                ps.setNull(12, Types.INTEGER);
            } else {
                JugadorJuvenil jj = (JugadorJuvenil) f;
                ps.setString(7, "JUVENIL");
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.INTEGER);
                ps.setString(11, jj.getCategoriaFormativa());
                ps.setInt(12, jj.getPorcentajeAsistencia());
            }
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizar(Futbolista f) throws SQLException {
        String sql = "UPDATE futbolista SET nombre_completo=?, edad=?, dorsal=?, estado=?, fecha_ingreso=?, " +
                "rut_dt=?, sueldo_base=?, goles_asistencias=?, categoria_formativa=?, porcentaje_asistencia=? " +
                "WHERE codigo_ficha=?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, f.getNombreCompleto());
            ps.setInt(2, f.getEdad());
            ps.setInt(3, f.getDorsal());
            ps.setString(4, f.getEstado());
            ps.setDate(5, Date.valueOf(f.getFechaIngreso()));
            ps.setString(6, f.getDirectorTecnico().getRut());

            if (f instanceof JugadorProfesional) {
                JugadorProfesional jp = (JugadorProfesional) f;
                ps.setInt(7, jp.getSueldoBase());
                ps.setInt(8, jp.getGolesAsistencias());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
            } else {
                JugadorJuvenil jj = (JugadorJuvenil) f;
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.INTEGER);
                ps.setString(9, jj.getCategoriaFormativa());
                ps.setInt(10, jj.getPorcentajeAsistencia());
            }
            ps.setString(11, f.getCodigoFicha());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(String codigoFicha) throws SQLException {
        String sql = "DELETE FROM futbolista WHERE codigo_ficha = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoFicha);
            ps.executeUpdate();
        }
    }
}
