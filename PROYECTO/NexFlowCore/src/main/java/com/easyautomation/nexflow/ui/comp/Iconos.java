package com.easyautomation.nexflow.ui.comp;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// aqui dibujo iconos pequenos a mano (asi no dependo de que la fuente tenga esos simbolos)
public class Iconos {

    // aqui un check (marca de correcto)
    public static Icon check(Color color, int tam) {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(Math.max(2f, tam / 7f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolyline(new int[]{x + tam / 6, x + tam * 5 / 12, x + tam * 5 / 6},
                        new int[]{y + tam / 2, y + tam * 3 / 4, y + tam / 4}, 3);
                g2.dispose();
            }

            public int getIconWidth() { return tam; }
            public int getIconHeight() { return tam; }
        };
    }

    // aqui un punto redondo (por ejemplo el de "Conectado")
    public static Icon punto(Color color, int tam) {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(x, y, tam, tam);
                g2.dispose();
            }

            public int getIconWidth() { return tam; }
            public int getIconHeight() { return tam; }
        };
    }
    // aqui una rueda dentada (el icono de Ajustes)
    public static Icon engranaje(Color color, int tam) {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                double cx = x + tam / 2.0, cy = y + tam / 2.0;
                double cuerpo = tam * 0.34, diente = tam * 0.15, ancho = tam * 0.17;
                // aqui junto el circulo del centro con 8 dientes girados alrededor
                java.awt.geom.Area rueda = new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Double(cx - cuerpo, cy - cuerpo, cuerpo * 2, cuerpo * 2));
                for (int i = 0; i < 8; i++) {
                    java.awt.geom.Rectangle2D d = new java.awt.geom.Rectangle2D.Double(cx - ancho / 2, cy - cuerpo - diente, ancho, diente + 2);
                    java.awt.geom.AffineTransform giro = java.awt.geom.AffineTransform.getRotateInstance(Math.toRadians(45 * i), cx, cy);
                    rueda.add(new java.awt.geom.Area(giro.createTransformedShape(d)));
                }
                // aqui el agujero del medio
                double hueco = tam * 0.14;
                rueda.subtract(new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Double(cx - hueco, cy - hueco, hueco * 2, hueco * 2)));
                g2.setColor(color);
                g2.fill(rueda);
                g2.dispose();
            }

            public int getIconWidth() { return tam; }
            public int getIconHeight() { return tam; }
        };
    }

    // aqui dos eslabones de cadena (el icono de vincular cuentas)
    public static Icon enlace(Color color, int tam) {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(Math.max(2f, tam / 9f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.rotate(Math.toRadians(-45), x + tam / 2.0, y + tam / 2.0);
                int w = tam * 5 / 9, h = tam / 3;
                g2.drawRoundRect(x + tam / 12, y + (tam - h) / 2, w, h, h, h);
                g2.drawRoundRect(x + tam - w - tam / 12, y + (tam - h) / 2, w, h, h, h);
                g2.dispose();
            }

            public int getIconWidth() { return tam; }
            public int getIconHeight() { return tam; }
        };
    }
}
