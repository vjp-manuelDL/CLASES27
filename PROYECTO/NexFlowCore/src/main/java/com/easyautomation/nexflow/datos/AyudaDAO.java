package com.easyautomation.nexflow.datos;

import com.easyautomation.nexflow.modelo.ErrorApp;
import com.easyautomation.nexflow.modelo.Ticket;
import com.easyautomation.nexflow.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// aqui esta todo lo de la seccion de ayuda: los tickets de soporte
public class AyudaDAO {

    // aqui un usuario abre una consulta nueva
    public static void crearTicket(Usuario u, String asunto, String categoria, String mensaje) throws ErrorApp {
        String sql = "INSERT INTO tickets (usuario_id, usuario_nombre, asunto, categoria, mensaje, estado, fecha) VALUES (?,?,?,?,?,'Abierto',?)";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getId());
            ps.setString(2, u.getNombreCompleto());
            ps.setString(3, asunto);
            ps.setString(4, categoria);
            ps.setString(5, mensaje);
            ps.setString(6, BaseDatos.ahora());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErrorApp("No se pudo enviar la consulta");
        }
    }

    // aqui saco los tickets de un usuario o todos si usuarioId es null
    public static List<Ticket> listar(String usuarioId) throws ErrorApp {
        List<Ticket> lista = new ArrayList<>();
        String sql = "SELECT * FROM tickets " + (usuarioId == null ? "" : "WHERE usuario_id = ? ") + "ORDER BY estado, id DESC";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (usuarioId != null) {
                ps.setString(1, usuarioId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Ticket(rs.getInt("id"), rs.getString("usuario_nombre"), rs.getString("asunto"),
                            rs.getString("categoria"), rs.getString("mensaje"), rs.getString("estado"),
                            rs.getString("respuesta"), rs.getString("respondido_por"), rs.getString("fecha")));
                }
            }
        } catch (SQLException e) {
            throw new ErrorApp("No se pudieron cargar las consultas");
        }
        return lista;
    }

    // aqui un trabajador o admin responde y cierra la consulta
    public static void responder(int id, String respuesta, String quien) throws ErrorApp {
        String sql = "UPDATE tickets SET respuesta=?, respondido_por=?, estado='Respondido' WHERE id=?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, respuesta);
            ps.setString(2, quien);
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErrorApp("No se pudo guardar la respuesta");
        }
    }

    // aqui cuento tickets abiertos para la pantalla de inicio
    public static int contarAbiertos(String usuarioId) {
        String sql = "SELECT COUNT(*) FROM tickets WHERE estado = 'Abierto'" + (usuarioId == null ? "" : " AND usuario_id = ?");
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (usuarioId != null) {
                ps.setString(1, usuarioId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            return 0;
        }
    }
}
