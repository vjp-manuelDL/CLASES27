package com.easyautomation.nexflow.ui;

import java.awt.Cursor;
import com.easyautomation.nexflow.datos.FlujosDAO;
import com.easyautomation.nexflow.datos.AyudaDAO;
import com.easyautomation.nexflow.datos.TiendaDAO;
import com.easyautomation.nexflow.ui.comp.Tarea;
import com.easyautomation.nexflow.ui.comp.Aviso;
import com.easyautomation.nexflow.ui.comp.Avatar;
import com.easyautomation.nexflow.config.Config;
import com.easyautomation.nexflow.config.Preferencias;
import com.easyautomation.nexflow.datos.ActividadDAO;
import com.easyautomation.nexflow.modelo.Usuario;
import com.easyautomation.nexflow.servicio.Permisos;
import com.easyautomation.nexflow.servicio.Permisos.Accion;
import com.easyautomation.nexflow.servicio.Sesion;
import com.easyautomation.nexflow.ui.comp.Boton;
import com.easyautomation.nexflow.ui.comp.Iconos;
import com.easyautomation.nexflow.ui.comp.Dialogos;
import com.easyautomation.nexflow.ui.comp.Ui;
import com.easyautomation.nexflow.ui.secciones.SeccionActividad;
import com.easyautomation.nexflow.ui.secciones.SeccionAyuda;
import com.easyautomation.nexflow.ui.secciones.SeccionChat;
import com.easyautomation.nexflow.ui.secciones.SeccionFlujos;
import com.easyautomation.nexflow.ui.secciones.SeccionInicio;
import com.easyautomation.nexflow.ui.secciones.SeccionPedidos;
import com.easyautomation.nexflow.ui.secciones.SeccionPerfil;
import com.easyautomation.nexflow.ui.secciones.SeccionTienda;
import com.easyautomation.nexflow.ui.secciones.SeccionUsuarios;
import com.easyautomation.nexflow.ui.secciones.Seccion;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

// aqui esta la ventana principal: barra de arriba, menu lateral y la seccion del centro
// el menu solo ensena las secciones que permite el rol del usuario
public class VentanaPrincipal extends JFrame {

    private final Runnable alCerrarSesion;
    private final Consumer<String> alCambiarApariencia;
    private String seccionActual = "inicio";
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel centro = new JPanel(tarjetas);
    private final Map<String, Seccion> secciones = new LinkedHashMap<>();
    private final Map<String, Boton> botonesMenu = new LinkedHashMap<>();
    private final JLabel nombreArriba = Ui.texto("", Tema.TEXTO, 14);
    private final JLabel estadoSesion = Ui.texto("", Tema.TEXTO_TENUE, 12);
    private final Timer relojEstado;

    public VentanaPrincipal(Runnable alCerrarSesion, Consumer<String> alCambiarApariencia) {
        this.alCerrarSesion = alCerrarSesion;
        this.alCambiarApariencia = alCambiarApariencia;
        Usuario u = Sesion.usuario();
        setTitle("NexFlow Core - " + u.getNombreCompleto() + " (" + u.getRol().getTexto() + ")");
        setIconImages(Tema.iconos());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(Tema.ventana(1320, 820));
        setMinimumSize(new Dimension(1120, 720));
        setLocationRelativeTo(null);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Tema.FONDO);
        raiz.add(crearBarraSuperior(), BorderLayout.NORTH);

        // aqui creo SOLO las secciones que puede ver el rol
        centro.setBackground(Tema.FONDO);
        anadir("inicio", "Inicio", new SeccionInicio(this::irA));
        if (Permisos.puede(u, Accion.VER_TIENDA)) anadir("tienda", "Tienda", new SeccionTienda());
        if (Permisos.puede(u, Accion.VER_MIS_PEDIDOS) || Permisos.puede(u, Accion.GESTIONAR_PEDIDOS)) {
            anadir("pedidos", Permisos.puede(u, Accion.GESTIONAR_PEDIDOS) ? "Pedidos" : "Mis pedidos", new SeccionPedidos());
        }
        if (Permisos.puede(u, Accion.VER_FLUJOS)) anadir("flujos", "Flujos", new SeccionFlujos());
        anadir("ayuda", "Ayuda", new SeccionAyuda());
        if (Permisos.puede(u, Accion.CHATBOT)) anadir("chat", "Asistente Flowy", new SeccionChat());
        anadir("perfil", "Mi perfil", new SeccionPerfil(this::actualizarCabecera, () -> abrirAjustes("perfil")));
        if (Permisos.puede(u, Accion.ADMIN_USUARIOS)) anadir("usuarios", "Usuarios", new SeccionUsuarios());
        if (Permisos.puede(u, Accion.VER_ACTIVIDAD)) anadir("actividad", "Actividad", new SeccionActividad());

