package com.easyautomation.nexflow.ui.comp;

import com.easyautomation.nexflow.modelo.Perfil;
import com.easyautomation.nexflow.modelo.Rol;
import com.easyautomation.nexflow.modelo.Usuario;
import com.easyautomation.nexflow.servicio.Sesion;
import com.easyautomation.nexflow.ui.Tema;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;

// aqui el circulo con la foto de perfil (o las iniciales si no hay foto)
// y abajo a la derecha un puntito con el estado: disponible, ocupado, ausente o invisible
public class Avatar extends JComponent {

    private final int tam;
    private final boolean conEstado;
    private Usuario usuario;
    private Perfil perfil;
    private BufferedImage imagen;

    // aqui por defecto se pinta el usuario de la sesion
    public Avatar(int tam, boolean conEstado) {
        this.tam = tam;
        this.conEstado = conEstado;
        setPreferredSize(new Dimension(tam, tam));
        setMinimumSize(new Dimension(tam, tam));
        setMaximumSize(new Dimension(tam, tam));
        setOpaque(false);
        mostrar(Sesion.usuario(), Sesion.perfil());
    }

    // aqui cambio lo que se pinta (por ejemplo la vista previa de Ajustes > Perfil)
    public void mostrar(Usuario u, Perfil p) {
        usuario = u;
        perfil = p;
        imagen = leerFoto(p == null ? null : p.getFoto());
        repaint();
    }

    // aqui el color de fondo: el elegido en el perfil o el del rol
    public static Color colorDe(Usuario u, Perfil p) {
        if (p != null && p.getColor() != -1) {
            return new Color(p.getColor());
        }
        return Tema.colorRol(u == null ? Rol.CLIENTE : u.getRol());
    }

    // aqui el color del puntito de estado
    public static Color colorEstado(String estado) {
        return switch (estado == null ? "" : estado) {
            case "Ocupado" -> Tema.ROJO;
            case "Ausente" -> Tema.NARANJA;
            case "Invisible" -> Tema.TEXTO_TENUE;
            default -> Tema.VERDE;
        };
    }

    public static BufferedImage leerFoto(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        try {
            return ImageIO.read(new ByteArrayInputStream(bytes));
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        int x = (getWidth() - tam) / 2, y = (getHeight() - tam) / 2;
        Ellipse2D circulo = new Ellipse2D.Double(x, y, tam, tam);
        if (imagen != null) {
            // aqui recorto la foto en circulo
            g2.setClip(circulo);
            g2.drawImage(imagen, x, y, tam, tam, null);
            g2.setClip(null);
        } else {
            g2.setColor(colorDe(usuario, perfil));
            g2.fill(circulo);
            String ini = usuario == null ? "?" : usuario.getIniciales();
            g2.setFont(Tema.fuente(Font.BOLD, tam * 0.36f).deriveFont(tam * 0.36f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Tema.SOBRE_COLOR);
            g2.drawString(ini, x + (tam - fm.stringWidth(ini)) / 2, y + (tam - fm.getHeight()) / 2 + fm.getAscent());
        }
        if (conEstado && perfil != null) {
            // aqui el puntito de estado con un borde del color del fondo, como en Discord
            int d = Math.max(10, tam / 3);
            int px = x + tam - d + 1, py = y + tam - d + 1;
            g2.setColor(getParent() != null ? getParent().getBackground() : Tema.FONDO_2);
            g2.fillOval(px - 2, py - 2, d + 4, d + 4);
            g2.setColor(colorEstado(perfil.getEstado()));
            if ("Invisible".equals(perfil.getEstado())) {
                g2.setStroke(new BasicStroke(Math.max(2f, d / 4f)));
                g2.drawOval(px + 1, py + 1, d - 3, d - 3);
            } else {
                g2.fillOval(px, py, d, d);
            }
        }
        g2.dispose();
    }
}
