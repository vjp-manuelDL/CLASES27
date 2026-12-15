package com.easyautomation.nexflow.ui;

import com.easyautomation.nexflow.config.Config;
import com.easyautomation.nexflow.config.Preferencias;
import com.easyautomation.nexflow.datos.ActividadDAO;
import com.easyautomation.nexflow.datos.AyudaDAO;
import com.easyautomation.nexflow.datos.PerfilDAO;
import com.easyautomation.nexflow.datos.TiendaDAO;
import com.easyautomation.nexflow.modelo.ErrorApp;
import com.easyautomation.nexflow.modelo.Perfil;
import com.easyautomation.nexflow.modelo.Usuario;
import com.easyautomation.nexflow.servicio.Sesion;
import com.easyautomation.nexflow.ui.comp.Avatar;
import com.easyautomation.nexflow.ui.comp.Aviso;
import com.easyautomation.nexflow.ui.comp.Boton;
import com.easyautomation.nexflow.ui.comp.Campo;
import com.easyautomation.nexflow.ui.comp.Dialogos;
import com.easyautomation.nexflow.ui.comp.Iconos;
import com.easyautomation.nexflow.ui.comp.Interruptor;
import com.easyautomation.nexflow.ui.comp.Tarea;
import com.easyautomation.nexflow.ui.comp.Tarjeta;
import com.easyautomation.nexflow.ui.comp.Ui;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

// aqui esta la ventana de Ajustes que se abre con la rueda dentada (parecida a la de Discord)
// a la izquierda las categorias con un buscador y a la derecha la pagina de cada una
//  - Ajustes de usuario: Mi cuenta, Perfil (foto, alias, estado...), Privacidad y datos, Dispositivos
//  - Ajustes de la app: Apariencia, Accesibilidad, Notificaciones, Sesion, Idioma y hora, Avanzado
// casi todo se guarda al momento en datos/preferencias.properties; el perfil se guarda en SQLite
public class VentanaAjustes {

    // aqui lo que tiene que hacer la ventana de detras al cerrar los ajustes
    public static class Resultado {
        public boolean redibujar;
        public String irA;
        public boolean cerrarSesion;
    }

    // aqui abro los ajustes en una pagina; si cambia el tema se vuelven a abrir con los colores nuevos
    public static Resultado mostrar(Window padre, String paginaInicial) {
        Resultado r = new Resultado();
        String pagina = paginaInicial;
        while (pagina != null) {
            Dialogo d = new Dialogo(padre, pagina, r);
            d.setVisible(true);
            pagina = d.reabrirEn;
        }
        return r;
    }

    // ======================================================================

    static class Dialogo extends JDialog {
        private final Resultado res;
        private final boolean conSesion = Sesion.activa();
        private final CardLayout tarjetas = new CardLayout();
        private final JPanel paginas = new JPanel(tarjetas);
        private final Map<String, Item> items = new LinkedHashMap<>();
        private final List<JLabel> grupos = new ArrayList<>();
        private final Map<JLabel, List<Item>> itemsDeGrupo = new LinkedHashMap<>();
        private String actual;
        String reabrirEn;

        Dialogo(Window padre, String inicial, Resultado res) {
            super(padre, "Ajustes", ModalityType.APPLICATION_MODAL);
            this.res = res;
            setIconImages(Tema.iconos());
            setSize(Tema.ventana(1080, 720));
            setLocationRelativeTo(padre);

            JPanel raiz = new JPanel(new BorderLayout());
            raiz.setBackground(Tema.FONDO);
            raiz.add(crearLateral(), BorderLayout.WEST);

            // aqui la parte derecha: arriba la X para cerrar y debajo las paginas
            JPanel derecha = new JPanel(new BorderLayout());
            derecha.setBackground(Tema.FONDO);
            derecha.add(crearCerrar(), BorderLayout.NORTH);
            paginas.setOpaque(false);
            derecha.add(paginas, BorderLayout.CENTER);
            raiz.add(derecha, BorderLayout.CENTER);
            setContentPane(raiz);

            // aqui creo todas las paginas
            if (conSesion) {
                anadirPagina("cuenta", paginaCuenta());
                anadirPagina("perfil", paginaPerfil());
                anadirPagina("privacidad", paginaPrivacidad());
                anadirPagina("dispositivos", paginaDispositivos());
                anadirPagina("notificaciones", paginaNotificaciones());
            }
            anadirPagina("apariencia", paginaApariencia());
            anadirPagina("accesibilidad", paginaAccesibilidad());
            anadirPagina("sesion", paginaSesion());
            anadirPagina("idioma", paginaIdioma());
            anadirPagina("avanzado", paginaAvanzado());
            anadirPagina("acerca", paginaAcerca());

            // aqui la tecla Escape cierra, como en Discord
            getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
            ir(items.containsKey(inicial) ? inicial : items.keySet().iterator().next());
        }

        // ------------------------------------------------------------------
        // barra lateral

