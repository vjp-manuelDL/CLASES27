package com.easyautomation.nexflow.ui.comp;

import com.easyautomation.nexflow.ui.Tema;

import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.text.JTextComponent;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

// aqui estan los campos de texto con el estilo oscuro y un texto de ayuda (placeholder)
public class Campo extends JTextField {

    private final String ayuda;

    public Campo(String ayuda) {
        this.ayuda = ayuda;
        preparar(this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        pintarAyuda(this, g, ayuda);
    }

    // aqui el campo de contrasena con el mismo estilo
    public static class Clave extends JPasswordField {
        private final String ayuda;

        public Clave(String ayuda) {
            this.ayuda = ayuda;
            preparar(this);
            setEchoChar('•');
        }

        // aqui muestro u oculto la contrasena
        public void mostrar(boolean ver) {
            setEchoChar(ver ? (char) 0 : '•');
        }

        public String texto() {
            return new String(getPassword());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            pintarAyuda(this, g, ayuda);
        }
    }

    // aqui marco o desmarco el campo en rojo
    public static void marcarError(JTextComponent c, boolean error) {
        c.putClientProperty("error", error);
        c.repaint();
    }

    // aqui pongo colores, fuente y borde comunes a todos los campos
    private static void preparar(JTextComponent c) {
        c.setFont(Tema.fuente(Font.PLAIN, 14));
        c.setBackground(Tema.CAMPO);
        c.setForeground(Tema.TEXTO);
        c.setCaretColor(Tema.CIAN);
        c.setSelectionColor(Tema.AZUL);
        c.setBorder(new BordeRedondo());
        // aqui cuando se escribe se quita el rojo del error
        c.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                marcarError(c, false);
            }
        });
        c.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) { c.repaint(); }
            @Override
            public void focusLost(FocusEvent e) { c.repaint(); }
        });
    }

    // aqui pinto el texto gris de ayuda cuando el campo esta vacio
    private static void pintarAyuda(JTextComponent c, Graphics g, String ayuda) {
        if (ayuda == null || !c.getText().isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Tema.TEXTO_TENUE);
        g2.setFont(c.getFont());
        int y = (c.getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
        g2.drawString(ayuda, c.getInsets().left, y);
        g2.dispose();
    }
}
