package com.easyautomation.nexflow.ui.comp;

import com.easyautomation.nexflow.ui.Tema;

import javax.swing.JComponent;
import javax.swing.border.AbstractBorder;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

// aqui pinto el borde redondeado de los campos de texto
// cambia de color si el campo tiene el foco (cian) o tiene un error (rojo)
public class BordeRedondo extends AbstractBorder {

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean error = c instanceof JComponent jc && Boolean.TRUE.equals(jc.getClientProperty("error"));
        g2.setColor(error ? Tema.ROJO : (c.hasFocus() ? Tema.CIAN : Tema.BORDE));
        g2.drawRoundRect(x, y, w - 1, h - 1, 12, 12);
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(10, 12, 10, 12);
    }
}
