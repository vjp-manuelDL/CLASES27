package com.easyautomation.nexflow.datos;

import com.easyautomation.nexflow.config.Config;
import com.easyautomation.nexflow.modelo.Usuario;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// aqui se gestiona la base de datos SQLite que va incluida con la app
// es un fichero (datos/nexflow.db) asi que no hay que instalar ningun servidor
public class BaseDatos {

    private static String url;

    // aqui preparo la conexion, creo las tablas y meto los datos de ejemplo
    public static void iniciar() throws SQLException {
        File fichero = new File(Config.rutaBaseDatos());
        if (fichero.getParentFile() != null) {
            fichero.getParentFile().mkdirs();
        }
        url = "jdbc:sqlite:" + fichero.getPath();
        crearTablas();
        insertarDatosIniciales();
    }

    // aqui abro una conexion nueva (se cierra sola con try-with-resources)
    public static Connection conectar() throws SQLException {
        Connection con = DriverManager.getConnection(url);
        // aqui activo las claves foraneas que en SQLite vienen apagadas
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return con;
    }

    // aqui, en modo Firebase, cada usuario tiene como id su uid de Firebase y no "u-cliente"
    // asi que paso los datos de ejemplo (consultas y pedidos) del usuario de prueba a su id real, buscando por el correo
    public static void vincularDatosDePrueba(Usuario u) {
        for (String[] f : UsuariosPrueba.LISTA) {
            if (!f[3].equalsIgnoreCase(u.getEmail()) || f[0].equals(u.getId())) {
                continue;
            }
            try (Connection c = conectar()) {
                for (String tabla : new String[]{"tickets", "pedidos"}) {
                    try (PreparedStatement ps = c.prepareStatement("UPDATE " + tabla + " SET usuario_id = ? WHERE usuario_id = ?")) {
                        ps.setString(1, u.getId());
                        ps.setString(2, f[0]);
                        ps.executeUpdate();
                    }
                }
            } catch (SQLException e) {
                System.out.println("No se pudieron vincular los datos de prueba: " + e.getMessage());
            }
        }
    }

    // aqui devuelvo la fecha de ahora en texto para guardarla
    public static String ahora() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    // aqui creo las tablas si no existen (normalizadas, cada cosa en su tabla)
    private static void crearTablas() throws SQLException {
        try (Connection con = conectar(); Statement st = con.createStatement()) {

            // usuarios del modo local (en modo firebase estan en Firestore)
            st.execute("CREATE TABLE IF NOT EXISTS usuarios ("
                    + "id TEXT PRIMARY KEY,"
                    + "nombre TEXT NOT NULL,"
                    + "apellidos TEXT,"
                    + "email TEXT NOT NULL UNIQUE,"
                    + "telefono TEXT,"
                    + "empresa TEXT,"
                    + "rol TEXT NOT NULL CHECK (rol IN ('ADMIN','TRABAJADOR','PRACTICAS','CLIENTE')),"
                    + "password_hash TEXT NOT NULL,"
                    + "fecha_alta TEXT NOT NULL)");

            // catalogo de la tienda
            st.execute("CREATE TABLE IF NOT EXISTS productos ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "nombre TEXT NOT NULL,"
                    + "descripcion TEXT,"
                    + "categoria TEXT NOT NULL,"
                    + "precio REAL NOT NULL CHECK (precio >= 0),"
                    + "periodo TEXT NOT NULL)");

            // cabecera de cada compra
            st.execute("CREATE TABLE IF NOT EXISTS pedidos ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "usuario_id TEXT NOT NULL,"
                    + "usuario_nombre TEXT NOT NULL,"
                    + "usuario_email TEXT NOT NULL,"
                    + "fecha TEXT NOT NULL,"
                    + "metodo_pago TEXT NOT NULL,"
                    + "estado TEXT NOT NULL DEFAULT 'Pendiente',"
                    + "total REAL NOT NULL)");

            // lineas de cada compra (que producto y cuantos)
            st.execute("CREATE TABLE IF NOT EXISTS pedido_lineas ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "pedido_id INTEGER NOT NULL REFERENCES pedidos(id) ON DELETE CASCADE,"
                    + "producto_id INTEGER NOT NULL REFERENCES productos(id),"
                    + "cantidad INTEGER NOT NULL CHECK (cantidad > 0),"
                    + "precio_unitario REAL NOT NULL)");

            // incidencias de la seccion de ayuda
            st.execute("CREATE TABLE IF NOT EXISTS tickets ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "usuario_id TEXT NOT NULL,"
                    + "usuario_nombre TEXT NOT NULL,"
                    + "asunto TEXT NOT NULL,"
                    + "categoria TEXT NOT NULL,"
                    + "mensaje TEXT NOT NULL,"
                    + "estado TEXT NOT NULL DEFAULT 'Abierto',"
                    + "respuesta TEXT,"
                    + "respondido_por TEXT,"
                    + "fecha TEXT NOT NULL)");

            // flujos de automatizacion (lo que vende NexFlow)
            st.execute("CREATE TABLE IF NOT EXISTS flujos ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "nombre TEXT NOT NULL,"
                    + "descripcion TEXT,"
                    + "disparador TEXT NOT NULL,"
                    + "activo INTEGER NOT NULL DEFAULT 1,"
                    + "ejecuciones INTEGER NOT NULL DEFAULT 0,"
                    + "ultima_ejecucion TEXT,"
                    + "creado_por TEXT NOT NULL)");

            // perfil personalizado de cada usuario (foto, alias, estado...) desde Ajustes > Perfil
            st.execute("CREATE TABLE IF NOT EXISTS perfiles ("
                    + "usuario_id TEXT PRIMARY KEY,"
                    + "alias TEXT,"
                    + "estado TEXT,"
                    + "mensaje TEXT,"
                    + "sobre_mi TEXT,"
                    + "color INTEGER DEFAULT -1,"
                    + "foto BLOB)");

            // registro de lo que hace cada usuario (para el administrador)
            st.execute("CREATE TABLE IF NOT EXISTS actividad ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "fecha TEXT NOT NULL,"
                    + "usuario TEXT NOT NULL,"
                    + "accion TEXT NOT NULL)");
        }
    }

