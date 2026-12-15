package com.easyautomation.nexflow.ui;

import com.easyautomation.nexflow.ui.comp.Ui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JWindow;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Dimension;

// aqui esta la imagen de bienvenida que sale al abrir la app (el logo animado)
public class PantallaCarga extends JWindow {

    public PantallaCarga(Runnable alTerminar) {
        setIconImages(Tema.iconos());
        JPanel fondo = new JPanel(new BorderLayout());
        fondo.setBackground(Tema.FONDO);
        fondo.setBorder(BorderFactory.createLineBorder(Tema.BORDE));

        // aqui el gif con las luces del logo moviendose
        JLabel gif = new JLabel(Tema.imagen("bienvenida.gif"));
        fondo.add(gif, BorderLayout.CENTER);

        // aqui la parte de abajo con el texto y la barra de progreso
        JPanel abajo = new JPanel(new BorderLayout(0, 8));
        abajo.setBackground(Tema.FONDO);
        abajo.setBorder(BorderFactory.createEmptyBorder(12, 24, 18, 24));
        JLabel texto = Ui.texto("Cargando NexFlow Core", Tema.TEXTO_SUAVE, 13);
        abajo.add(texto, BorderLayout.NORTH);
        JProgressBar barra = new JProgressBar(0, 100);
        barra.setPreferredSize(new Dimension(10, 6));
        barra.setBorderPainted(false);
        barra.setBackground(Tema.PANEL_2);
        barra.setForeground(Tema.CIAN);
        abajo.add(barra, BorderLayout.CENTER);
        fondo.add(abajo, BorderLayout.SOUTH);

        setContentPane(fondo);
        pack();
        setLocationRelativeTo(null);

        // aqui voy llenando la barra y al terminar abro el login
        String[] pasos = {"Cargando configuracion", "Conectando con la base de datos", "Preparando la interfaz", "Listo"};
        Timer t = new Timer(28, null);
        t.addActionListener(e -> {
            int v = barra.getValue() + 1;
            barra.setValue(v);
            texto.setText(pasos[Math.min(v / 26, pasos.length - 1)]);
            if (v >= 100) {
                t.stop();
                dispose();
                alTerminar.run();
            }
        });
        t.start();
    }
}
