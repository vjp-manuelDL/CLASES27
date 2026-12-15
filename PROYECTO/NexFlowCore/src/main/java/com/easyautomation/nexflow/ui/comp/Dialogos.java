package com.easyautomation.nexflow.ui.comp;

import com.easyautomation.nexflow.ui.Tema;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;

// aqui estan las ventanitas de aviso con el estilo de la app
// (en vez de los JOptionPane grises de Java)
public class Dialogos {

    public static void info(Component padre, String titulo, String mensaje) {
        mostrar(padre, titulo, mensaje, Tema.CIAN, "i", null, "Entendido", null);
    }

    public static void exito(Component padre, String titulo, String mensaje) {
        mostrar(padre, titulo, mensaje, Tema.VERDE, null, null, "Aceptar", null);
    }

    public static void error(Component padre, String titulo, String mensaje) {
        mostrar(padre, titulo, mensaje, Tema.ROJO, "!", null, "Aceptar", null);
    }

    // aqui pregunto si o no (devuelve true si pulsa el boton de confirmar)
    public static boolean confirmar(Component padre, String titulo, String mensaje, String textoSi) {
        return mostrar(padre, titulo, mensaje, Tema.NARANJA, "?", null, textoSi, "Cancelar");
    }

    // aqui una ventana con un contenido propio (por ejemplo un formulario)
    public static boolean formulario(Component padre, String titulo, JComponent contenido, String textoSi) {
        return mostrar(padre, titulo, null, Tema.CIAN, "+", contenido, textoSi, "Cancelar");
    }

    // aqui una ventana con un contenido propio y un solo boton para cerrar
    public static void ventana(Component padre, String titulo, JComponent contenido, String textoBoton) {
        mostrar(padre, titulo, null, Tema.CIAN, "i", contenido, textoBoton, null);
    }

    // aqui una ventana con un contenido propio y un icono dibujado (por ejemplo la rueda de Ajustes)
    public static boolean formulario(Component padre, String titulo, JComponent contenido, String textoSi, Icon dibujo) {
        return mostrar(padre, titulo, null, Tema.CIAN, "", contenido, textoSi, "Cancelar", dibujo);
    }

    private static boolean mostrar(Component padre, String titulo, String mensaje, Color color, String simbolo,
                                   JComponent contenido, String textoSi, String textoNo) {
        return mostrar(padre, titulo, mensaje, color, simbolo, contenido, textoSi, textoNo, null);
    }

    private static boolean mostrar(Component padre, String titulo, String mensaje, Color color, String simbolo,
                                   JComponent contenido, String textoSi, String textoNo, Icon dibujo) {
        Window ventana = padre == null ? null : SwingUtilities.getWindowAncestor(padre);
        if (padre instanceof Window w) {
            ventana = w;
        }
        JDialog d = new JDialog(ventana, titulo, JDialog.ModalityType.APPLICATION_MODAL);
        d.setIconImages(Tema.iconos());
        final boolean[] resultado = {false};

        Tarjeta caja = new Tarjeta(new BorderLayout(16, 16), Tema.PANEL, color.darker());
        caja.setBorder(BorderFactory.createEmptyBorder(24, 24, 20, 24));

        // aqui el circulo con el simbolo
        JLabel icono = new JLabel(simbolo, JLabel.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 45));
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        icono.setPreferredSize(new Dimension(46, 46));
        // aqui si no hay simbolo pongo un check dibujado (para los mensajes de exito)
        if (simbolo == null) {
            icono.setIcon(Iconos.check(color, 22));
        }
        if (dibujo != null) {
            icono.setIcon(dibujo);
        }
        icono.setFont(Tema.fuente(Font.BOLD, 20));
        icono.setForeground(color);
        JPanel izq = new JPanel(new BorderLayout());
        izq.setOpaque(false);
        izq.add(icono, BorderLayout.NORTH);
        caja.add(izq, BorderLayout.WEST);

        // aqui el titulo y el mensaje
        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setOpaque(false);
        centro.add(Ui.titulo(titulo, 18), BorderLayout.NORTH);
        if (mensaje != null) {
            // aqui uso html para que el texto largo baje de linea
            JLabel txt = Ui.texto("<html><div style='width:270px'>" + mensaje + "</div></html>", Tema.TEXTO_SUAVE, 14);
            centro.add(txt, BorderLayout.CENTER);
        }
        if (contenido != null) {
            centro.add(contenido, BorderLayout.CENTER);
        }
        caja.add(centro, BorderLayout.CENTER);

        // aqui los botones
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        if (textoNo != null) {
            Boton no = new Boton(textoNo, Boton.Tipo.SECUNDARIO);
            no.addActionListener(e -> d.dispose());
            botones.add(no);
        }
        Boton.Tipo tipoSi = color == Tema.ROJO ? Boton.Tipo.PELIGRO : (color == Tema.NARANJA ? Boton.Tipo.NARANJA : Boton.Tipo.PRIMARIO);
        Boton si = new Boton(textoSi, tipoSi);
        si.addActionListener(e -> {
            resultado[0] = true;
            d.dispose();
        });
        botones.add(si);
        caja.add(botones, BorderLayout.SOUTH);

        JPanel fondo = new JPanel(new BorderLayout());
        fondo.setBackground(Tema.FONDO);
        fondo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        fondo.add(caja);
        d.setContentPane(fondo);
        d.getRootPane().setDefaultButton(si);
        d.pack();
        d.setMinimumSize(new Dimension(440, d.getHeight()));
        d.setResizable(false);
        d.setLocationRelativeTo(ventana);
        d.setVisible(true);
        return resultado[0];
    }
}