        private JComponent crearLateral() {
            JPanel lateral = new JPanel();
            lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
            lateral.setBackground(Tema.FONDO_2);
            lateral.setBorder(BorderFactory.createEmptyBorder(22, 14, 22, 14));

            // aqui arriba la tarjetita del usuario con su foto, como en Discord
            if (conSesion) {
                Usuario u = Sesion.usuario();
                JPanel yo = new JPanel(new BorderLayout(10, 0));
                yo.setOpaque(false);
                yo.add(new Avatar(Tema.px(44), true), BorderLayout.WEST);
                JPanel t = new JPanel(new GridLayout(2, 1));
                t.setOpaque(false);
                t.add(Ui.titulo(Sesion.perfil().nombreVisible(u), 15));
                JLabel editar = enlace("Editar perfil", () -> ir("perfil"));
                t.add(editar);
                yo.add(t, BorderLayout.CENTER);
                lateral.add(izq(tope(yo)));
                lateral.add(Box.createVerticalStrut(16));
            }

            // aqui el buscador: filtra las categorias segun lo que escribas
            Campo buscar = new Campo("Buscar");
            buscar.getDocument().addDocumentListener(cambios(() -> filtrar(buscar.getText())));
            lateral.add(izq(tope(buscar)));
            lateral.add(Box.createVerticalStrut(14));

            if (conSesion) {
                grupo(lateral, "Ajustes de usuario");
                item(lateral, "cuenta", "Mi cuenta", "correo telefono contrasena rol cuenta google id");
                item(lateral, "perfil", "Perfil", "foto avatar alias estado mensaje sobre mi color perfil");
                item(lateral, "privacidad", "Privacidad y datos", "exportar descargar datos json privacidad rgpd");
                item(lateral, "dispositivos", "Dispositivos y sesiones", "dispositivo ordenador inicios sesion actividad historial");
                lateral.add(Box.createVerticalStrut(10));
            }
            grupo(lateral, "Ajustes de la app");
            item(lateral, "apariencia", "Apariencia", "tema claro oscuro color acento letra tamano");
            item(lateral, "accesibilidad", "Accesibilidad", "contraste descripciones tooltips letra");
            if (conSesion) {
                item(lateral, "notificaciones", "Notificaciones", "avisos sonido resumen inactividad");
            }
            item(lateral, "sesion", "Sesion y seguridad", "inactividad minutos cerrar confirmar recordar correo");
            item(lateral, "idioma", "Idioma y hora", "idioma espanol hora 24 12 reloj");
            item(lateral, "avanzado", "Avanzado", "pantalla carga carpeta datos restablecer");
            lateral.add(Box.createVerticalStrut(10));
            grupo(lateral, "Otros");
            item(lateral, "acerca", "Acerca de NexFlow Core", "version equipo creditos acerca");

            // aqui abajo el cerrar sesion en rojo
            if (conSesion) {
                lateral.add(Box.createVerticalStrut(10));
                JLabel salir = new JLabel("Cerrar sesion");
                salir.setFont(Tema.fuente(Font.BOLD, 14));
                salir.setForeground(Tema.ROJO);
                salir.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                salir.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                salir.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        res.cerrarSesion = true;
                        dispose();
                    }
                });
                lateral.add(izq(salir));
            }
            lateral.add(Box.createVerticalGlue());

            JScrollPane s = Ui.scroll(lateral);
            s.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.BORDE));
            s.getViewport().setBackground(Tema.FONDO_2);
            s.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            s.setPreferredSize(new Dimension(Tema.px(270), 10));
            return s;
        }

        private void grupo(JPanel lateral, String texto) {
            JLabel g = Ui.antetitulo(texto);
            g.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 0));
            grupos.add(g);
            itemsDeGrupo.put(g, new ArrayList<>());
            lateral.add(izq(g));
        }

        private void item(JPanel lateral, String clave, String texto, String palabras) {
            Item i = new Item(clave, texto, palabras);
            items.put(clave, i);
            itemsDeGrupo.get(grupos.get(grupos.size() - 1)).add(i);
            lateral.add(izq(tope(i)));
            lateral.add(Box.createVerticalStrut(2));
        }

        // aqui escondo las categorias que no coinciden con la busqueda
        private void filtrar(String texto) {
            String q = texto.trim().toLowerCase();
            for (Map.Entry<JLabel, List<Item>> e : itemsDeGrupo.entrySet()) {
                boolean alguno = false;
                for (Item i : e.getValue()) {
                    boolean ve = q.isEmpty() || (i.texto + " " + i.palabras).toLowerCase().contains(q);
                    i.setVisible(ve);
                    alguno |= ve;
                }
                e.getKey().setVisible(alguno);
            }
        }

        // aqui una categoria de la barra: se pinta con fondo cuando esta elegida
        class Item extends JLabel {
            final String clave, texto, palabras;
            boolean encima;

            Item(String clave, String texto, String palabras) {
                super(texto);
                this.clave = clave;
                this.texto = texto;
                this.palabras = palabras;
                setFont(Tema.fuente(Font.PLAIN, 14));
                setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) { ir(clave); }
                    @Override
                    public void mouseEntered(MouseEvent e) { encima = true; repaint(); }
                    @Override
                    public void mouseExited(MouseEvent e) { encima = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                boolean elegido = clave.equals(actual);
                if (elegido || encima) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(elegido ? Tema.PANEL_2 : Tema.BRILLO);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.dispose();
                }
                setForeground(elegido ? Tema.TEXTO : Tema.TEXTO_SUAVE);
                super.paintComponent(g);
            }
        }

        private JComponent crearCerrar() {
            JPanel barra = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            barra.setOpaque(false);
            barra.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 24));
            JPanel p = new JPanel(new BorderLayout(0, 2));
            p.setOpaque(false);
            Boton x = new Boton("X", Boton.Tipo.SECUNDARIO);
            x.setToolTipText("Cerrar (Esc)");
            x.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
            x.addActionListener(e -> dispose());
            p.add(x, BorderLayout.CENTER);
            JLabel esc = Ui.texto("ESC", Tema.TEXTO_TENUE, 11);
            esc.setHorizontalAlignment(JLabel.CENTER);
            p.add(esc, BorderLayout.SOUTH);
            barra.add(p);
            return barra;
        }

        private void anadirPagina(String clave, JComponent contenido) {
            // aqui cada pagina va dentro de un scroll y con un ancho maximo para que se lea bien
            JPanel envoltorio = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            envoltorio.setOpaque(false);
            envoltorio.setBorder(BorderFactory.createEmptyBorder(0, Tema.px(40), 40, 40));
            envoltorio.add(contenido);
            JScrollPane s = Ui.scrollLimpio(envoltorio);
            s.getVerticalScrollBar().setUnitIncrement(18);
            s.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            paginas.add(s, clave);
        }

        private void ir(String clave) {
            actual = clave;
            tarjetas.show(paginas, clave);
            for (Item i : items.values()) i.repaint();
        }

        // aqui guardo, aplico los colores nuevos y vuelvo a abrir los ajustes en la misma pagina
        private void cambiarApariencia() {
            Preferencias.guardar();
            Tema.aplicarPreferencias();
            res.redibujar = true;
            reabrirEn = actual;
            dispose();
        }

        // ------------------------------------------------------------------
        // piezas para montar las paginas

        private JPanel pagina(String titulo) {
            JPanel p = new JPanel();
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            p.setOpaque(false);
            p.setPreferredSize(null);
            p.add(izq(Ui.titulo(titulo, 22)));
            p.add(Box.createVerticalStrut(18));
            return p;
        }

        private static final int ANCHO = 700;

        // aqui una fila tipo Discord: titulo y explicacion a la izquierda, el control a la derecha
        private JComponent fila(String titulo, String descripcion, JComponent control) {
            // aqui si hay un control a la derecha el texto se hace mas estrecho para que no se corte
            int anchoTexto = control == null ? 640 : control instanceof Interruptor ? 560 : 420;
            JLabel d = descripcion == null || descripcion.isEmpty() ? null : Ui.texto(html(descripcion, anchoTexto), Tema.TEXTO_TENUE, 12);
            return fila(titulo, d, control);
        }

        // aqui lo mismo pero con la explicacion ya hecha (para poder cambiarla despues)
        private JComponent fila(String titulo, JLabel descripcion, JComponent control) {
            JPanel f = new JPanel(new BorderLayout(20, 0));
            f.setOpaque(false);
            f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDE),
                    BorderFactory.createEmptyBorder(14, 0, 14, 0)));
            JPanel textos = new JPanel();
            textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
            textos.setOpaque(false);
            JLabel t = Ui.texto(titulo, Tema.TEXTO, 14);
            t.setFont(Tema.fuente(Font.BOLD, 14));
            textos.add(izq(t));
            if (descripcion != null) {
                textos.add(Box.createVerticalStrut(4));
                textos.add(izq(descripcion));
            }
            f.add(textos, BorderLayout.CENTER);
            if (control != null) {
                JPanel c = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
                c.setOpaque(false);
                c.add(control);
                f.add(c, BorderLayout.EAST);
            }
            return ancho(f);
        }

        private JComponent subtitulo(String texto) {
            JPanel p = new JPanel(new BorderLayout());
            p.setOpaque(false);
            p.setBorder(BorderFactory.createEmptyBorder(26, 0, 6, 0));
            p.add(Ui.titulo(texto, 17), BorderLayout.WEST);
            return ancho(p);
        }

        private JComponent nota(String texto) {
            JLabel l = Ui.texto(html(texto, ANCHO - 20), Tema.TEXTO_SUAVE, 13);
            return izq(l);
        }

        private JComponent ancho(JComponent c) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            Dimension d = c.getPreferredSize();
            c.setPreferredSize(new Dimension(Tema.px(ANCHO), d.height));
            c.setMaximumSize(new Dimension(Tema.px(ANCHO), d.height));
            return c;
        }

        private Interruptor interruptor(boolean valor, Consumer<Boolean> alCambiar) {
            Interruptor i = new Interruptor(valor);
            i.alCambiar(b -> {
                alCambiar.accept(b);
                Preferencias.guardar();
            });
            return i;
        }

        private JLabel enlace(String texto, Runnable accion) {
            JLabel l = Ui.texto(texto, Tema.CIAN, 12);
            l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            l.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) { accion.run(); }
            });
            return l;
        }

        private Boton boton(String texto, Boton.Tipo tipo, Runnable accion) {
            Boton b = new Boton(texto, tipo);
            b.addActionListener(e -> accion.run());
            return b;
        }

        // aqui cierro los ajustes y le digo a la ventana principal a que seccion ir
        private void cerrarEIr(String seccion) {
            res.irA = seccion;
            dispose();
        }

        // ------------------------------------------------------------------
        // AJUSTES DE USUARIO

        private JComponent paginaCuenta() {
            Usuario u = Sesion.usuario();
            Perfil pf = Sesion.perfil();
            JPanel p = pagina("Mi cuenta");

            // aqui la tarjeta de arriba con la franja de color, la foto y el nombre
            Tarjeta t = new Tarjeta(new BorderLayout(0, 0), Tema.PANEL, null);
            t.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
            JPanel franja = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Avatar.colorDe(u, pf));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight() + 20, 18, 18);
                    g2.dispose();
                }
            };
            franja.setPreferredSize(new Dimension(10, Tema.px(70)));
            t.add(franja, BorderLayout.NORTH);
            JPanel cab = new JPanel(new BorderLayout(14, 0));
            cab.setOpaque(false);
            cab.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
            cab.add(new Avatar(Tema.px(72), true), BorderLayout.WEST);
            JPanel nombres = new JPanel(new GridLayout(2, 1, 0, 2));
            nombres.setOpaque(false);
            nombres.add(Ui.titulo(pf.nombreVisible(u), 20));
            JPanel rol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            rol.setOpaque(false);
            rol.add(Ui.pildoraRol(u.getRol()));
            nombres.add(rol);
            cab.add(nombres, BorderLayout.CENTER);
            JPanel bc = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 16));
            bc.setOpaque(false);
            bc.add(boton("Editar perfil de usuario", Boton.Tipo.PRIMARIO, () -> ir("perfil")));
            cab.add(bc, BorderLayout.EAST);
            t.add(cab, BorderLayout.CENTER);

            // aqui los datos de la cuenta con el correo y el telefono tapados hasta pulsar Mostrar
            JPanel datos = new JPanel();
            datos.setLayout(new BoxLayout(datos, BoxLayout.Y_AXIS));
            datos.setOpaque(false);
            datos.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
            datos.add(filaDato("Nombre", u.getNombreCompleto(), null));
            datos.add(filaDato("Correo electronico", u.getEmail(), tapar(u.getEmail(), true)));
            datos.add(filaDato("Telefono", vacio(u.getTelefono()), tapar(vacio(u.getTelefono()), false)));
            datos.add(filaDato("Empresa", vacio(u.getEmpresa()), null));
            t.add(datos, BorderLayout.SOUTH);
            p.add(ancho(t));

            p.add(subtitulo("Contrasena y seguridad"));
            p.add(fila("Contrasena", "Por seguridad se cambia desde Mi perfil, pidiendo la contrasena actual",
                    boton("Cambiar contrasena", Boton.Tipo.SECUNDARIO, () -> cerrarEIr("perfil"))));
            JLabel estadoGoogle = Ui.texto("Comprobando...", Tema.TEXTO_TENUE, 12);
            p.add(fila("Iniciar sesion con Google", estadoGoogle,
                    boton("Gestionar", Boton.Tipo.SECUNDARIO, () -> cerrarEIr("perfil"))));
            if (!Sesion.repo().permiteGoogle()) {
                estadoGoogle.setText("Solo disponible con los usuarios en Firebase y el cliente de Google en el .env");
            } else {
                Tarea.ejecutar(() -> {
                    String c = Sesion.repo().googleVinculado();
                    return c == null ? "" : c;
                }, c -> {
                    estadoGoogle.setText(c.isEmpty() ? "No vinculada" : "Vinculada con " + c);
                    estadoGoogle.setForeground(c.isEmpty() ? Tema.TEXTO_TENUE : Tema.VERDE);
                }, e -> estadoGoogle.setText("No se pudo comprobar"));
            }
            p.add(fila("Cierre automatico de la sesion", "Ahora se cierra tras " + Config.minutosInactividad() + " minutos sin usar la app",
                    boton("Cambiar", Boton.Tipo.SECUNDARIO, () -> ir("sesion"))));

            p.add(subtitulo("Estado de la cuenta"));
            p.add(fila("Rol", textoRol(u), Ui.pildoraRol(u.getRol())));
            p.add(fila("Miembro desde", vacio(u.getFechaAlta()), null));
            p.add(fila("Donde se guarda tu cuenta", Sesion.repo().descripcion(), null));
            p.add(fila("ID de usuario", u.getId(), boton("Copiar", Boton.Tipo.SECUNDARIO, () -> {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(u.getId()), null);
                Aviso.mostrar(this, "Copiado", "El ID de usuario esta en el portapapeles", Tema.CIAN);
            })));
            return p;
        }

        // aqui una fila de la tarjeta de la cuenta: titulo arriba, valor abajo y a la derecha Mostrar + Editar
        private JComponent filaDato(String titulo, String valor, String tapado) {
            JPanel f = new JPanel(new BorderLayout(10, 0));
            f.setOpaque(false);
            f.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
            JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
            textos.setOpaque(false);
            textos.add(Ui.antetitulo(titulo));
            JLabel v = Ui.texto(tapado == null ? valor : tapado, Tema.TEXTO, 14);
            textos.add(v);
            f.add(textos, BorderLayout.CENTER);
            JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
            acciones.setOpaque(false);
            if (tapado != null && !tapado.equals(valor)) {
                boolean[] visto = {false};
                JLabel mostrar = enlace("Mostrar", () -> { });
                mostrar.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        visto[0] = !visto[0];
                        v.setText(visto[0] ? valor : tapado);
                        mostrar.setText(visto[0] ? "Ocultar" : "Mostrar");
                    }
                });
                acciones.add(mostrar);
            }
            acciones.add(boton("Editar", Boton.Tipo.SECUNDARIO, () -> cerrarEIr("perfil")));
            f.add(acciones, BorderLayout.EAST);
            return f;
        }

        // aqui tapo el correo o el telefono con asteriscos dejando ver un trozo
        private static String tapar(String s, boolean correo) {
            if (s == null || s.equals("-") || s.length() < 4) {
                return s;
            }
            if (correo && s.contains("@")) {
                int a = s.indexOf('@');
                return "*".repeat(Math.max(3, a)) + s.substring(a);
            }
            return "*".repeat(s.length() - 3) + s.substring(s.length() - 3);
        }

        private static String vacio(String s) {
            return s == null || s.isBlank() ? "-" : s;
        }

        private static String textoRol(Usuario u) {
            return switch (u.getRol()) {
                case ADMIN -> "Acceso total: usuarios, roles, actividad, pedidos y flujos";
                case TRABAJADOR -> "Gestiona pedidos, consultas de ayuda y flujos de automatizacion";
                case PRACTICAS -> "Puede ver y probar los flujos y responder consultas";
                default -> "Compra en la tienda, sigue sus pedidos y pide ayuda";
            };
        }

        // ---------------- Perfil ----------------

        private JComponent paginaPerfil() {
            Usuario u = Sesion.usuario();
            Perfil edit = Sesion.perfil().copia();
            JPanel p = pagina("Perfil");
            p.add(nota("Personaliza como te ven en NexFlow Core. Los cambios se ven a la derecha antes de guardarlos"));
            p.add(Box.createVerticalStrut(16));

            JPanel columnas = new JPanel(new BorderLayout(28, 0));
            columnas.setOpaque(false);

            // aqui la columna del formulario
            JPanel form = new JPanel();
            form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
            form.setOpaque(false);

            // aqui la vista previa de la derecha (se actualiza mientras escribes)
            Vista vista = new Vista(u, edit);

            form.add(izq(Ui.antetitulo("Foto de perfil")));
            form.add(Box.createVerticalStrut(8));
            JPanel botonesFoto = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            botonesFoto.setOpaque(false);
            botonesFoto.add(boton("Cambiar foto", Boton.Tipo.PRIMARIO, () -> {
                byte[] foto = elegirFoto();
                if (foto != null) {
                    edit.setFoto(foto);
                    vista.actualizar();
                }
            }));
            botonesFoto.add(Box.createHorizontalStrut(10));
            botonesFoto.add(boton("Quitar foto", Boton.Tipo.SECUNDARIO, () -> {
                edit.setFoto(null);
                vista.actualizar();
            }));
            form.add(izq(botonesFoto));
            form.add(Box.createVerticalStrut(18));

            Campo alias = new Campo("Como quieres que te llamen");
            alias.setText(edit.getAlias());
            JLabel errAlias = Ui.error();
            alias.getDocument().addDocumentListener(cambios(() -> {
                edit.setAlias(alias.getText());
                errAlias.setText(alias.getText().trim().length() > 24 ? "Maximo 24 caracteres" : " ");
                vista.actualizar();
            }));
            form.add(izq(Ui.grupo("Alias (se ve arriba a la derecha y en el saludo de Inicio)", alias, errAlias)));
            form.add(Box.createVerticalStrut(8));

            JComboBox<String> estado = Ui.combo(Perfil.ESTADOS);
            estado.setSelectedItem(edit.getEstado());
            estado.addActionListener(e -> {
                edit.setEstado((String) estado.getSelectedItem());
                vista.actualizar();
            });
            form.add(izq(Ui.grupo("Estado", estado, null)));
            form.add(Box.createVerticalStrut(14));

            Campo mensaje = new Campo("Por ejemplo: Revisando los flujos de hoy");
            mensaje.setText(edit.getMensaje());
            JLabel errMensaje = Ui.error();
            mensaje.getDocument().addDocumentListener(cambios(() -> {
                edit.setMensaje(mensaje.getText());
                errMensaje.setText(mensaje.getText().trim().length() > 60 ? "Maximo 60 caracteres" : " ");
                vista.actualizar();
            }));
            form.add(izq(Ui.grupo("Mensaje de estado", mensaje, errMensaje)));
            form.add(Box.createVerticalStrut(8));

            JTextArea sobre = Ui.area(4);
            sobre.setText(edit.getSobreMi());
            JLabel contador = Ui.texto(" ", Tema.TEXTO_TENUE, 12);
            Runnable contar = () -> {
                int n = sobre.getText().trim().length();
                contador.setText(n + " / 190");
                contador.setForeground(n > 190 ? Tema.ROJO : Tema.TEXTO_TENUE);
            };
            contar.run();
            sobre.getDocument().addDocumentListener(cambios(() -> {
                edit.setSobreMi(sobre.getText());
                contar.run();
                vista.actualizar();
            }));
            JScrollPane sScroll = Ui.scroll(sobre);
            sScroll.setPreferredSize(new Dimension(10, Tema.px(90)));
            form.add(izq(Ui.grupo("Sobre mi", sScroll, contador)));
            form.add(Box.createVerticalStrut(14));

            // aqui el color de la franja y del circulo (el primero es el color del rol)
            form.add(izq(Ui.antetitulo("Color del perfil")));
            form.add(Box.createVerticalStrut(8));
            int[] colores = {-1, 0x3cc8f0, 0x2f8fe8, 0xb3a4ff, 0x5ee0a0, 0xf5a23a, 0xef6b7b, 0xf27fb5};
            Color[] muestras = new Color[colores.length];
            int elegido = 0;
            for (int i = 0; i < colores.length; i++) {
                muestras[i] = colores[i] == -1 ? Tema.colorRol(u.getRol()) : new Color(colores[i]);
                if (colores[i] == edit.getColor()) elegido = i;
            }
            Muestras sel = new Muestras(muestras, elegido, i -> {
                edit.setColor(colores[i]);
                vista.actualizar();
            });
            sel.setToolTipText("El primero es el color de tu rol");
            form.add(izq(sel));
            form.add(Box.createVerticalStrut(22));

            // aqui guardar y descartar
            JLabel resultado = Ui.texto(" ", Tema.VERDE, 13);
            JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            acciones.setOpaque(false);
            acciones.add(boton("Guardar cambios", Boton.Tipo.PRIMARIO, () -> {
                if (edit.getAlias().length() > 24 || edit.getMensaje().length() > 60 || edit.getSobreMi().length() > 190) {
                    resultado.setForeground(Tema.ROJO);
                    resultado.setText("Revisa los campos marcados");
                    return;
                }
                try {
                    PerfilDAO.guardar(edit);
                    Sesion.setPerfil(edit.copia());
                    ActividadDAO.registrar(u.getEmail(), "Perfil personalizado actualizado");
                    res.redibujar = true;
                    resultado.setForeground(Tema.VERDE);
                    resultado.setText("Cambios guardados");
                    Aviso.mostrar(this, "Perfil guardado", "Tu foto, alias y estado ya se ven en la app", Tema.VERDE);
                } catch (ErrorApp e) {
                    resultado.setForeground(Tema.ROJO);
                    resultado.setText(e.getMessage());
                }
            }));
            acciones.add(Box.createHorizontalStrut(10));
            acciones.add(boton("Descartar", Boton.Tipo.SECUNDARIO, () -> {
                reabrirEn = "perfil";
                dispose();
            }));
            acciones.add(Box.createHorizontalStrut(14));
            acciones.add(resultado);
            form.add(izq(acciones));

            form.setPreferredSize(new Dimension(Tema.px(370), form.getPreferredSize().height));
            columnas.add(form, BorderLayout.CENTER);
            JPanel derecha = new JPanel(new BorderLayout(0, 8));
            derecha.setOpaque(false);
            derecha.add(Ui.antetitulo("Vista previa"), BorderLayout.NORTH);
            derecha.add(vista, BorderLayout.CENTER);
            JPanel arriba = new JPanel(new BorderLayout());
            arriba.setOpaque(false);
            arriba.add(derecha, BorderLayout.NORTH);
            columnas.add(arriba, BorderLayout.EAST);
            p.add(ancho(columnas));
            return p;
        }

        // aqui leo una imagen, la recorto en cuadrado por el centro y la dejo en 256x256
        private byte[] elegirFoto() {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Elige tu foto de perfil");
            fc.setFileFilter(new FileNameExtensionFilter("Imagenes (png, jpg, gif, bmp)", "png", "jpg", "jpeg", "gif", "bmp"));
            if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
                return null;
            }
            File f = fc.getSelectedFile();
            try {
                if (f.length() > 10L * 1024 * 1024) {
                    Dialogos.error(this, "Imagen muy grande", "Elige una imagen de menos de 10 MB");
                    return null;
                }
                BufferedImage img = ImageIO.read(f);
                if (img == null) {
                    Dialogos.error(this, "No es una imagen", "No se ha podido leer ese fichero como imagen");
                    return null;
                }
                int lado = Math.min(img.getWidth(), img.getHeight());
                BufferedImage cuadrada = img.getSubimage((img.getWidth() - lado) / 2, (img.getHeight() - lado) / 2, lado, lado);
                BufferedImage final256 = new BufferedImage(256, 256, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = final256.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g.drawImage(cuadrada, 0, 0, 256, 256, null);
                g.dispose();
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                ImageIO.write(final256, "jpg", out);
                return out.toByteArray();
            } catch (IOException e) {
                Dialogos.error(this, "No se pudo leer la imagen", e.getMessage());
                return null;
            }
        }

        // aqui la tarjeta de vista previa del perfil, como la de Discord
        class Vista extends Tarjeta {
            private final Usuario u;
            private final Perfil pf;
            private final Avatar avatar = new Avatar(Tema.px(80), true);
            private final JLabel nombre = Ui.titulo(" ", 18);
            private final JLabel completo = Ui.texto(" ", Tema.TEXTO_SUAVE, 13);
            private final JLabel mensaje = Ui.texto(" ", Tema.TEXTO_SUAVE, 13);
            private final JLabel sobre = Ui.texto(" ", Tema.TEXTO, 13);

            Vista(Usuario u, Perfil pf) {
                super(null, Tema.FONDO_2, Tema.BORDE);
                this.u = u;
                this.pf = pf;
                setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
                setBorder(BorderFactory.createEmptyBorder(Tema.px(64), 18, 18, 18));
                setPreferredSize(new Dimension(Tema.px(300), Tema.px(440)));
                avatar.setAlignmentX(LEFT_ALIGNMENT);
                add(avatar);
                add(Box.createVerticalStrut(10));
                add(izq(nombre));
                add(izq(completo));
                add(Box.createVerticalStrut(6));
                JPanel rol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                rol.setOpaque(false);
                rol.add(Ui.pildoraRol(u.getRol()));
                add(izq(tope(rol)));
                add(Box.createVerticalStrut(12));
                add(izq(mensaje));
                add(Box.createVerticalStrut(14));
                add(izq(Ui.antetitulo("Sobre mi")));
                add(Box.createVerticalStrut(4));
                add(izq(sobre));
                add(Box.createVerticalStrut(14));
                add(izq(Ui.antetitulo("En NexFlow Core desde")));
                add(Box.createVerticalStrut(4));
                add(izq(Ui.texto(vacio(u.getFechaAlta()), Tema.TEXTO, 13)));
                add(Box.createVerticalGlue());
                actualizar();
            }

            void actualizar() {
                avatar.mostrar(u, pf);
                nombre.setText(pf.nombreVisible(u));
                completo.setText(pf.getAlias().isBlank() ? u.getEmail() : u.getNombreCompleto());
                mensaje.setIcon(Iconos.punto(Avatar.colorEstado(pf.getEstado()), 9));
                mensaje.setIconTextGap(8);
                mensaje.setText(html(pf.getMensaje().isBlank() ? pf.getEstado() : pf.getEstado() + " - " + pf.getMensaje(), 165));
                sobre.setText(html(pf.getSobreMi().isBlank() ? "Todavia no has escrito nada" : pf.getSobreMi(), 172));
                sobre.setForeground(pf.getSobreMi().isBlank() ? Tema.TEXTO_TENUE : Tema.TEXTO);
                repaint();
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // aqui la franja de color de arriba
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Avatar.colorDe(u, pf));
                g2.setClip(0, 0, getWidth(), Tema.px(56));
                g2.fillRoundRect(0, 0, getWidth() - 1, Tema.px(80), 18, 18);
                g2.dispose();
            }
        }

        // ---------------- Privacidad y datos ----------------

        private JComponent paginaPrivacidad() {
            Usuario u = Sesion.usuario();
            JPanel p = pagina("Privacidad y datos");
            p.add(nota("Aqui puedes ver donde se guarda cada cosa y descargar una copia de tus datos"));
            p.add(subtitulo("Donde estan tus datos"));
            p.add(fila("Tu cuenta: correo, contrasena y rol", Sesion.repo().descripcion() + ". La contrasena nunca se guarda en texto plano", null));
            p.add(fila("Pedidos, consultas, flujos y tu perfil personalizado", "Base de datos SQLite de este ordenador (" + Config.rutaBaseDatos() + ")", null));
            p.add(fila("Tus ajustes", "Fichero datos/preferencias.properties de este ordenador", null));

            p.add(subtitulo("Tus datos"));
            p.add(fila("Descargar mis datos", "Un fichero JSON con tu cuenta, tu perfil, tus pedidos, tus consultas y tu actividad (sin contrasena ni foto)",
                    boton("Exportar", Boton.Tipo.PRIMARIO, () -> exportar(u))));
            p.add(fila("Olvidar el correo del inicio de sesion", "Borra el correo que se recuerda en el login de este ordenador",
                    boton("Olvidar", Boton.Tipo.SECUNDARIO, () -> {
                        Preferencias.setCorreoRecordado("");
                        Preferencias.guardar();
                        Aviso.mostrar(this, "Listo", "Ya no se recuerda ningun correo en este ordenador", Tema.VERDE);
                    })));
            p.add(fila("Darse de baja", "Para borrar tu cuenta pidelo en Ayuda: un administrador la elimina de " + Sesion.repo().descripcion(),
                    boton("Ir a Ayuda", Boton.Tipo.SECUNDARIO, () -> cerrarEIr("ayuda"))));
            return p;
        }

        // aqui junto los datos del usuario en un JSON y lo guardo donde diga
        private void exportar(Usuario u) {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Guardar mis datos");
            fc.setSelectedFile(new File("mis_datos_nexflow.json"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            File destino = fc.getSelectedFile();
            Tarea.ejecutar(() -> {
                JsonObject j = new JsonObject();
                j.addProperty("exportado", com.easyautomation.nexflow.datos.BaseDatos.ahora());
                JsonObject cuenta = new JsonObject();
                cuenta.addProperty("id", u.getId());
                cuenta.addProperty("nombre", u.getNombre());
                cuenta.addProperty("apellidos", u.getApellidos());
                cuenta.addProperty("email", u.getEmail());
                cuenta.addProperty("telefono", u.getTelefono());
                cuenta.addProperty("empresa", u.getEmpresa());
                cuenta.addProperty("rol", u.getRol().getTexto());
                cuenta.addProperty("alta", u.getFechaAlta());
                j.add("cuenta", cuenta);
                Perfil pf = Sesion.perfil();
                JsonObject perfil = new JsonObject();
                perfil.addProperty("alias", pf.getAlias());
                perfil.addProperty("estado", pf.getEstado());
                perfil.addProperty("mensaje", pf.getMensaje());
                perfil.addProperty("sobreMi", pf.getSobreMi());
                perfil.addProperty("tieneFoto", pf.getFoto() != null);
                j.add("perfil", perfil);
                var gson = new GsonBuilder().setPrettyPrinting().create();
                j.add("pedidos", gson.toJsonTree(TiendaDAO.listarPedidos(u.getId())));
                j.add("consultas", gson.toJsonTree(AyudaDAO.listar(u.getId())));
                JsonArray act = new JsonArray();
                for (String[] a : ActividadDAO.deUsuario(u.getEmail(), "", 1000)) {
                    JsonObject o = new JsonObject();
                    o.addProperty("fecha", a[0]);
                    o.addProperty("accion", a[1]);
                    act.add(o);
                }
                j.add("actividad", act);
                try {
                    Files.writeString(destino.toPath(), gson.toJson(j), StandardCharsets.UTF_8);
                } catch (IOException e) {
                    throw new ErrorApp("No se pudo guardar el fichero");
                }
                return destino.getName();
            }, nombre -> {
                ActividadDAO.registrar(u.getEmail(), "Exporto sus datos");
                Aviso.mostrar(this, "Datos exportados", "Guardados en " + nombre, Tema.VERDE);
            }, error -> Dialogos.error(this, "No se pudo exportar", error));
        }

        // ---------------- Dispositivos y sesiones ----------------

        private JComponent paginaDispositivos() {
            Usuario u = Sesion.usuario();
            JPanel p = pagina("Dispositivos y sesiones");
            p.add(nota("La sesion de NexFlow Core es de este ordenador. Aqui ves desde donde estas y tus ultimos accesos"));
            p.add(subtitulo("Este dispositivo"));
            String equipo;
            try {
                equipo = InetAddress.getLocalHost().getHostName();
            } catch (IOException e) {
                equipo = "Este ordenador";
            }
            Tarjeta t = new Tarjeta(new BorderLayout(16, 0));
            JLabel icono = new JLabel(Iconos.engranaje(Tema.CIAN, Tema.px(34)));
            t.add(icono, BorderLayout.WEST);
            JPanel textos = new JPanel(new GridLayout(3, 1, 0, 3));
            textos.setOpaque(false);
            textos.add(Ui.titulo(equipo, 16));
            textos.add(Ui.texto(System.getProperty("os.name") + "  -  Java " + System.getProperty("java.version"), Tema.TEXTO_SUAVE, 13));
            textos.add(Ui.texto("Sesion iniciada a las " + Sesion.horaInicio() + "  -  usuarios en " + Sesion.repo().descripcion(), Tema.TEXTO_TENUE, 12));
            t.add(textos, BorderLayout.CENTER);
            JPanel b = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 12));
            b.setOpaque(false);
            b.add(boton("Cerrar sesion", Boton.Tipo.PELIGRO, () -> {
                res.cerrarSesion = true;
                dispose();
            }));
            t.add(b, BorderLayout.EAST);
            p.add(ancho(t));

            p.add(subtitulo("Ultimos inicios de sesion"));
            List<String[]> inicios = ActividadDAO.deUsuario(u.getEmail(), "Inicio de sesion", 6);
            if (inicios.isEmpty()) p.add(nota("Todavia no hay inicios de sesion registrados"));
            for (String[] a : inicios) {
                p.add(fila(a[1], a[0], null));
            }
            p.add(subtitulo("Tu actividad reciente"));
            List<String[]> acciones = ActividadDAO.deUsuario(u.getEmail(), "", 8);
            for (String[] a : acciones) {
                p.add(fila(a[1], a[0], null));
            }
            return p;
        }

        // ---------------- Notificaciones ----------------

        private JComponent paginaNotificaciones() {
            JPanel p = pagina("Notificaciones");
            p.add(nota("Los avisos salen abajo a la derecha de la ventana y se quitan solos a los pocos segundos"));
            p.add(subtitulo("Avisos"));
            p.add(fila("Resumen al entrar", "Al iniciar sesion te dice lo que tienes pendiente: pedidos, consultas o flujos segun tu rol",
                    interruptor(Preferencias.resumenAlEntrar(), Preferencias::setResumenAlEntrar)));
            p.add(fila("Avisar antes del cierre por inactividad", "Un minuto antes de cerrar la sesion por no usar la app",
                    interruptor(Preferencias.avisoInactividad(), Preferencias::setAvisoInactividad)));
            p.add(fila("Sonido en los avisos", "Hace el sonido del sistema cuando sale un aviso",
                    interruptor(Preferencias.sonido(), Preferencias::setSonido)));
            p.add(fila("Probar", "Ensena un aviso de ejemplo", boton("Probar aviso", Boton.Tipo.SECUNDARIO,
                    () -> Aviso.mostrar(this, "Asi se ven los avisos", "Por ejemplo: tienes 2 consultas abiertas esperando respuesta", Tema.CIAN))));
            return p;
        }

        // ------------------------------------------------------------------
        // AJUSTES DE LA APP

        private JComponent paginaApariencia() {
            JPanel p = pagina("Apariencia");
            p.add(subtitulo("Tema"));
            Selector tema = new Selector(new String[]{"Oscuro", "Claro"}, Preferencias.temaClaro() ? 1 : 0);
            tema.alCambiar = () -> {
                Preferencias.setTemaClaro(tema.elegido == 1);
                cambiarApariencia();
            };
            p.add(fila("Tema de la app", "El oscuro es el de nuestra web; el claro se lee mejor con mucha luz", tema));

            p.add(subtitulo("Color de acento"));
            Color[] acentos = new Color[Preferencias.ACENTOS.length];
            for (int i = 0; i < acentos.length; i++) acentos[i] = Tema.acento(i);
            Muestras m = new Muestras(acentos, Preferencias.acento(), i -> {
                Preferencias.setAcento(i);
                cambiarApariencia();
            });
            p.add(fila("Color de botones y enlaces", "Actual: " + Preferencias.ACENTOS[Preferencias.acento()], m));

            p.add(subtitulo("Tamano de letra"));
            Selector letra = new Selector(Preferencias.TAMANOS, Preferencias.tamanoLetra());
            letra.alCambiar = () -> {
                Preferencias.setTamanoLetra(letra.elegido);
                cambiarApariencia();
            };
            p.add(fila("Tamano", "Agranda o encoge todos los textos y ventanas", letra));

            // aqui una vista previa de como queda un mensaje con estos colores
            p.add(subtitulo("Vista previa"));
            Tarjeta t = new Tarjeta(new BorderLayout(12, 0));
            if (Sesion.activa()) {
                t.add(new Avatar(Tema.px(40), false), BorderLayout.WEST);
            } else {
                t.add(new JLabel(Tema.imagen("simbolo.png", 60, 31)), BorderLayout.WEST);
            }
            JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
            textos.setOpaque(false);
            JLabel quien = Ui.titulo("Flowy", 14);
            quien.setForeground(Tema.CIAN);
            textos.add(quien);
            textos.add(Ui.texto("Tu flujo Avisar de pedidos nuevos se ha ejecutado sin errores", Tema.TEXTO_SUAVE, 13));
            t.add(textos, BorderLayout.CENTER);
            JPanel bb = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
            bb.setOpaque(false);
            bb.add(new Boton("Ver flujo"));
            t.add(bb, BorderLayout.EAST);
            p.add(ancho(t));
            return p;
        }

        private JComponent paginaAccesibilidad() {
            JPanel p = pagina("Accesibilidad");
            p.add(fila("Alto contraste", "Los textos grises pasan a ser blancos (o negros en el tema claro) y los bordes se marcan mas",
                    interruptor(Preferencias.altoContraste(), b -> {
                        Preferencias.setAltoContraste(b);
                        cambiarApariencia();
                    })));
            p.add(fila("Descripciones al pasar el raton", "Muestra una explicacion corta al dejar el raton encima de algunos botones",
                    interruptor(Preferencias.tooltips(), b -> {
                        Preferencias.setTooltips(b);
                        javax.swing.ToolTipManager.sharedInstance().setEnabled(b);
                    })));
            p.add(fila("Tamano de letra", "Ahora: " + Preferencias.TAMANOS[Preferencias.tamanoLetra()],
                    boton("Cambiar", Boton.Tipo.SECUNDARIO, () -> ir("apariencia"))));
            p.add(fila("Teclado", "Tab y Mayus+Tab para moverte entre campos, Intro para enviar los formularios y Esc para cerrar los Ajustes", null));
            return p;
        }

        private JComponent paginaSesion() {
            JPanel p = pagina("Sesion y seguridad");
            int minutosEnv;
            try {
                minutosEnv = Integer.parseInt(Config.get("MINUTOS_INACTIVIDAD", "15"));
            } catch (NumberFormatException e) {
                minutosEnv = 15;
            }
            String[] textos = new String[Preferencias.MINUTOS.length];
            int pos = 0;
            for (int i = 0; i < textos.length; i++) {
                int m = Preferencias.MINUTOS[i];
                textos[i] = m == 0 ? "Lo del .env (" + minutosEnv + " min)" : m + " minutos";
                if (m == Preferencias.minutosInactividad()) pos = i;
            }
            JComboBox<String> minutos = Ui.combo(textos);
            minutos.setSelectedIndex(pos);
            minutos.addActionListener(e -> {
                Preferencias.setMinutosInactividad(Preferencias.MINUTOS[minutos.getSelectedIndex()]);
                Preferencias.guardar();
            });
            minutos.setPreferredSize(new Dimension(Tema.px(200), Tema.px(36)));
            p.add(fila("Cerrar la sesion por inactividad", "Si no tocas el raton ni el teclado durante este tiempo la sesion se cierra sola", minutos));
            p.add(fila("Pedir confirmacion al cerrar sesion", "Pregunta antes de salir para no cerrar sin querer",
                    interruptor(Preferencias.confirmarCerrarSesion(), Preferencias::setConfirmarCerrarSesion)));
            p.add(fila("Recordar mi correo", "Al abrir la app el correo ya aparece escrito y solo tienes que poner la contrasena",
                    interruptor(Preferencias.recordarCorreo(), Preferencias::setRecordarCorreo)));
            p.add(fila("Bloqueo por intentos fallidos", "Tras varios intentos con la contrasena mal la cuenta se bloquea un rato (siempre activo)", null));
            return p;
        }

        private JComponent paginaIdioma() {
            JPanel p = pagina("Idioma y hora");
            p.add(fila("Idioma", "De momento la app solo esta en espanol", Ui.pildora("Espanol (Espana)", Tema.CIAN)));
            p.add(fila("Formato de 24 horas", "17:30 en vez de 05:30 PM (se aplica al volver a iniciar sesion)",
                    interruptor(Preferencias.hora24(), Preferencias::setHora24)));
            p.add(fila("Reloj en la barra de abajo", "Muestra la hora actual junto al contador de inactividad",
                    interruptor(Preferencias.relojBarra(), Preferencias::setRelojBarra)));
            return p;
        }

        private JComponent paginaAvanzado() {
            JPanel p = pagina("Avanzado");
            p.add(fila("Pantalla de carga", "Muestra la animacion del logo al abrir la app",
                    interruptor(Preferencias.pantallaCarga(), Preferencias::setPantallaCarga)));
            p.add(fila("Carpeta de datos", "Abre la carpeta donde estan la base de datos SQLite y los ajustes",
                    boton("Abrir carpeta", Boton.Tipo.SECUNDARIO, () -> {
                        try {
                            Desktop.getDesktop().open(new File(Config.rutaBaseDatos()).getAbsoluteFile().getParentFile());
                        } catch (Exception e) {
                            Dialogos.error(this, "No se pudo abrir", "La carpeta es " + new File(Config.rutaBaseDatos()).getAbsoluteFile().getParent());
                        }
                    })));
            p.add(fila("Modo de datos", "MODO_DATOS del .env: " + Config.get("MODO_DATOS", "local") + ". Se cambia en el fichero .env y reiniciando la app", null));
            p.add(fila("Restablecer los ajustes", "Vuelve a poner todo como al principio (no borra tu cuenta ni tu perfil)",
                    boton("Restablecer", Boton.Tipo.PELIGRO, () -> {
                        if (Dialogos.confirmar(this, "Restablecer ajustes", "Se pondran los ajustes por defecto. Quieres continuar?", "Restablecer")) {
                            Preferencias.restablecer();
                            cambiarApariencia();
                        }
                    })));
            return p;
        }

        private JComponent paginaAcerca() {
            JPanel p = pagina("Acerca de NexFlow Core");
            p.add(izq(new JLabel(Tema.logo(300, 146))));
            p.add(Box.createVerticalStrut(10));
            p.add(fila("Version", "NexFlow Core 1.0 - aplicacion de escritorio de EasyAutomation", null));
            p.add(fila("Equipo", "Lucas Herrera Moreno, Manuel Delgado Lopes y Karlos Gorrochategui Perez (2 DAM)", null));
            p.add(fila("Tecnologias", "Java 17, Swing, Maven, SQLite, Firebase Authentication y Firestore, Google OAuth y Gson", null));
            p.add(fila("Este ordenador", System.getProperty("os.name") + " - Java " + System.getProperty("java.version"), null));
            return p;
        }

        // ------------------------------------------------------------------
        // utilidades

        private static JComponent izq(JComponent c) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            return c;
        }

        // aqui evito que en un BoxLayout un componente se estire hacia abajo
        private static JComponent tope(JComponent c) {
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
            return c;
        }

        private static String html(String texto, int ancho) {
            String t = texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
            return "<html><div style='width:" + Tema.px(ancho) + "px'>" + t + "</div></html>";
        }

        private static DocumentListener cambios(Runnable r) {
            return new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { r.run(); }
                public void removeUpdate(DocumentEvent e) { r.run(); }
                public void changedUpdate(DocumentEvent e) { r.run(); }
            };
        }
    }

    // ======================================================================

    // aqui una fila de botones donde solo uno esta marcado (como un interruptor de varias opciones)
    static class Selector extends JPanel {
        int elegido;
        Runnable alCambiar = () -> { };
        private final Opcion[] opciones;

        Selector(String[] textos, int inicial) {
            super(new GridLayout(1, textos.length, 6, 0));
            setOpaque(false);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            opciones = new Opcion[textos.length];
            for (int i = 0; i < textos.length; i++) {
                int n = i;
                opciones[i] = new Opcion(textos[i]);
                opciones[i].addActionListener(e -> elegir(n));
                add(opciones[i]);
            }
            elegido = inicial;
        }

        void elegir(int i) {
            if (i == elegido) return;
            elegido = i;
            repaint();
            alCambiar.run();
        }

        // aqui cada opcion: rellena del color de acento si esta elegida, con borde si no
        class Opcion extends JButton {
            Opcion(String texto) {
                super(texto);
                setFont(Tema.fuente(Font.BOLD, 13));
                setFocusPainted(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
            }

            @Override
            protected void paintComponent(Graphics g) {
                boolean activa = opciones[elegido] == this;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(activa ? Tema.CIAN : (getModel().isRollover() ? Tema.PANEL_2 : Tema.CAMPO));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(activa ? Tema.CIAN : Tema.BORDE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                setForeground(activa ? Tema.SOBRE_COLOR : Tema.TEXTO_SUAVE);
                super.paintComponent(g);
            }
        }
    }

    // aqui una fila de circulos de color para elegir uno (el elegido lleva un anillo)
    static class Muestras extends JPanel {
        private final Color[] colores;
        private int elegido;

        Muestras(Color[] colores, int inicial, Consumer<Integer> alElegir) {
            this.colores = colores;
            this.elegido = inicial;
            setOpaque(false);
            int d = Tema.px(30), hueco = 10;
            setPreferredSize(new Dimension(colores.length * (d + hueco), d + 8));
            setMaximumSize(getPreferredSize());
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int i = e.getX() / (d + hueco);
                    if (i >= 0 && i < colores.length && i != elegido) {
                        elegido = i;
                        repaint();
                        alElegir.accept(i);
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int d = Tema.px(30), hueco = 10;
            for (int i = 0; i < colores.length; i++) {
                int x = i * (d + hueco) + 4;
                g2.setColor(colores[i]);
                g2.fillOval(x, 4, d, d);
                if (i == elegido) {
                    g2.setColor(Tema.TEXTO);
                    g2.setStroke(new java.awt.BasicStroke(2.5f));
                    g2.drawOval(x - 3, 1, d + 6, d + 6);
                }
            }
            g2.dispose();
        }
    }
}