    // aqui meto los productos, flujos y tickets de ejemplo la primera vez
    private static void insertarDatosIniciales() throws SQLException {
        try (Connection con = conectar()) {
            if (contar(con, "productos") == 0) {
                String sql = "INSERT INTO productos (nombre, descripcion, categoria, precio, periodo) VALUES (?,?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    producto(ps, "Plan Business", "Editor visual, conectores nativos y panel de control para un departamento", "Planes", 149, "mes");
                    producto(ps, "Plan Corporate", "Todo lo de Business mas robots RPA, roles y auditoria", "Planes", 399, "mes");
                    producto(ps, "Plan Enterprise", "Despliegue hibrido, consultoria y soporte prioritario", "Planes", 990, "mes");
                    producto(ps, "Conector a medida", "Desarrollamos un conector para tu sistema sin API", "Servicios", 650, "unico");
                    producto(ps, "Formacion del equipo", "Curso de 8 horas para que tu equipo cree sus propios flujos", "Servicios", 480, "unico");
                    producto(ps, "Bolsa de 10 horas de soporte", "Horas de un consultor para revisar y mejorar tus flujos", "Soporte", 350, "unico");
                }
            }
            if (contar(con, "flujos") == 0) {
                String sql = "INSERT INTO flujos (nombre, descripcion, disparador, activo, ejecuciones, ultima_ejecucion, creado_por) VALUES (?,?,?,?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    flujo(ps, "Alta de cliente a facturacion", "Cuando entra un cliente en el CRM se crea su ficha y factura en el ERP", "Evento CRM", 1, 128);
                    flujo(ps, "Facturas de proveedor", "Lee las facturas del correo y las registra en el ERP", "Correo recibido", 1, 64);
                    flujo(ps, "Informe semanal de ventas", "Cada lunes genera el informe de ventas y lo envia por correo", "Programado lunes 9:00", 1, 12);
                    flujo(ps, "Onboarding de empleado", "Crea cuentas y accesos cuando RRHH da de alta a alguien", "Webhook RRHH", 0, 5);
                }
            }
            if (contar(con, "tickets") == 0) {
                String sql = "INSERT INTO tickets (usuario_id, usuario_nombre, asunto, categoria, mensaje, estado, respuesta, respondido_por, fecha) VALUES (?,?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ticket(ps, "Duda sobre el Plan Corporate", "Facturacion", "Quiero saber si el plan incluye robots RPA ilimitados", "Respondido",
                            "Incluye hasta 5 robots, si necesitas mas te hacemos un presupuesto", "Laura Martin");
                    ticket(ps, "Error al conectar con mi ERP", "Tecnico", "Al probar el conector me sale error de credenciales", "Abierto", null, null);
                }
            }
        }
    }

    private static int contar(Connection con, String tabla) throws SQLException {
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
            return rs.getInt(1);
        }
    }

    private static void producto(PreparedStatement ps, String n, String d, String c, double p, String per) throws SQLException {
        ps.setString(1, n);
        ps.setString(2, d);
        ps.setString(3, c);
        ps.setDouble(4, p);
        ps.setString(5, per);
        ps.executeUpdate();
    }

    private static void flujo(PreparedStatement ps, String n, String d, String disp, int activo, int ejec) throws SQLException {
        ps.setString(1, n);
        ps.setString(2, d);
        ps.setString(3, disp);
        ps.setInt(4, activo);
        ps.setInt(5, ejec);
        ps.setString(6, ahora());
        ps.setString(7, "Laura Martin");
        ps.executeUpdate();
    }

    private static void ticket(PreparedStatement ps, String asunto, String cat, String msg, String estado, String resp, String por) throws SQLException {
        ps.setString(1, "u-cliente");
        ps.setString(2, "Carlos Ruiz");
        ps.setString(3, asunto);
        ps.setString(4, cat);
        ps.setString(5, msg);
        ps.setString(6, estado);
        ps.setString(7, resp);
        ps.setString(8, por);
        ps.setString(9, ahora());
        ps.executeUpdate();
    }
}
