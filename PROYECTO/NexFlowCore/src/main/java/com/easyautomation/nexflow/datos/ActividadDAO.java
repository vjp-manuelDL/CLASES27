package com.easyautomation.nexflow.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// aqui apunto todo lo importante que pasa en la app (quien hizo que y cuando)
// el administrador lo ve en la seccion Actividad
public class ActividadDAO {

    public static void registrar(String usuario, String accion) {
        String sql = "INSERT INTO actividad (fecha, usuario, accion) VALUES (?,?,?)";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, BaseDatos.ahora());
            ps.setString(2, usuario);
            ps.setString(3, accion);
            ps.executeUpdate();
        } catch (SQLException e) {
            // si no se puede apuntar no paro la app, solo lo saco por consola
            System.out.println("No se pudo registrar la actividad: " + accion);
        }
    }

    // aqui las ultimas acciones de un usuario que contienen un texto (por ejemplo "Inicio de sesion")
    public static List<String[]> deUsuario(String usuario, String contiene, int cuantas) {
        List<String[]> lista = new ArrayList<>();
        String sql = "SELECT fecha, accion FROM actividad WHERE usuario = ? AND accion LIKE ? ORDER BY id DESC LIMIT ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, "%" + contiene + "%");
            ps.setInt(3, cuantas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new String[]{rs.getString(1), rs.getString(2)});
                }
            }
        } catch (SQLException e) {
            System.out.println("No se pudo leer la actividad del usuario");
        }
        return lista;
    }

    // aqui saco las ultimas acciones (fecha, usuario, accion)
    public static List<String[]> ultimas(int cuantas) {
        List<String[]> lista = new ArrayList<>();
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT fecha, usuario, accion FROM actividad ORDER BY id DESC LIMIT ?")) {
            ps.setInt(1, cuantas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new String[]{rs.getString(1), rs.getString(2), rs.getString(3)});
                }
            }
        } catch (SQLException e) {
            System.out.println("No se pudo leer la actividad");
        }
        return lista;
    }
}
