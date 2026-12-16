package com.easyautomation.nexflow.ui.secciones;

import com.easyautomation.nexflow.ui.Tema;
import com.easyautomation.nexflow.ui.comp.Ui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;

// aqui la base de todas las secciones del menu (Inicio, Tienda, Ayuda...)
// cada seccion tiene un titulo, un subtitulo y un metodo para recargar sus datos
public abstract class Seccion extends JPanel {

    protected final JPanel cuerpo = new JPanel(new BorderLayout(0, 16));
    private final JPanel cabecera = new JPanel(new BorderLayout());

    protected Seccion(String titulo, String subtitulo) {
        super(new BorderLayout(0, 18));
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 22, 30));

        JPanel textos = new JPanel(new BorderLayout(0, 4));
        textos.setOpaque(false);
        textos.add(Ui.titulo(titulo, 26), BorderLayout.NORTH);
        JLabel sub = Ui.texto(subtitulo, Tema.TEXTO_SUAVE, 14);
        textos.add(sub, BorderLayout.SOUTH);
        cabecera.setOpaque(false);
        cabecera.add(textos, BorderLayout.WEST);
        add(cabecera, BorderLayout.NORTH);

        cuerpo.setOpaque(false);
        add(cuerpo, BorderLayout.CENTER);
    }

    // aqui pongo botones a la derecha del titulo
    protected void accionesCabecera(JPanel botones) {
        botones.setOpaque(false);
        cabecera.add(botones, BorderLayout.EAST);
    }

    // aqui cada seccion recarga sus datos cuando se abre
    public abstract void refrescar();
}