        raiz.add(crearMenu(), BorderLayout.WEST);
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(crearBarraEstado(), BorderLayout.SOUTH);
        setContentPane(raiz);

        actualizarCabecera();
        irA("inicio");

        // aqui cada segundo actualizo el contador de cierre por inactividad
        relojEstado = new Timer(1000, e -> actualizarEstado());
        relojEstado.start();
        actualizarEstado();
    }

    private void anadir(String clave, String texto, Seccion s) {
        secciones.put(clave, s);
        centro.add(s, clave);
        Boton b = new Boton(texto, Boton.Tipo.MENU);
        b.addActionListener(e -> irA(clave));
        botonesMenu.put(clave, b);
    }

    // aqui cambio de seccion y recargo sus datos
    public void irA(String clave) {
        if (!secciones.containsKey(clave)) {
            return;
        }
        seccionActual = clave;
        tarjetas.show(centro, clave);
        botonesMenu.forEach((k, b) -> b.setSeleccionado(k.equals(clave)));
        secciones.get(clave).refrescar();
    }

    // ---------------- barra superior ----------------

    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Tema.FONDO_2);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));

        JPanel marca = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        marca.setOpaque(false);
        marca.add(new JLabel(Tema.imagen("simbolo.png", 70, 36)));
        JLabel nombre = Ui.titulo("NexFlow", 20);
        JLabel core = Ui.titulo("Core", 20);
        core.setForeground(Tema.CIAN);
        marca.add(nombre);
        marca.add(core);
        barra.add(marca, BorderLayout.WEST);

        JPanel usuario = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        usuario.setOpaque(false);
        // aqui la foto de perfil (o las iniciales) con el puntito de estado; al pulsarla se abre Ajustes > Perfil
        circuloAvatar = new Avatar(Tema.px(38), true);
        circuloAvatar.setToolTipText("Editar tu perfil");
        circuloAvatar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        circuloAvatar.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                abrirAjustes("perfil");
            }
        });
        usuario.add(circuloAvatar);
        JPanel textos = new JPanel(new BorderLayout());
        textos.setOpaque(false);
        nombreArriba.setFont(Tema.fuente(Font.BOLD, 14));
        textos.add(nombreArriba, BorderLayout.NORTH);
        textos.add(rolArriba, BorderLayout.SOUTH);
        usuario.add(textos);
        // aqui la rueda de ajustes: cuenta, perfil, tema, letra, notificaciones... (como los de Discord)
        Boton ajustes = new Boton("", Boton.Tipo.SECUNDARIO);
        ajustes.setIcon(Iconos.engranaje(Tema.TEXTO_SUAVE, Tema.px(20)));
        ajustes.setToolTipText("Ajustes");
        ajustes.setBorder(BorderFactory.createEmptyBorder(9, 11, 9, 11));
        ajustes.addActionListener(e -> abrirAjustes("cuenta"));
        usuario.add(ajustes);
        Boton salir = new Boton("Cerrar sesion", Boton.Tipo.SECUNDARIO);
        salir.addActionListener(e -> {
            // aqui solo pregunto si en Ajustes esta marcado pedir confirmacion
            if (!Preferencias.confirmarCerrarSesion()
                    || Dialogos.confirmar(this, "Cerrar sesion", "Seguro que quieres cerrar la sesion?", "Cerrar sesion")) {
                cerrarSesion(false);
            }
        });
        usuario.add(salir);
        barra.add(usuario, BorderLayout.EAST);
        return barra;
    }

    private Avatar circuloAvatar;
    private final JLabel rolArriba = new JLabel();

    // aqui abro los Ajustes y despues hago lo que haga falta: redibujar, ir a una seccion o cerrar sesion
    public void abrirAjustes(String pagina) {
        VentanaAjustes.Resultado r = VentanaAjustes.mostrar(this, pagina);
        if (r.cerrarSesion) {
            if (!Preferencias.confirmarCerrarSesion()
                    || Dialogos.confirmar(this, "Cerrar sesion", "Seguro que quieres cerrar la sesion?", "Cerrar sesion")) {
                cerrarSesion(false);
            }
            return;
        }
        if (r.redibujar) {
            // aqui si cambia el tema, la letra o el perfil vuelvo a crear la ventana con todo nuevo
            alCambiarApariencia.accept(r.irA != null ? r.irA : seccionActual);
        } else if (r.irA != null) {
            irA(r.irA);
        }
    }

    // aqui el aviso de lo pendiente al entrar (Ajustes > Notificaciones > Resumen al entrar)
    public void mostrarResumen() {
        Usuario u = Sesion.usuario();
        Tarea.ejecutar(() -> switch (u.getRol()) {
            case CLIENTE -> cuantos(TiendaDAO.contarPedidos(u.getId(), "Pendiente"), "pedido pendiente", "pedidos pendientes")
                    + " y " + cuantos(AyudaDAO.contarAbiertos(u.getId()), "consulta abierta", "consultas abiertas");
            case PRACTICAS -> cuantos(FlujosDAO.resumen()[0], "flujo activo para probar", "flujos activos para probar")
                    + " y " + cuantos(AyudaDAO.contarAbiertos(null), "consulta abierta", "consultas abiertas");
            default -> cuantos(TiendaDAO.contarPedidos(null, "Pendiente"), "pedido por tramitar", "pedidos por tramitar")
                    + " y " + cuantos(AyudaDAO.contarAbiertos(null), "consulta esperando respuesta", "consultas esperando respuesta");
        }, texto -> Aviso.mostrar(this, "Hola, " + Sesion.perfil().nombreVisible(u), "Tienes " + texto, Tema.CIAN), e -> { });
    }

    // aqui el numero con la palabra en singular o plural
    private static String cuantos(int n, String uno, String varios) {
        return n + " " + (n == 1 ? uno : varios);
    }

    // aqui actualizo el nombre de arriba (por ejemplo despues de editar el perfil)
    public void actualizarCabecera() {
        Usuario u = Sesion.usuario();
        if (u == null) {
            return;
        }
        nombreArriba.setText(Sesion.perfil().nombreVisible(u));
        String mensaje = Sesion.perfil().getMensaje();
        rolArriba.setText(u.getRol().getTexto() + (mensaje.isBlank() ? "" : "  -  " + mensaje));
        rolArriba.setFont(Tema.fuente(Font.PLAIN, 12));
        rolArriba.setForeground(Tema.colorRol(u.getRol()));
        circuloAvatar.mostrar(u, Sesion.perfil());
        setTitle("NexFlow Core - " + u.getNombreCompleto() + " (" + u.getRol().getTexto() + ")");
    }

    // ---------------- menu lateral ----------------

    private JPanel crearMenu() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Tema.FONDO_2);
        menu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.BORDE),
                BorderFactory.createEmptyBorder(20, 14, 16, 14)));
        menu.setPreferredSize(new Dimension(230, 10));
        JLabel titulo = Ui.antetitulo("Menu");
        titulo.setForeground(Tema.TEXTO_TENUE);
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 6, 10, 0));
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(titulo);
        for (Boton b : botonesMenu.values()) {
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            menu.add(b);
            menu.add(Box.createVerticalStrut(4));
        }
        menu.add(Box.createVerticalGlue());
        JLabel version = Ui.texto("EasyAutomation  v1.0", Tema.TEXTO_TENUE, 12);
        version.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(version);
        return menu;
    }

    // ---------------- barra de estado de abajo ----------------

    private JPanel crearBarraEstado() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Tema.FONDO_2);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(7, 20, 7, 20)));
        String datos = "Usuarios: " + Sesion.repo().descripcion() + "     Datos de negocio: SQLite (" + Config.rutaBaseDatos() + ")";
        JLabel izq = Ui.texto("Conectado     " + datos, Tema.TEXTO_TENUE, 12);
        izq.setIcon(Iconos.punto(Tema.VERDE, 8));
        izq.setIconTextGap(8);
        izq.setForeground(Tema.TEXTO_TENUE);
        barra.add(izq, BorderLayout.WEST);
        barra.add(estadoSesion, BorderLayout.EAST);
        return barra;
    }

    private void actualizarEstado() {
        if (!Sesion.activa()) {
            return;
        }
        long s = Math.max(0, Sesion.segundosRestantes());
        // aqui la hora actual si esta activado en Ajustes > Idioma y hora
        String reloj = Preferencias.relojBarra()
                ? java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern(Preferencias.hora24() ? "HH:mm" : "hh:mm a", java.util.Locale.US)) + "     "
                : "";
        estadoSesion.setText(String.format("%sSesion iniciada a las %s     Cierre por inactividad en %02d:%02d",
                reloj, Sesion.horaInicio(), s / 60, s % 60));
        estadoSesion.setForeground(s < 60 ? Tema.NARANJA : Tema.TEXTO_TENUE);
    }

    // aqui cierro esta ventana sin cerrar la sesion (cuando se redibuja con otro tema)
    public void cerrarSinSesion() {
        relojEstado.stop();
        dispose();
    }

    // aqui cierro la sesion y vuelvo al login
    public void cerrarSesion(boolean porInactividad) {
        if (Sesion.usuario() != null) {
            ActividadDAO.registrar(Sesion.usuario().getEmail(), porInactividad ? "Sesion cerrada por inactividad" : "Cierre de sesion");
        }
        relojEstado.stop();
        Sesion.cerrar();
        dispose();
        alCerrarSesion.run();
    }
}
