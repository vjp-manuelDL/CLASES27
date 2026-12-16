package com.easyautomation.nexflow.ui;

import com.easyautomation.nexflow.config.Config;
import com.easyautomation.nexflow.config.Preferencias;
import com.easyautomation.nexflow.datos.ActividadDAO;
import com.easyautomation.nexflow.datos.RepositorioUsuarios;
import com.easyautomation.nexflow.datos.UsuariosPrueba;
import com.easyautomation.nexflow.modelo.Usuario;
import com.easyautomation.nexflow.servicio.Validador;
import com.easyautomation.nexflow.ui.comp.Boton;
import com.easyautomation.nexflow.ui.comp.Campo;
import com.easyautomation.nexflow.ui.comp.Dialogos;
import com.easyautomation.nexflow.ui.comp.Iconos;
import com.easyautomation.nexflow.ui.comp.Tarea;
import com.easyautomation.nexflow.ui.comp.Tarjeta;
import com.easyautomation.nexflow.ui.comp.Ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.text.JTextComponent;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.function.Consumer;

// aqui esta la ventana de inicio de sesion y de registro
public class VentanaAcceso extends JFrame {

    private final RepositorioUsuarios repo;
    private final Consumer<Usuario> alEntrar;
    private final Runnable alRecargar;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenedor = new JPanel(tarjetas);

    // campos del login
    private final Campo loginEmail = new Campo("nombre@empresa.com");
    private final Campo.Clave loginClave = new Campo.Clave("Tu contrasena");
    private final JLabel errLoginEmail = Ui.error();
    private final JLabel errLoginClave = Ui.error();
    private final JLabel errLogin = Ui.error();
    private final Boton botonEntrar = new Boton("Entrar");
    private final Boton botonGoogle = new Boton("Continuar con Google", Boton.Tipo.SECUNDARIO);

    // campos del registro
    private final Campo regNombre = new Campo("Manuel");
    private final Campo regApellidos = new Campo("Delgado Lopes");
    private final Campo regEmail = new Campo("nombre@empresa.com");
    private final Campo regTelefono = new Campo("600123123 (opcional)");
    private final Campo regEmpresa = new Campo("Nombre de tu empresa (opcional)");
    private final Campo.Clave regClave = new Campo.Clave("Minimo 8 caracteres");
    private final Campo.Clave regClave2 = new Campo.Clave("Repite la contrasena");
    private final JCheckBox regAcepto = Ui.check("Acepto las condiciones de uso y la politica de privacidad");
    private final JLabel[] errReg = new JLabel[8];
    private final Boton botonCrear = new Boton("Crear cuenta");

    public VentanaAcceso(RepositorioUsuarios repo, Consumer<Usuario> alEntrar, Runnable alRecargar) {
        this.repo = repo;
        this.alEntrar = alEntrar;
        this.alRecargar = alRecargar;
        setTitle("NexFlow Core - Acceso");
        setIconImages(Tema.iconos());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(Tema.ventana(1120, 740));
        setMinimumSize(new Dimension(980, 700));
        setLocationRelativeTo(null);

        for (int i = 0; i < errReg.length; i++) {
            errReg[i] = Ui.error();
        }

        JPanel raiz = new JPanel(new GridLayout(1, 2));
        raiz.setBackground(Tema.FONDO);
        raiz.add(crearPanelMarca());

        // aqui la parte derecha cambia entre el login y el registro
        contenedor.setOpaque(false);
        contenedor.add(crearLogin(), "login");
        contenedor.add(crearRegistro(), "registro");
        JPanel centrado = new JPanel(new GridBagLayout());
        centrado.setOpaque(false);
        centrado.add(contenedor);
        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setBackground(Tema.FONDO);
        derecha.add(crearBarraAjustes(), BorderLayout.NORTH);
        derecha.add(centrado, BorderLayout.CENTER);
        raiz.add(derecha);
        setContentPane(raiz);

        // aqui si en Ajustes esta marcado recordar el correo, lo relleno y paso a la contrasena
        if (Preferencias.recordarCorreo() && !Preferencias.correoRecordado().isEmpty()) {
            loginEmail.setText(Preferencias.correoRecordado());
            addWindowListener(new WindowAdapter() {
                @Override
                public void windowOpened(WindowEvent e) {
                    loginClave.requestFocusInWindow();
                }
            });
        }
    }

