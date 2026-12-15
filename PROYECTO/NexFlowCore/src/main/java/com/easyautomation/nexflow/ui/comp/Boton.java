package com.easyautomation.nexflow.ui.comp;

import com.easyautomation.nexflow.ui.Tema;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// aqui hago un boton redondeado con los colores de la marca
public class Boton extends JButton {

    // aqui los tipos de boton que hay en la app
    public enum Tipo { PRIMARIO, SECUNDARIO, PELIGRO, NARANJA, MENU }

    private final Tipo tipo;
    private boolean seleccionado;

    public Boton(String texto, Tipo tipo) {
        super(texto);
        this.tipo = tipo;
        setFont(Tema.fuente(Font.BOLD, 14));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        if (tipo == Tipo.MENU) {
            setHorizontalAlignment(LEFT);
            setFont(Tema.fuente(Font.PLAIN, 14));
            setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 12));
        }
        // aqui repinto al pasar el raton para el efecto hover
        getModel().addChangeListener(e -> repaint());
    }

    public Boton(String texto) {
        this(texto, Tipo.PRIMARIO);
    }

    // aqui marco el boton del menu que esta activo
    public void setSeleccionado(boolean s) {
        seleccionado = s;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean encima = getModel().isRollover() && isEnabled();
        int w = getWidth(), h = getHeight();

        // aqui pinto el fondo segun el tipo de boton
        switch (tipo) {
            case PRIMARIO -> {
                g2.setPaint(new GradientPaint(0, 0, encima ? Tema.CIAN.brighter() : Tema.CIAN, w, 0, Tema.AZUL));
                g2.fillRoundRect(0, 0, w, h, 14, 14);
                setForeground(Tema.SOBRE_COLOR);
            }
            case NARANJA -> {
                g2.setColor(encima ? Tema.NARANJA.brighter() : Tema.NARANJA);
                g2.fillRoundRect(0, 0, w, h, 14, 14);
                setForeground(Tema.SOBRE_COLOR);
            }
            case PELIGRO -> {
                g2.setColor(encima ? Tema.ROJO.brighter() : Tema.ROJO);
                g2.fillRoundRect(0, 0, w, h, 14, 14);
                setForeground(Tema.SOBRE_COLOR);
            }
            case SECUNDARIO -> {
                g2.setColor(encima ? Tema.PANEL_2 : Tema.PANEL);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
                g2.setColor(encima ? Tema.CIAN : Tema.BORDE);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
                setForeground(Tema.TEXTO);
            }
            case MENU -> {
                if (seleccionado) {
                    g2.setColor(new Color(Tema.CIAN.getRed(), Tema.CIAN.getGreen(), Tema.CIAN.getBlue(), 38));
                    g2.fillRoundRect(0, 0, w, h, 12, 12);
                    g2.setColor(Tema.CIAN);
                    g2.fillRoundRect(0, 8, 4, h - 16, 4, 4);
                } else if (encima) {
                    g2.setColor(Tema.BRILLO);
                    g2.fillRoundRect(0, 0, w, h, 12, 12);
                }
                setForeground(seleccionado ? Tema.CIAN : (encima ? Tema.TEXTO : Tema.TEXTO_SUAVE));
            }
        }
        g2.dispose();
        // aqui si esta desactivado lo pinto mas apagado
        if (!isEnabled()) {
            setForeground(Tema.TEXTO_TENUE);
        }
        super.paintComponent(g);
    }
}
