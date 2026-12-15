package com.easyautomation.nexflow.ui.secciones;

import com.easyautomation.nexflow.datos.ActividadDAO;
import com.easyautomation.nexflow.modelo.Usuario;
import com.easyautomation.nexflow.servicio.Sesion;
import com.easyautomation.nexflow.servicio.Validador;
import com.easyautomation.nexflow.ui.BarraFuerza;
import com.easyautomation.nexflow.ui.Tema;
import com.easyautomation.nexflow.ui.comp.Boton;
import com.easyautomation.nexflow.ui.comp.Campo;
import com.easyautomation.nexflow.ui.comp.Avatar;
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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.text.JTextComponent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;

// aqui el usuario puede ver y cambiar sus datos y su contrasena
// y tambien vincular su cuenta de Google para entrar sin escribir la contrasena
public class SeccionPerfil extends Seccion {

    private final Runnable alCambiar;
    private final Runnable alPersonalizar;

    // ficha de la izquierda
    private final JLabel nombreFicha = Ui.titulo("", 18);
    private final JLabel emailFicha = Ui.texto("", Tema.TEXTO_SUAVE, 14);
    private final JPanel rolFicha = new JPanel();
    private final JLabel altaFicha = Ui.texto("", Tema.TEXTO_TENUE, 13);

    // datos personales
    private final Campo nombre = new Campo("Nombre");
    private final Campo apellidos = new Campo("Apellidos");
    private final Campo email = new Campo("Correo");
    private final Campo telefono = new Campo("Telefono");
    private final Campo empresa = new Campo("Empresa");
    private final JLabel[] err = {Ui.error(), Ui.error(), Ui.error(), Ui.error()};
    private final Boton guardar = new Boton("Guardar cambios");

    // contrasena
    private final Campo.Clave actual = new Campo.Clave("Contrasena actual");
    private final Campo.Clave nueva = new Campo.Clave("Nueva contrasena");
    private final Campo.Clave repetir = new Campo.Clave("Repite la nueva contrasena");
    private final JLabel[] errClave = {Ui.error(), Ui.error(), Ui.error()};
    private final Boton cambiarClave = new Boton("Cambiar contrasena", Boton.Tipo.NARANJA);

    // cuenta de Google
    private final JLabel estadoGoogle = Ui.texto(" ", Tema.TEXTO_SUAVE, 13);
    private final Boton vincular = new Boton("Vincular con Google");
    private final Boton desvincular = new Boton("Desvincular", Boton.Tipo.SECUNDARIO);

    public SeccionPerfil(Runnable alCambiar, Runnable alPersonalizar) {
        super("Mi perfil", "Consulta y modifica tus datos personales");
        this.alCambiar = alCambiar;
        this.alPersonalizar = alPersonalizar;

        JPanel columnas = new JPanel(new BorderLayout(18, 0));
        columnas.setOpaque(false);
        columnas.add(crearFicha(), BorderLayout.WEST);

        JPanel derecha = new JPanel(new GridLayout(1, 2, 18, 0));
        derecha.setOpaque(false);
        derecha.add(crearDatos());
        derecha.add(crearClave());
        columnas.add(derecha, BorderLayout.CENTER);
        cuerpo.add(columnas, BorderLayout.NORTH);
        cuerpo.add(crearGoogle(), BorderLayout.CENTER);
    }

