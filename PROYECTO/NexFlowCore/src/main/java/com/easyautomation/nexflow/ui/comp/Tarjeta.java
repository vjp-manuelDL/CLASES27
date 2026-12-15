package com.easyautomation.nexflow.ui.comp;

import com.easyautomation.nexflow.ui.Tema;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

// aqui hago un panel con esquinas redondeadas (las "tarjetas" de la app)
public class Tarjeta extends JPanel {

    private Color fondo = Tema.PANEL;
    private Color borde = Tema.BORDE;

    public Tarjeta(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
    }

    public Tarjeta(LayoutManager layout, Color fondo, Color borde) {
        this(layout);
        this.fondo = fondo;
        this.borde = borde;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fondo);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        if (borde != null) {
            g2.setColor(borde);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
