package com.easyautomation.nexflow.datos;

import com.easyautomation.nexflow.modelo.ErrorApp;
import com.easyautomation.nexflow.modelo.Perfil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// aqui guardo y leo el perfil personalizado (foto, alias, estado...) en la tabla perfiles de SQLite
// va por el id del usuario, asi funciona igual en modo local y en modo Firebase
public class PerfilDAO {

    // aqui leo el perfil; si el usuario aun no tiene, devuelvo uno vacio
    public static Perfil cargar(String usuarioId) {
        Perfil p = new Perfil(usuarioId);
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM perfiles WHERE usuario_id = ?")) {
            ps.setString(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    p.setAlias(rs.getString("alias"));
                    p.setEstado(rs.getString("estado"));
                    p.setMensaje(rs.getString("mensaje"));
                    p.setSobreMi(rs.getString("sobre_mi"));
                    p.setColor(rs.getInt("color"));
                    p.setFoto(rs.getBytes("foto"));
                }
            }
        } catch (SQLException e) {
            System.out.println("No se pudo leer el perfil: " + e.getMessage());
        }
        return p;
    }

    // aqui guardo el perfil (si ya existe lo sustituyo)
    public static void guardar(Perfil p) throws ErrorApp {
        String sql = "INSERT OR REPLACE INTO perfiles (usuario_id, alias, estado, mensaje, sobre_mi, color, foto) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getUsuarioId());
            ps.setString(2, p.getAlias());
            ps.setString(3, p.getEstado());
            ps.setString(4, p.getMensaje());
            ps.setString(5, p.getSobreMi());
            ps.setInt(6, p.getColor());
            ps.setBytes(7, p.getFoto());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErrorApp("No se pudo guardar el perfil");
        }
    }
}
