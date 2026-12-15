package com.easyautomation.nexflow.datos;

import com.easyautomation.nexflow.modelo.ErrorApp;
import com.easyautomation.nexflow.modelo.Rol;
import com.easyautomation.nexflow.modelo.Usuario;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

// aqui guardo los usuarios en la base de datos SQLite
// las contrasenas NUNCA se guardan tal cual, se guarda su hash BCrypt
public class UsuariosLocal implements RepositorioUsuarios {

    // aqui cuento los fallos de login para bloquear tras 5 intentos
    private static final int MAX_INTENTOS = 5;
    private static final long SEGUNDOS_BLOQUEO = 60;
    private final Map<String, Integer> fallos = new HashMap<>();
    private final Map<String, Long> bloqueadoHasta = new HashMap<>();

    public UsuariosLocal() throws SQLException {
        crearUsuariosDePrueba();
    }

    @Override
    public Usuario registrar(Usuario datos, String password) throws ErrorApp {
        String email = datos.getEmail().trim().toLowerCase();
        // aqui compruebo que el correo no este repetido
        if (buscarPorEmail(email) != null) {
            throw new ErrorApp("Ya existe una cuenta con ese correo");
        }
        datos.setId(UUID.randomUUID().toString());
        datos.setEmail(email);
        datos.setRol(Rol.CLIENTE);
        datos.setFechaAlta(BaseDatos.ahora());
        insertar(datos, BCrypt.hashpw(password, BCrypt.gensalt(10)));
        return datos;
    }

    @Override
    public Usuario login(String email, String password) throws ErrorApp {
        email = email.trim().toLowerCase();
        // aqui miro si el correo esta bloqueado por muchos intentos
        Long hasta = bloqueadoHasta.get(email);
        if (hasta != null && hasta > System.currentTimeMillis()) {
            long seg = (hasta - System.currentTimeMillis()) / 1000 + 1;
            throw new ErrorApp("Demasiados intentos fallidos, espera " + seg + " segundos");
        }
        String hash = buscarHash(email);
        // aqui comparo la contrasena con el hash (mismo mensaje si falla el correo o la clave)
        if (hash == null || !BCrypt.checkpw(password, hash)) {
            int n = fallos.getOrDefault(email, 0) + 1;
            fallos.put(email, n);
            if (n >= MAX_INTENTOS) {
                bloqueadoHasta.put(email, System.currentTimeMillis() + SEGUNDOS_BLOQUEO * 1000);
                fallos.remove(email);
                throw new ErrorApp("Has fallado " + MAX_INTENTOS + " veces, cuenta bloqueada " + SEGUNDOS_BLOQUEO + " segundos");
            }
            throw new ErrorApp("Correo o contrasena incorrectos (intento " + n + " de " + MAX_INTENTOS + ")");
        }
        fallos.remove(email);
        return buscarPorEmail(email);
    }

    @Override
    public void actualizarPerfil(Usuario u) throws ErrorApp {
        // aqui compruebo que el nuevo correo no lo tenga otro usuario
        Usuario otro = buscarPorEmail(u.getEmail().trim().toLowerCase());
        if (otro != null && !otro.getId().equals(u.getId())) {
            throw new ErrorApp("Ese correo ya lo usa otra cuenta");
        }
        String sql = "UPDATE usuarios SET nombre=?, apellidos=?, email=?, telefono=?, empresa=? WHERE id=?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getApellidos());
            ps.setString(3, u.getEmail().trim().toLowerCase());
            ps.setString(4, u.getTelefono());
            ps.setString(5, u.getEmpresa());
            ps.setString(6, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErrorApp("No se pudieron guardar los cambios del perfil");
        }
    }

    @Override
    public void cambiarPassword(Usuario u, String actual, String nueva) throws ErrorApp {
        String hash = buscarHash(u.getEmail());
        // aqui obligo a poner la contrasena actual para que nadie la cambie sin saberla
        if (hash == null || !BCrypt.checkpw(actual, hash)) {
            throw new ErrorApp("La contrasena actual no es correcta");
        }
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement("UPDATE usuarios SET password_hash=? WHERE id=?")) {
            ps.setString(1, BCrypt.hashpw(nueva, BCrypt.gensalt(10)));
            ps.setString(2, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErrorApp("No se pudo cambiar la contrasena");
        }
    }

