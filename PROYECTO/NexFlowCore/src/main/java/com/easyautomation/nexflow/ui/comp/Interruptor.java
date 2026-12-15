package com.easyautomation.nexflow.ui.comp;

import com.easyautomation.nexflow.ui.Tema;

import javax.swing.JComponent;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

// aqui un interruptor de encendido y apagado (como los de los ajustes del movil o de Discord)
public class Interruptor extends JComponent {

    private boolean activo;
    private Consumer<Boolean> alCambiar = b -> { };

    public Interruptor(boolean inicial) {
        activo = inicial;
        setPreferredSize(new Dimension(Tema.px(44), Tema.px(24)));
        setMaximumSize(getPreferredSize());
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isEnabled()) {
                    setActivo(!activo);
                    alCambiar.accept(activo);
                }
            }
        });
    }

    public void alCambiar(Consumer<Boolean> accion) {
        alCambiar = accion;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean b) {
        activo = b;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g2.setColor(!isEnabled() ? Tema.BORDE : activo ? Tema.VERDE : Tema.TEXTO_TENUE);
        g2.fillRoundRect(0, 0, w, h, h, h);
        // aqui la bolita blanca: a la derecha si esta encendido
        int d = h - 6;
        g2.setColor(java.awt.Color.WHITE);
        g2.fillOval(activo ? w - d - 3 : 3, 3, d, d);
        g2.dispose();
    }
}
