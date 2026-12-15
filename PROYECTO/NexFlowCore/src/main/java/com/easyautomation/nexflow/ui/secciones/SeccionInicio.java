package com.easyautomation.nexflow.ui.secciones;

import com.easyautomation.nexflow.datos.AyudaDAO;
import com.easyautomation.nexflow.datos.FlujosDAO;
import com.easyautomation.nexflow.datos.TiendaDAO;
import com.easyautomation.nexflow.modelo.Rol;
import com.easyautomation.nexflow.modelo.Usuario;
import com.easyautomation.nexflow.servicio.Sesion;
import com.easyautomation.nexflow.ui.Tema;
import com.easyautomation.nexflow.ui.comp.Boton;
import com.easyautomation.nexflow.ui.comp.Tarea;
import com.easyautomation.nexflow.ui.comp.Tarjeta;
import com.easyautomation.nexflow.ui.comp.Ui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;

// aqui esta la pantalla de bienvenida con el nombre del usuario y un resumen segun su rol
public class SeccionInicio extends Seccion {

    private final Consumer<String> irA;
    private final JLabel saludo = Ui.titulo("", 32);
    private final JLabel subtitulo = Ui.texto("", Tema.TEXTO_SUAVE, 15);
    private final JPanel tarjetasDatos = new JPanel(new GridLayout(1, 4, 16, 0));
    private final JPanel accesos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));

    public SeccionInicio(Consumer<String> irA) {
        super("Inicio", "Resumen de tu cuenta");
        this.irA = irA;

        // aqui la tarjeta grande de bienvenida con degradado
        JPanel bienvenida = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, Tema.BANNER_1, getWidth(), getHeight(), Tema.BANNER_2));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
                g2.setColor(new Color(Tema.CIAN.getRed(), Tema.CIAN.getGreen(), Tema.CIAN.getBlue(), 70));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
                g2.dispose();
            }
        };
        bienvenida.setOpaque(false);
        bienvenida.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 28));
        JPanel textos = new JPanel(new BorderLayout(0, 10));
        textos.setOpaque(false);
        textos.add(saludo, BorderLayout.NORTH);
        textos.add(subtitulo, BorderLayout.CENTER);
        accesos.setOpaque(false);
        textos.add(accesos, BorderLayout.SOUTH);
        bienvenida.add(textos, BorderLayout.CENTER);
        bienvenida.add(new JLabel(Tema.logo(300, 146)), BorderLayout.EAST);

        tarjetasDatos.setOpaque(false);
        JPanel todo = new JPanel(new BorderLayout(0, 18));
        todo.setOpaque(false);
        todo.add(bienvenida, BorderLayout.NORTH);
        todo.add(tarjetasDatos, BorderLayout.CENTER);
        cuerpo.add(todo, BorderLayout.NORTH);
    }

    @Override
    public void refrescar() {
        Usuario u = Sesion.usuario();
        if (u == null) {
            return;
        }
        // aqui el saludo personalizado con el nombre del usuario
        String fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale.forLanguageTag("es-ES")));
        // aqui quito las tildes (miercoles, sabado) para que no salgan en pantalla
        fecha = java.text.Normalizer.normalize(fecha, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        // aqui si tiene alias (Ajustes > Perfil) le saludo con el alias
        String alias = Sesion.perfil() == null ? "" : Sesion.perfil().getAlias();
        saludo.setText("Bienvenido, " + (alias.isBlank() ? u.getNombre() : alias));
        subtitulo.setText("Hoy es " + fecha + "  -  Has entrado como " + u.getRol().getTexto());

        // aqui los botones de acceso rapido cambian segun el rol
        accesos.removeAll();
        switch (u.getRol()) {
            case CLIENTE -> {
                acceso("Ir a la tienda", "tienda", Boton.Tipo.PRIMARIO);
                acceso("Mis pedidos", "pedidos", Boton.Tipo.SECUNDARIO);
                acceso("Necesito ayuda", "ayuda", Boton.Tipo.SECUNDARIO);
            }
            case ADMIN -> {
                acceso("Gestionar usuarios", "usuarios", Boton.Tipo.PRIMARIO);
                acceso("Ver actividad", "actividad", Boton.Tipo.SECUNDARIO);
                acceso("Flujos", "flujos", Boton.Tipo.SECUNDARIO);
            }
            default -> {
                acceso("Ver flujos", "flujos", Boton.Tipo.PRIMARIO);
                acceso("Consultas de ayuda", "ayuda", Boton.Tipo.SECUNDARIO);
                acceso("Asistente Flowy", "chat", Boton.Tipo.SECUNDARIO);
            }
        }
        accesos.revalidate();
        accesos.repaint();
        cargarDatos(u);
    }

    private void acceso(String texto, String destino, Boton.Tipo tipo) {
        Boton b = new Boton(texto, tipo);
        b.addActionListener(e -> irA.accept(destino));
        accesos.add(b);
    }

    // aqui las 4 tarjetas con numeros, distintas para cada rol
    private void cargarDatos(Usuario u) {
        Tarea.ejecutar(() -> {
            String[][] datos;
            int[] flujos = FlujosDAO.resumen();
            switch (u.getRol()) {
                case ADMIN -> {
                    var lista = Sesion.repo().listar();
                    long admins = lista.stream().filter(x -> x.getRol() == Rol.ADMIN).count();
                    datos = new String[][]{
                            {"Usuarios registrados", String.valueOf(lista.size()), "en la plataforma"},
                            {"Administradores", String.valueOf(admins), "con acceso total"},
                            {"Pedidos totales", String.valueOf(TiendaDAO.contarPedidos(null, null)), "de todos los clientes"},
                            {"Consultas abiertas", String.valueOf(AyudaDAO.contarAbiertos(null)), "esperando respuesta"}};
                }
                case TRABAJADOR -> datos = new String[][]{
                        {"Flujos activos", String.valueOf(flujos[0]), "de " + flujos[2] + " creados"},
                        {"Ejecuciones", String.valueOf(flujos[1]), "en total"},
                        {"Pedidos pendientes", String.valueOf(TiendaDAO.contarPedidos(null, "Pendiente")), "por tramitar"},
                        {"Consultas abiertas", String.valueOf(AyudaDAO.contarAbiertos(null)), "por responder"}};
                case PRACTICAS -> datos = new String[][]{
                        {"Flujos activos", String.valueOf(flujos[0]), "puedes probarlos"},
                        {"Ejecuciones", String.valueOf(flujos[1]), "en total"},
                        {"Consultas abiertas", String.valueOf(AyudaDAO.contarAbiertos(null)), "solo lectura"},
                        {"Tu acceso", "Lectura", "aprendiendo con el equipo"}};
                default -> datos = new String[][]{
                        {"Mis pedidos", String.valueOf(TiendaDAO.contarPedidos(u.getId(), null)), "realizados"},
                        {"En proceso", String.valueOf(TiendaDAO.contarPedidos(u.getId(), "En proceso")), "se estan preparando"},
                        {"Mis consultas abiertas", String.valueOf(AyudaDAO.contarAbiertos(u.getId())), "en la seccion Ayuda"},
                        {"Plan recomendado", "Corporate", "API + robots RPA"}};
            }
            return datos;
        }, datos -> {
            tarjetasDatos.removeAll();
            Color[] colores = {Tema.CIAN, Tema.NARANJA, Tema.VERDE, Tema.VIOLETA};
            for (int i = 0; i < datos.length; i++) {
                tarjetasDatos.add(tarjetaDato(datos[i][0], datos[i][1], datos[i][2], colores[i]));
            }
            tarjetasDatos.revalidate();
            tarjetasDatos.repaint();
        }, error -> {
            tarjetasDatos.removeAll();
            tarjetasDatos.add(Ui.texto(error, Tema.ROJO, 14));
            tarjetasDatos.revalidate();
        });
    }

    private JPanel tarjetaDato(String titulo, String valor, String nota, Color color) {
        Tarjeta t = new Tarjeta(new BorderLayout(0, 6));
        t.add(Ui.texto(titulo, Tema.TEXTO_SUAVE, 13), BorderLayout.NORTH);
        JLabel v = Ui.titulo(valor, 32);
        v.setForeground(color);
        t.add(v, BorderLayout.CENTER);
        t.add(Ui.texto(nota, Tema.TEXTO_TENUE, 12), BorderLayout.SOUTH);
        return t;
    }
}