    @Override
    public List<Usuario> listar() throws ErrorApp {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios ORDER BY rol, nombre";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(leer(rs));
            }
        } catch (SQLException e) {
            throw new ErrorApp("No se pudo cargar la lista de usuarios");
        }
        return lista;
    }

    @Override
    public void eliminar(String id) throws ErrorApp {
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement("DELETE FROM usuarios WHERE id=?")) {
            ps.setString(1, id);
            if (ps.executeUpdate() == 0) {
                throw new ErrorApp("Ese usuario ya no existe");
            }
        } catch (SQLException e) {
            throw new ErrorApp("No se pudo eliminar el usuario");
        }
    }

    @Override
    public void cambiarRol(String id, Rol rol) throws ErrorApp {
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement("UPDATE usuarios SET rol=? WHERE id=?")) {
            ps.setString(1, rol.name());
            ps.setString(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErrorApp("No se pudo cambiar el rol");
        }
    }

    @Override
    public void cerrarSesion() {
        // en modo local no hay tokens que borrar
    }

    @Override
    public String descripcion() {
        return "SQLite local (BCrypt)";
    }

    @Override
    public boolean permiteCambiarEmail() {
        return true;
    }

    // ---------- metodos de ayuda ----------

    // aqui busco un usuario por su correo (null si no existe)
    private Usuario buscarPorEmail(String email) throws ErrorApp {
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement("SELECT * FROM usuarios WHERE email=?")) {
            ps.setString(1, email.toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        } catch (SQLException e) {
            throw new ErrorApp("Error al leer la base de datos");
        }
    }

    // aqui saco solo el hash de la contrasena (nunca sale de esta clase)
    private String buscarHash(String email) throws ErrorApp {
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement("SELECT password_hash FROM usuarios WHERE email=?")) {
            ps.setString(1, email.toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new ErrorApp("Error al leer la base de datos");
        }
    }

    // aqui convierto una fila de la tabla en un objeto Usuario
    private Usuario leer(ResultSet rs) throws SQLException {
        return new Usuario(rs.getString("id"), rs.getString("nombre"), rs.getString("apellidos"),
                rs.getString("email"), rs.getString("telefono"), rs.getString("empresa"),
                Rol.desdeTexto(rs.getString("rol")), rs.getString("fecha_alta"));
    }

    private void insertar(Usuario u, String hash) throws ErrorApp {
        String sql = "INSERT INTO usuarios (id, nombre, apellidos, email, telefono, empresa, rol, password_hash, fecha_alta) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getId());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getApellidos());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getTelefono());
            ps.setString(6, u.getEmpresa());
            ps.setString(7, u.getRol().name());
            ps.setString(8, hash);
            ps.setString(9, u.getFechaAlta());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErrorApp("No se pudo crear la cuenta");
        }
    }

    // aqui creo los usuarios de prueba de cada rol si la tabla esta vacia
    private void crearUsuariosDePrueba() throws SQLException {
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM usuarios");
             ResultSet rs = ps.executeQuery()) {
            if (rs.getInt(1) > 0) {
                return;
            }
        }
        for (String[] p : UsuariosPrueba.LISTA) {
            Usuario u = new Usuario(p[0], p[1], p[2], p[3], p[5], "EasyAutomation", Rol.desdeTexto(p[6]), BaseDatos.ahora());
            if (u.getRol() == Rol.CLIENTE) {
                u.setEmpresa("Distribuciones Norte SL");
            }
            try {
                insertar(u, BCrypt.hashpw(p[4], BCrypt.gensalt(10)));
            } catch (ErrorApp e) {
                System.out.println("No se pudo crear el usuario de prueba " + p[3]);
            }
        }
    }
}
