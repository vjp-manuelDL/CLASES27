package com.easyautomation.nexflow.ui;

import com.easyautomation.nexflow.servicio.Validador;

import javax.swing.JPanel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// aqui la barrita de colores que dice si la contrasena es debil o fuerte
public class BarraFuerza extends JPanel {

    private static final String[] TEXTOS = {"", "Muy debil", "Debil", "Buena", "Fuerte"};
    private int nivel;

    public BarraFuerza(JTextComponent campo) {
        setOpaque(false);
        setPreferredSize(new Dimension(10, 22));
        // aqui cada vez que se escribe recalculo la fuerza
        campo.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { actualizar(campo.getText()); }
            public void removeUpdate(DocumentEvent e) { actualizar(campo.getText()); }
            public void changedUpdate(DocumentEvent e) { actualizar(campo.getText()); }
        });
    }

    private void actualizar(String pw) {
        nivel = pw.isEmpty() ? 0 : Math.max(1, Validador.fuerza(pw));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Color[] COLORES = {Tema.BORDE, Tema.ROJO, Tema.NARANJA, Tema.CIAN, Tema.VERDE};
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int ancho = (getWidth() - 110) / 4;
        for (int i = 0; i < 4; i++) {
            g2.setColor(i < nivel ? COLORES[nivel] : Tema.BORDE);
            g2.fillRoundRect(i * (ancho + 4), 8, ancho, 5, 5, 5);
        }
        g2.setColor(COLORES[nivel]);
        g2.setFont(Tema.fuente(Font.BOLD, 12));
        g2.drawString(TEXTOS[nivel], 4 * (ancho + 4) + 8, 15);
        g2.dispose();
    }
}
