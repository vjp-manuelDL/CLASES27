package com.easyautomation.nexflow.ui.comp;

import com.easyautomation.nexflow.config.Preferencias;
import com.easyautomation.nexflow.ui.Tema;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// aqui un aviso pequeno que sale abajo a la derecha de la ventana y se quita solo a los pocos segundos
// (no bloquea la app como los dialogos)
public class Aviso {

    public static void mostrar(Window ventana, String titulo, String texto, Color color) {
        if (ventana == null || !ventana.isShowing()) {
            return;
        }
        JWindow w = new JWindow(ventana);
        JPanel p = new JPanel(new BorderLayout(12, 4));
        p.setBackground(Tema.PANEL);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 4, 1, 1, color),
                BorderFactory.createEmptyBorder(12, 14, 12, 16)));
        JLabel icono = new JLabel(Iconos.punto(color, 10));
        p.add(icono, BorderLayout.WEST);
        JPanel textos = new JPanel(new BorderLayout(0, 4));
        textos.setOpaque(false);
        textos.add(Ui.titulo(titulo, 14), BorderLayout.NORTH);
        textos.add(Ui.texto("<html><div style='width:" + Tema.px(260) + "px'>" + texto + "</div></html>", Tema.TEXTO_SUAVE, 12), BorderLayout.CENTER);
        p.add(textos, BorderLayout.CENTER);
        w.setContentPane(p);
        w.pack();
        // aqui lo pongo abajo a la derecha de la ventana, encima de la barra de estado
        Point o = ventana.getLocationOnScreen();
        w.setLocation(o.x + ventana.getWidth() - w.getWidth() - 24, o.y + ventana.getHeight() - w.getHeight() - 56);
        w.setVisible(true);
        if (Preferencias.sonido()) {
            Toolkit.getDefaultToolkit().beep();
        }
        // aqui se cierra solo a los 6 segundos o al hacer clic
        Timer t = new Timer(6000, e -> w.dispose());
        t.setRepeats(false);
        t.start();
        p.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                w.dispose();
            }
        });
    }

    public static void mostrar(java.awt.Component c, String titulo, String texto, Color color) {
        mostrar(SwingUtilities.getWindowAncestor(c), titulo, texto, color);
    }
}