    // aqui la rueda de ajustes de arriba a la derecha (tema y letra tambien en el login)
    private JPanel crearBarraAjustes() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        barra.setOpaque(false);
        barra.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 16));
        Boton ajustes = new Boton("", Boton.Tipo.SECUNDARIO);
        ajustes.setIcon(Iconos.engranaje(Tema.TEXTO_SUAVE, Tema.px(20)));
        ajustes.setToolTipText("Ajustes");
        ajustes.setBorder(BorderFactory.createEmptyBorder(9, 11, 9, 11));
        ajustes.addActionListener(e -> {
            // aqui sin sesion solo salen los ajustes de la app (tema, letra, accesibilidad...)
            if (VentanaAjustes.mostrar(this, "apariencia").redibujar) {
                alRecargar.run();
            }
        });
        barra.add(ajustes);
        return barra;
    }

    // ---------------- parte izquierda con el logo ----------------

    private JPanel crearPanelMarca() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Tema.DEGRADADO, getWidth(), getHeight(), Tema.FONDO));
                g2.fillRect(0, 0, getWidth(), getHeight());
                // aqui un brillo azul suave de fondo como en la web
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(47, 143, 232, 30));
                g2.fillOval(getWidth() - 260, -120, 420, 420);
                g2.setColor(new Color(245, 162, 58, 18));
                g2.fillOval(-140, getHeight() - 220, 360, 360);
                g2.dispose();
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(56, 56, 40, 48));

        JLabel logo = new JLabel(Tema.logo(400, 195));
        p.add(izquierda(logo));
        p.add(Box.createVerticalStrut(26));
        p.add(izquierda(Ui.titulo("Conecta tus sistemas", 30)));
        JLabel naranja = Ui.titulo("Libera a tu equipo", 30);
        naranja.setForeground(Tema.NARANJA);
        p.add(izquierda(naranja));
        p.add(Box.createVerticalStrut(14));
        p.add(izquierda(Ui.texto("<html><div style='width:310px'>NexFlow Core une tu CRM, ERP, correo y bases de datos en un solo flujo y automatiza las tareas repetitivas de tu empresa</div></html>", Tema.TEXTO_SUAVE, 15)));
        p.add(Box.createVerticalStrut(22));
        for (String s : new String[]{"Integracion por API y robots RPA", "Despliegue en la nube o en tus servidores", "Panel de control con todas las ejecuciones"}) {
            JLabel l = Ui.texto(s, Tema.TEXTO, 14);
            l.setIcon(Iconos.check(Tema.CIAN, 16));
            l.setIconTextGap(10);
            l.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            p.add(izquierda(l));
        }
        p.add(Box.createVerticalGlue());
        // aqui digo donde se guardan los usuarios (local o firebase)
        Color c = Config.usarFirebase() ? Tema.NARANJA : Tema.VERDE;
        p.add(izquierda(Ui.pildora("Usuarios en: " + repo.descripcion(), c)));
        return p;
    }

    private static JComponent izquierda(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    // ---------------- formulario de login ----------------

    private JPanel crearLogin() {
        Tarjeta t = new Tarjeta(null);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.setBorder(BorderFactory.createEmptyBorder(34, 36, 30, 36));
        boolean conGoogle = repo.permiteGoogle();
        t.setPreferredSize(new Dimension(Tema.px(430), Tema.px(conGoogle ? 600 : 560)));

        t.add(izquierda(Ui.antetitulo("Bienvenido de nuevo")));
        t.add(Box.createVerticalStrut(8));
        t.add(izquierda(Ui.titulo("Iniciar sesion", 28)));
        t.add(Box.createVerticalStrut(4));
        t.add(izquierda(Ui.texto("Accede con tu cuenta de NexFlow Core", Tema.TEXTO_SUAVE, 14)));
        t.add(Box.createVerticalStrut(24));

        t.add(izquierda(fila(Ui.grupo("Correo electronico", loginEmail, errLoginEmail))));
        t.add(Box.createVerticalStrut(6));
        t.add(izquierda(fila(Ui.grupo("Contrasena", loginClave, errLoginClave))));

        JCheckBox ver = Ui.check("Mostrar contrasena");
        ver.addActionListener(e -> loginClave.mostrar(ver.isSelected()));
        t.add(izquierda(ver));
        t.add(Box.createVerticalStrut(10));
        t.add(izquierda(errLogin));
        t.add(Box.createVerticalStrut(6));

        botonEntrar.addActionListener(e -> hacerLogin());
        t.add(izquierda(fila(botonEntrar)));
        // aqui el boton para entrar con la cuenta de Google vinculada (solo en modo Firebase)
        if (conGoogle) {
            t.add(Box.createVerticalStrut(10));
            botonGoogle.setIcon(Iconos.enlace(Tema.CIAN, Tema.px(18)));
            botonGoogle.setIconTextGap(10);
            botonGoogle.addActionListener(e -> hacerLoginGoogle());
            t.add(izquierda(fila(botonGoogle)));
        }
        t.add(Box.createVerticalStrut(18));

        JPanel enlaces = new JPanel(new BorderLayout());
        enlaces.setOpaque(false);
        enlaces.add(enlace("Crear una cuenta nueva", () -> {
            limpiarRegistro();
            tarjetas.show(contenedor, "registro");
        }), BorderLayout.WEST);
        enlaces.add(enlace("Usuarios de prueba", this::mostrarUsuariosPrueba), BorderLayout.EAST);
        t.add(izquierda(fila(enlaces)));

        // aqui abajo un recuadro con las medidas de seguridad de la cuenta
        t.add(Box.createVerticalGlue());
        Tarjeta seguridad = new Tarjeta(new GridLayout(0, 1, 0, 6), Tema.CAMPO, Tema.BORDE);
        seguridad.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        seguridad.add(Ui.antetitulo("Tu cuenta esta protegida"));
        seguridad.add(lineaCheck("Contrasenas guardadas cifradas, nunca en texto plano"));
        seguridad.add(lineaCheck("Bloqueo temporal tras varios intentos fallidos"));
        seguridad.add(lineaCheck("Cierre automatico tras " + Config.minutosInactividad() + " minutos sin actividad"));
        t.add(izquierda(fila(seguridad)));

        // aqui pulsar Enter en los campos tambien inicia sesion
        loginEmail.addActionListener(e -> loginClave.requestFocus());
        loginClave.addActionListener(e -> hacerLogin());
        return t;
    }

    // aqui compruebo los campos y llamo al login
    private void hacerLogin() {
        limpiarErrores(errLoginEmail, errLoginClave, errLogin);
        String email = loginEmail.getText().trim();
        String clave = loginClave.texto();
        boolean ok = mostrarError(loginEmail, errLoginEmail, Validador.email(email));
        ok &= mostrarError(loginClave, errLoginClave, Validador.obligatorio(clave, "La contrasena"));
        if (!ok) {
            return;
        }
        botonEntrar.setEnabled(false);
        botonEntrar.setText("Comprobando...");
        // aqui el login va en segundo plano para no congelar la ventana
        Tarea.ejecutar(() -> repo.login(email, clave), usuario -> {
            ActividadDAO.registrar(usuario.getEmail(), "Inicio de sesion");
            recordarCorreo(usuario.getEmail());
            botonEntrar.setEnabled(true);
            botonEntrar.setText("Entrar");
            loginClave.setText("");
            dispose();
            alEntrar.accept(usuario);
        }, error -> {
            botonEntrar.setEnabled(true);
            botonEntrar.setText("Entrar");
            errLogin.setText(error);
            Campo.marcarError(loginClave, true);
            ActividadDAO.registrar(email, "Intento de acceso fallido");
        });
    }

    // aqui entro con Google: se abre el navegador, se elige la cuenta y si esta vinculada se entra
    private void hacerLoginGoogle() {
        limpiarErrores(errLoginEmail, errLoginClave, errLogin);
        botonGoogle.setEnabled(false);
        botonEntrar.setEnabled(false);
        botonGoogle.setText("Esperando a Google...");
        Tarea.ejecutar(repo::loginGoogle, usuario -> {
            ActividadDAO.registrar(usuario.getEmail(), "Inicio de sesion con Google");
            recordarCorreo(usuario.getEmail());
            dispose();
            alEntrar.accept(usuario);
        }, error -> {
            botonGoogle.setEnabled(true);
            botonEntrar.setEnabled(true);
            botonGoogle.setText("Continuar con Google");
            errLogin.setText("<html><div style='width:" + Tema.px(350) + "px'>" + error + "</div></html>");
        });
    }

    // aqui guardo el correo para la proxima vez (si esta marcado en Ajustes)
    private void recordarCorreo(String correo) {
        if (Preferencias.recordarCorreo()) {
            Preferencias.setCorreoRecordado(correo);
            Preferencias.guardar();
        }
    }

    // aqui la ventana con los usuarios de prueba de cada rol
    private void mostrarUsuariosPrueba() {
        JPanel lista = new JPanel(new GridLayout(0, 1, 0, 8));
        lista.setOpaque(false);
        for (String[] u : UsuariosPrueba.LISTA) {
            Tarjeta fila = new Tarjeta(new BorderLayout(12, 0), Tema.CAMPO, Tema.BORDE);
            fila.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 10));
            JPanel textos = new JPanel(new GridLayout(2, 1));
            textos.setOpaque(false);
            textos.add(Ui.texto(u[3] + "   /   " + u[4], Tema.TEXTO, 14));
            textos.add(Ui.texto(u[1] + " " + u[2], Tema.TEXTO_TENUE, 12));
            fila.add(Ui.pildoraRol(com.easyautomation.nexflow.modelo.Rol.desdeTexto(u[6])), BorderLayout.WEST);
            fila.add(textos, BorderLayout.CENTER);
            Boton usar = new Boton("Usar", Boton.Tipo.SECUNDARIO);
            usar.addActionListener(e -> {
                loginEmail.setText(u[3]);
                loginClave.setText(u[4]);
                limpiarErrores(errLoginEmail, errLoginClave, errLogin);
                java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(usar);
                if (w != null) w.dispose();
            });
            fila.add(usar, BorderLayout.EAST);
            lista.add(fila);
        }
        String nota = Config.usarFirebase()
                ? "En modo Firebase estos usuarios se crean con el script de preparacion (ver README)"
                : "Pulsa Usar para rellenar el formulario con ese usuario";
        JPanel todo = new JPanel(new BorderLayout(0, 12));
        todo.setOpaque(false);
        todo.add(Ui.texto(nota, Tema.TEXTO_SUAVE, 13), BorderLayout.NORTH);
        todo.add(lista, BorderLayout.CENTER);
        todo.setPreferredSize(new Dimension(520, 380));
        Dialogos.ventana(this, "Usuarios de prueba", todo, "Cerrar");
    }

    // ---------------- formulario de registro ----------------

    private JPanel crearRegistro() {
        Tarjeta t = new Tarjeta(null);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.setBorder(BorderFactory.createEmptyBorder(26, 32, 24, 32));
        t.setPreferredSize(new Dimension(Tema.px(500), Tema.px(660)));

        t.add(izquierda(Ui.antetitulo("Nuevo cliente")));
        t.add(Box.createVerticalStrut(6));
        t.add(izquierda(Ui.titulo("Crear cuenta", 26)));
        t.add(Box.createVerticalStrut(14));

        t.add(izquierda(dos(Ui.grupo("Nombre *", regNombre, errReg[0]), Ui.grupo("Apellidos *", regApellidos, errReg[1]))));
        t.add(izquierda(fila(Ui.grupo("Correo electronico *", regEmail, errReg[2]))));
        t.add(izquierda(dos(Ui.grupo("Telefono", regTelefono, errReg[3]), Ui.grupo("Empresa", regEmpresa, errReg[4]))));
        t.add(izquierda(fila(Ui.grupo("Contrasena *", regClave, null))));
        t.add(izquierda(fila(new BarraFuerza(regClave))));
        t.add(izquierda(fila(errReg[5])));
        t.add(izquierda(fila(Ui.grupo("Repetir contrasena *", regClave2, errReg[6]))));
        t.add(izquierda(regAcepto));
        t.add(izquierda(errReg[7]));
        t.add(Box.createVerticalStrut(6));

        botonCrear.addActionListener(e -> hacerRegistro());
        t.add(izquierda(fila(botonCrear)));
        t.add(Box.createVerticalStrut(12));
        t.add(izquierda(enlace("Ya tengo cuenta, volver al inicio de sesion", this::volverAlLogin)));
        return t;
    }

    // aqui valido TODO el formulario y si esta bien creo la cuenta
    private void hacerRegistro() {
        limpiarErrores(errReg);
        boolean ok = mostrarError(regNombre, errReg[0], Validador.nombre(regNombre.getText(), "El nombre"));
        ok &= mostrarError(regApellidos, errReg[1], Validador.nombre(regApellidos.getText(), "Los apellidos"));
        ok &= mostrarError(regEmail, errReg[2], Validador.email(regEmail.getText()));
        ok &= mostrarError(regTelefono, errReg[3], Validador.telefono(regTelefono.getText()));
        ok &= mostrarError(regClave, errReg[5], Validador.password(regClave.texto()));
        ok &= mostrarError(regClave2, errReg[6], Validador.repetir(regClave.texto(), regClave2.texto()));
        if (!regAcepto.isSelected()) {
            errReg[7].setText("Tienes que aceptar las condiciones para crear la cuenta");
            ok = false;
        }
        if (!ok) {
            return;
        }
        Usuario nuevo = new Usuario();
        nuevo.setNombre(regNombre.getText().trim());
        nuevo.setApellidos(regApellidos.getText().trim());
        nuevo.setEmail(regEmail.getText().trim());
        nuevo.setTelefono(regTelefono.getText().replace(" ", ""));
        nuevo.setEmpresa(regEmpresa.getText().trim());

        botonCrear.setEnabled(false);
        botonCrear.setText("Creando cuenta...");
        Tarea.ejecutar(() -> repo.registrar(nuevo, regClave.texto()), u -> {
            ActividadDAO.registrar(u.getEmail(), "Registro de cuenta nueva (Cliente)");
            botonCrear.setEnabled(true);
            botonCrear.setText("Crear cuenta");
            Dialogos.exito(this, "Cuenta creada", "Tu cuenta se ha creado correctamente, " + u.getNombre() + ". Ya puedes iniciar sesion con tu correo y tu contrasena");
            volverAlLogin();
            loginEmail.setText(u.getEmail());
            loginClave.requestFocus();
        }, error -> {
            botonCrear.setEnabled(true);
            botonCrear.setText("Crear cuenta");
            // aqui si el correo esta repetido lo marco en su campo
            if (error.contains("correo")) {
                mostrarError(regEmail, errReg[2], error);
            } else {
                errReg[7].setText(error);
            }
        });
    }

    // aqui una linea de texto con un check verde delante
    private JLabel lineaCheck(String texto) {
        JLabel l = Ui.texto(texto, Tema.TEXTO_SUAVE, 13);
        l.setIcon(Iconos.check(Tema.VERDE, 14));
        l.setIconTextGap(8);
        return l;
    }

    // aqui vuelvo al login limpio (sin errores antiguos)
    private void volverAlLogin() {
        limpiarErrores(errLoginEmail, errLoginClave, errLogin);
        Campo.marcarError(loginEmail, false);
        Campo.marcarError(loginClave, false);
        loginClave.setText("");
        tarjetas.show(contenedor, "login");
    }

    private void limpiarRegistro() {
        for (JTextComponent c : new JTextComponent[]{regNombre, regApellidos, regEmail, regTelefono, regEmpresa, regClave, regClave2}) {
            c.setText("");
            Campo.marcarError(c, false);
        }
        regAcepto.setSelected(false);
        limpiarErrores(errReg);
    }

    // ---------------- ayudas ----------------

    // aqui pongo el texto del error debajo del campo y lo marco en rojo (devuelve true si no hay error)
    private boolean mostrarError(JTextComponent campo, JLabel etiqueta, String error) {
        Campo.marcarError(campo, error != null);
        etiqueta.setText(error == null ? " " : error);
        return error == null;
    }

    private void limpiarErrores(JLabel... etiquetas) {
        for (JLabel l : etiquetas) {
            l.setText(" ");
        }
    }

    // aqui hago que un componente ocupe todo el ancho
    private JComponent fila(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    // aqui pongo dos campos uno al lado del otro
    private JComponent dos(JComponent a, JComponent b) {
        JPanel p = new JPanel(new GridLayout(1, 2, 12, 0));
        p.setOpaque(false);
        p.add(a);
        p.add(b);
        return fila(p);
    }

    // aqui un texto que se comporta como un enlace
    private JLabel enlace(String texto, Runnable accion) {
        JLabel l = Ui.texto(texto, Tema.CIAN, 13);
        l.setFont(Tema.fuente(Font.BOLD, 13));
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { accion.run(); }
            @Override
            public void mouseEntered(MouseEvent e) { l.setForeground(Tema.TEXTO); }
            @Override
            public void mouseExited(MouseEvent e) { l.setForeground(Tema.CIAN); }
        });
        return l;
    }
}
