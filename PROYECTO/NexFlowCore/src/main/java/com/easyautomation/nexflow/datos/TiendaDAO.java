package com.easyautomation.nexflow.datos;

import com.easyautomation.nexflow.modelo.ErrorApp;
import com.easyautomation.nexflow.modelo.Pedido;
import com.easyautomation.nexflow.modelo.Producto;
import com.easyautomation.nexflow.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// aqui esta todo lo de la tienda: productos y pedidos
public class TiendaDAO {

    public static final double IVA = 0.21;

    // aqui saco el catalogo de productos
    public static List<Producto> listarProductos() throws ErrorApp {
        List<Producto> lista = new ArrayList<>();
        try (Connection con = BaseDatos.conectar(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM productos ORDER BY categoria, precio")) {
            while (rs.next()) {
                lista.add(new Producto(rs.getInt("id"), rs.getString("nombre"), rs.getString("descripcion"),
                        rs.getString("categoria"), rs.getDouble("precio"), rs.getString("periodo")));
            }
        } catch (SQLException e) {
            throw new ErrorApp("No se pudo cargar el catalogo");
        }
        return lista;
    }

    // aqui guardo una compra: primero el pedido y luego sus lineas, todo junto (transaccion)
    public static int crearPedido(Usuario u, Map<Producto, Integer> carrito, String metodoPago) throws ErrorApp {
        if (carrito.isEmpty()) {
            throw new ErrorApp("El carrito esta vacio");
        }
        double subtotal = 0;
        for (Map.Entry<Producto, Integer> e : carrito.entrySet()) {
            subtotal += e.getKey().getPrecio() * e.getValue();
        }
        double total = Math.round(subtotal * (1 + IVA) * 100) / 100.0;

        try (Connection con = BaseDatos.conectar()) {
            con.setAutoCommit(false);
            try {
                int idPedido;
                String sql = "INSERT INTO pedidos (usuario_id, usuario_nombre, usuario_email, fecha, metodo_pago, estado, total) VALUES (?,?,?,?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, u.getId());
                    ps.setString(2, u.getNombreCompleto());
                    ps.setString(3, u.getEmail());
                    ps.setString(4, BaseDatos.ahora());
                    ps.setString(5, metodoPago);
                    ps.setString(6, "Pendiente");
                    ps.setDouble(7, total);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        idPedido = rs.getInt(1);
                    }
                }
                String sqlLinea = "INSERT INTO pedido_lineas (pedido_id, producto_id, cantidad, precio_unitario) VALUES (?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(sqlLinea)) {
                    for (Map.Entry<Producto, Integer> e : carrito.entrySet()) {
                        ps.setInt(1, idPedido);
                        ps.setInt(2, e.getKey().getId());
                        ps.setInt(3, e.getValue());
                        ps.setDouble(4, e.getKey().getPrecio());
                        ps.executeUpdate();
                    }
                }
                con.commit();
                return idPedido;
            } catch (SQLException e) {
                // si algo falla deshago todo para no dejar un pedido a medias
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new ErrorApp("No se pudo guardar el pedido");
        }
    }

    // aqui saco los pedidos: los de un usuario o todos si usuarioId es null
    public static List<Pedido> listarPedidos(String usuarioId) throws ErrorApp {
        List<Pedido> lista = new ArrayList<>();
        String sql = "SELECT p.*, GROUP_CONCAT(l.cantidad || ' x ' || pr.nombre, ', ') AS resumen "
                + "FROM pedidos p JOIN pedido_lineas l ON l.pedido_id = p.id JOIN productos pr ON pr.id = l.producto_id "
                + (usuarioId == null ? "" : "WHERE p.usuario_id = ? ")
                + "GROUP BY p.id ORDER BY p.id DESC";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (usuarioId != null) {
                ps.setString(1, usuarioId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Pedido(rs.getInt("id"), rs.getString("usuario_nombre"), rs.getString("usuario_email"),
                            rs.getString("fecha"), rs.getString("metodo_pago"), rs.getString("estado"),
                            rs.getDouble("total"), rs.getString("resumen")));
                }
            }
        } catch (SQLException e) {
            throw new ErrorApp("No se pudieron cargar los pedidos");
        }
        return lista;
    }

    // aqui un trabajador cambia el estado del pedido (Pendiente, En proceso, Completado, Cancelado)
    public static void cambiarEstado(int idPedido, String estado) throws ErrorApp {
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement("UPDATE pedidos SET estado=? WHERE id=?")) {
            ps.setString(1, estado);
            ps.setInt(2, idPedido);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErrorApp("No se pudo cambiar el estado del pedido");
        }
    }

    // aqui cuento pedidos para las tarjetas de la pantalla de inicio
    public static int contarPedidos(String usuarioId, String estado) {
        String sql = "SELECT COUNT(*) FROM pedidos WHERE 1=1"
                + (usuarioId == null ? "" : " AND usuario_id = ?")
                + (estado == null ? "" : " AND estado = ?");
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            if (usuarioId != null) ps.setString(i++, usuarioId);
            if (estado != null) ps.setString(i, estado);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            return 0;
        }
    }
}
