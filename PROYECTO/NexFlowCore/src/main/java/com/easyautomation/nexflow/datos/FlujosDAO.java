package com.easyautomation.nexflow.datos;

import com.easyautomation.nexflow.modelo.ErrorApp;
import com.easyautomation.nexflow.modelo.Flujo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// aqui esta todo lo de los flujos de automatizacion
public class FlujosDAO {

    public static List<Flujo> listar() throws ErrorApp {
        List<Flujo> lista = new ArrayList<>();
        try (Connection con = BaseDatos.conectar(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM flujos ORDER BY activo DESC, nombre")) {
            while (rs.next()) {
                lista.add(new Flujo(rs.getInt("id"), rs.getString("nombre"), rs.getString("descripcion"),
                        rs.getString("disparador"), rs.getInt("activo") == 1, rs.getInt("ejecuciones"),
                        rs.getString("ultima_ejecucion"), rs.getString("creado_por")));
            }
        } catch (SQLException e) {
            throw new ErrorApp("No se pudieron cargar los flujos");
        }
        return lista;
    }

    public static void crear(String nombre, String descripcion, String disparador, String creadoPor) throws ErrorApp {
        String sql = "INSERT INTO flujos (nombre, descripcion, disparador, activo, ejecuciones, creado_por) VALUES (?,?,?,1,0,?)";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, descripcion);
            ps.setString(3, disparador);
            ps.setString(4, creadoPor);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErrorApp("No se pudo crear el flujo");
        }
    }

    // aqui activo o pauso un flujo
    public static void cambiarActivo(int id, boolean activo) throws ErrorApp {
        ejecutarSql("UPDATE flujos SET activo=? WHERE id=?", activo ? 1 : 0, id, "No se pudo cambiar el estado del flujo");
    }

    // aqui simulo una ejecucion del flujo: sumo una ejecucion y guardo la fecha
    public static void ejecutar(int id) throws ErrorApp {
        String sql = "UPDATE flujos SET ejecuciones = ejecuciones + 1, ultima_ejecucion = ? WHERE id = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, BaseDatos.ahora());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErrorApp("No se pudo ejecutar el flujo");
        }
    }

    public static void eliminar(int id) throws ErrorApp {
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement("DELETE FROM flujos WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErrorApp("No se pudo eliminar el flujo");
        }
    }

    // aqui cuento flujos activos y ejecuciones totales para el inicio
    public static int[] resumen() {
        try (Connection con = BaseDatos.conectar(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(activo),0), COALESCE(SUM(ejecuciones),0), COUNT(*) FROM flujos")) {
            return new int[]{rs.getInt(1), rs.getInt(2), rs.getInt(3)};
        } catch (SQLException e) {
            return new int[]{0, 0, 0};
        }
    }

    private static void ejecutarSql(String sql, int a, int b, String error) throws ErrorApp {
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, a);
            ps.setInt(2, b);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErrorApp(error);
        }
    }
}