    // aqui la tarjeta para vincular la cuenta de Google (asi se puede entrar sin contrasena)
    private JPanel crearGoogle() {
        Tarjeta t = new Tarjeta(new BorderLayout(16, 0));
        t.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        JLabel icono = new JLabel(Iconos.enlace(Tema.CIAN, Tema.px(30)));
        t.add(icono, BorderLayout.WEST);
        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 4));
        textos.setOpaque(false);
        textos.add(Ui.titulo("Iniciar sesion con Google", 16));
        textos.add(estadoGoogle);
        t.add(textos, BorderLayout.CENTER);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        vincular.addActionListener(e -> vincularGoogle());
        desvincular.addActionListener(e -> desvincularGoogle());
        botones.add(desvincular);
        botones.add(vincular);
        t.add(botones, BorderLayout.EAST);
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.setOpaque(false);
        envoltorio.add(t, BorderLayout.NORTH);
        return envoltorio;
    }

    // aqui la ficha con el avatar, el nombre y el rol
    private JPanel crearFicha() {
        Tarjeta t = new Tarjeta(null);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.setPreferredSize(new Dimension(260, 420));
        // aqui la foto de perfil (o las iniciales) con el puntito de estado
        circuloIniciales = new Avatar(96, true);
        t.add(centrado(circuloIniciales));
        t.add(Box.createVerticalStrut(16));
        t.add(centrado(nombreFicha));
        t.add(Box.createVerticalStrut(4));
        t.add(centrado(emailFicha));
        t.add(Box.createVerticalStrut(12));
        rolFicha.setOpaque(false);
        t.add(centrado(rolFicha));
        t.add(Box.createVerticalStrut(16));
        t.add(centrado(altaFicha));
        t.add(Box.createVerticalStrut(14));
        // aqui el boton que abre Ajustes > Perfil para poner foto, alias y estado
        Boton personalizar = new Boton("Foto, alias y estado", Boton.Tipo.SECUNDARIO);
        personalizar.addActionListener(e -> alPersonalizar.run());
        t.add(centrado(personalizar));
        t.add(Box.createVerticalStrut(14));
        JLabel nota = Ui.texto("<html><div style='text-align:center;width:150px'>Tus datos se guardan en " + Sesion.repo().descripcion() + "</div></html>", Tema.TEXTO_TENUE, 12);
        t.add(centrado(nota));
        return t;
    }

    private Avatar circuloIniciales;

    // aqui el formulario de datos personales
    private JPanel crearDatos() {
        Tarjeta t = new Tarjeta(null);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.add(ancho(Ui.titulo("Datos personales", 18)));
        t.add(Box.createVerticalStrut(14));
        t.add(ancho(dos(Ui.grupo("Nombre *", nombre, err[0]), Ui.grupo("Apellidos *", apellidos, err[1]))));
        t.add(ancho(Ui.grupo("Correo electronico *", email, err[2])));
        t.add(ancho(dos(Ui.grupo("Telefono", telefono, err[3]), Ui.grupo("Empresa", empresa, Ui.error()))));
        t.add(Box.createVerticalStrut(14));
        guardar.addActionListener(e -> guardarDatos());
        t.add(ancho(guardar));
        // aqui en Firebase el correo no se cambia desde la app
        if (!Sesion.repo().permiteCambiarEmail()) {
            email.setEnabled(false);
            email.setToolTipText("En Firebase el correo se cambia verificando el nuevo correo");
        }
        return t;
    }

    // aqui el formulario para cambiar la contrasena
    private JPanel crearClave() {
        Tarjeta t = new Tarjeta(null);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.add(ancho(Ui.titulo("Cambiar contrasena", 18)));
        t.add(Box.createVerticalStrut(14));
        t.add(ancho(Ui.grupo("Contrasena actual *", actual, errClave[0])));
        t.add(ancho(Ui.grupo("Nueva contrasena *", nueva, null)));
        t.add(ancho(new BarraFuerza(nueva)));
        t.add(ancho(errClave[1]));
        t.add(ancho(Ui.grupo("Repetir nueva contrasena *", repetir, errClave[2])));
        JCheckBox ver = Ui.check("Mostrar contrasenas");
        ver.addActionListener(e -> {
            actual.mostrar(ver.isSelected());
            nueva.mostrar(ver.isSelected());
            repetir.mostrar(ver.isSelected());
        });
        t.add(ancho(ver));
        t.add(Box.createVerticalStrut(10));
        cambiarClave.addActionListener(e -> guardarClave());
        t.add(ancho(cambiarClave));
        return t;
    }

    @Override
    public void refrescar() {
        Usuario u = Sesion.usuario();
        if (u == null) {
            return;
        }
        // aqui relleno la ficha y el formulario con los datos actuales
        circuloIniciales.mostrar(u, Sesion.perfil());
        nombreFicha.setText("<html><div style='text-align:center;width:160px'>" + u.getNombreCompleto() + "</div></html>");
        emailFicha.setText(u.getEmail());
        rolFicha.removeAll();
        rolFicha.add(Ui.pildoraRol(u.getRol()));
        altaFicha.setText("Cliente desde " + (u.getFechaAlta() == null ? "-" : u.getFechaAlta()));
        if (u.getRol() != com.easyautomation.nexflow.modelo.Rol.CLIENTE) {
            altaFicha.setText("Alta: " + u.getFechaAlta());
        }
        nombre.setText(u.getNombre());
        apellidos.setText(u.getApellidos());
        email.setText(u.getEmail());
        telefono.setText(u.getTelefono());
        empresa.setText(u.getEmpresa());
        for (JLabel l : err) l.setText(" ");
        for (JLabel l : errClave) l.setText(" ");
        comprobarGoogle();
        repaint();
    }

    // ---------------- cuenta de Google ----------------

    // aqui miro si la cuenta ya tiene Google vinculado (en segundo plano porque pregunta a Firebase)
    private void comprobarGoogle() {
        desvincular.setVisible(false);
        if (!Sesion.repo().permiteGoogle()) {
            // aqui sin Firebase o sin cliente de Google no se puede vincular, solo explico por que
            vincular.setVisible(false);
            estadoGoogle.setText(Sesion.repo().descripcion().startsWith("Firebase")
                    ? "Falta el cliente de Google en el .env (GOOGLE_CLIENT_ID), mira el README"
                    : "Disponible cuando los usuarios estan en Firebase (MODO_DATOS=firebase)");
            return;
        }
        vincular.setVisible(true);
        vincular.setEnabled(false);
        estadoGoogle.setText("Comprobando...");
        Tarea.ejecutar(() -> {
            String correo = Sesion.repo().googleVinculado();
            return correo == null ? "" : correo;
        }, this::mostrarGoogle, error -> {
            vincular.setEnabled(true);
            estadoGoogle.setText("No se pudo comprobar: " + error);
        });
    }

    // aqui pongo el texto y los botones segun si hay cuenta vinculada o no
    private void mostrarGoogle(String correo) {
        boolean vinculada = !correo.isEmpty();
        estadoGoogle.setText(vinculada
                ? "Vinculada con " + correo + ". Puedes entrar con el boton Continuar con Google del inicio de sesion"
                : "Vincula tu cuenta de Google para entrar sin escribir la contrasena");
        estadoGoogle.setForeground(vinculada ? Tema.VERDE : Tema.TEXTO_SUAVE);
        vincular.setVisible(!vinculada);
        vincular.setEnabled(true);
        vincular.setText("Vincular con Google");
        desvincular.setVisible(vinculada);
        desvincular.setEnabled(true);
    }

    private void vincularGoogle() {
        vincular.setEnabled(false);
        vincular.setText("Esperando a Google...");
        estadoGoogle.setText("Elige tu cuenta en la ventana de Google que se ha abierto en el navegador");
        estadoGoogle.setForeground(Tema.TEXTO_SUAVE);
        Tarea.ejecutar(() -> Sesion.repo().vincularGoogle(), correo -> {
            ActividadDAO.registrar(Sesion.usuario().getEmail(), "Cuenta vinculada con Google (" + correo + ")");
            mostrarGoogle(correo);
            Dialogos.exito(this, "Cuenta vinculada", "Tu cuenta ya esta vinculada con " + correo
                    + ". La proxima vez pulsa Continuar con Google en el inicio de sesion y no tendras que escribir la contrasena");
        }, error -> {
            mostrarGoogle("");
            Dialogos.error(this, "No se pudo vincular", error);
        });
    }

    private void desvincularGoogle() {
        if (!Dialogos.confirmar(this, "Desvincular Google", "Ya no podras entrar con Google, solo con tu correo y tu contrasena. Quieres continuar?", "Desvincular")) {
            return;
        }
        desvincular.setEnabled(false);
        Tarea.ejecutar(() -> {
            Sesion.repo().desvincularGoogle();
            return "";
        }, r -> {
            ActividadDAO.registrar(Sesion.usuario().getEmail(), "Cuenta desvinculada de Google");
            mostrarGoogle("");
            Dialogos.exito(this, "Google desvinculado", "Desde ahora entra con tu correo y tu contrasena");
        }, error -> {
            desvincular.setEnabled(true);
            Dialogos.error(this, "No se pudo desvincular", error);
        });
    }

    // aqui valido y guardo los datos personales
    private void guardarDatos() {
        boolean ok = marcar(nombre, err[0], Validador.nombre(nombre.getText(), "El nombre"));
        ok &= marcar(apellidos, err[1], Validador.nombre(apellidos.getText(), "Los apellidos"));
        ok &= marcar(email, err[2], Validador.email(email.getText()));
        ok &= marcar(telefono, err[3], Validador.telefono(telefono.getText()));
        if (!ok) {
            return;
        }
        Usuario u = Sesion.usuario();
        // aqui preparo una copia con los cambios, asi si falla no se toca la sesion
        Usuario cambios = new Usuario(u.getId(), nombre.getText().trim(), apellidos.getText().trim(),
                email.getText().trim().toLowerCase(), telefono.getText().replace(" ", ""), empresa.getText().trim(),
                u.getRol(), u.getFechaAlta());
        guardar.setEnabled(false);
        Tarea.ejecutar(() -> {
            Sesion.repo().actualizarPerfil(cambios);
            return cambios;
        }, c -> {
            guardar.setEnabled(true);
            u.setNombre(c.getNombre());
            u.setApellidos(c.getApellidos());
            u.setEmail(c.getEmail());
            u.setTelefono(c.getTelefono());
            u.setEmpresa(c.getEmpresa());
            ActividadDAO.registrar(u.getEmail(), "Actualizacion de datos del perfil");
            refrescar();
            alCambiar.run();
            Dialogos.exito(this, "Perfil actualizado", "Tus datos se han guardado correctamente");
        }, error -> {
            guardar.setEnabled(true);
            if (error.contains("correo")) {
                marcar(email, err[2], error);
            } else {
                Dialogos.error(this, "No se pudo guardar", error);
            }
        });
    }

    // aqui valido y cambio la contrasena
    private void guardarClave() {
        boolean ok = marcar(actual, errClave[0], Validador.obligatorio(actual.texto(), "La contrasena actual"));
        ok &= marcar(nueva, errClave[1], Validador.password(nueva.texto()));
        ok &= marcar(repetir, errClave[2], Validador.repetir(nueva.texto(), repetir.texto()));
        if (ok && actual.texto().equals(nueva.texto())) {
            ok = marcar(nueva, errClave[1], "La nueva contrasena tiene que ser distinta de la actual");
        }
        if (!ok) {
            return;
        }
        cambiarClave.setEnabled(false);
        String a = actual.texto(), n = nueva.texto();
        Tarea.ejecutar(() -> {
            Sesion.repo().cambiarPassword(Sesion.usuario(), a, n);
            return true;
        }, r -> {
            cambiarClave.setEnabled(true);
            actual.setText("");
            nueva.setText("");
            repetir.setText("");
            ActividadDAO.registrar(Sesion.usuario().getEmail(), "Cambio de contrasena");
            Dialogos.exito(this, "Contrasena cambiada", "La proxima vez entra con tu nueva contrasena");
        }, error -> {
            cambiarClave.setEnabled(true);
            marcar(actual, errClave[0], error);
        });
    }

    // ---------------- ayudas ----------------

    private boolean marcar(JTextComponent c, JLabel l, String error) {
        Campo.marcarError(c, error != null);
        l.setText(error == null ? " " : error);
        return error == null;
    }

    private JComponent ancho(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    private JComponent centrado(JComponent c) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
        return c;
    }

    private JComponent dos(JComponent a, JComponent b) {
        JPanel p = new JPanel(new GridLayout(1, 2, 12, 0));
        p.setOpaque(false);
        p.add(a);
        p.add(b);
        return p;
    }
}
