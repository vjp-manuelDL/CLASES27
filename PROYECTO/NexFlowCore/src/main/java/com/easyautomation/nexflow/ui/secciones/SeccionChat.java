package com.easyautomation.nexflow.ui.secciones;

import com.easyautomation.nexflow.servicio.ChatBot;
import com.easyautomation.nexflow.servicio.Sesion;
import com.easyautomation.nexflow.ui.Tema;
import com.easyautomation.nexflow.ui.comp.Boton;
import com.easyautomation.nexflow.ui.comp.Campo;
import com.easyautomation.nexflow.ui.comp.Tarjeta;
import com.easyautomation.nexflow.ui.comp.Ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;

// aqui esta el chat con el asistente Flowy
// el usuario escribe, sale "escribiendo..." un momento y luego la respuesta
public class SeccionChat extends Seccion {

    private final JPanel mensajes = new JPanel();
    private final JScrollPane scroll;
    private final Campo entrada = new Campo("Escribe tu pregunta y pulsa Enter");
    private final JLabel escribiendo = Ui.texto(" ", Tema.TEXTO_TENUE, 12);

    // aqui las preguntas rapidas que salen como botones
    private static final String[] SUGERENCIAS = {"Que puedo hacer", "Planes y precios", "Como compro", "Cambiar contrasena", "Tengo un problema"};

    public SeccionChat() {
        super("Asistente Flowy", "Resuelve dudas rapidas sobre la app, los planes y tu cuenta");

        mensajes.setLayout(new BoxLayout(mensajes, BoxLayout.Y_AXIS));
        mensajes.setBackground(Tema.FONDO_2);
        mensajes.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        scroll = Ui.scroll(mensajes);
        scroll.getViewport().setBackground(Tema.FONDO_2);

        Tarjeta caja = new Tarjeta(new BorderLayout(0, 10));
        caja.add(scroll, BorderLayout.CENTER);

        // aqui abajo: sugerencias, aviso de escribiendo y el campo para escribir
        JPanel abajo = new JPanel(new BorderLayout(0, 8));
        abajo.setOpaque(false);
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chips.setOpaque(false);
        for (String s : SUGERENCIAS) {
            Boton b = new Boton(s, Boton.Tipo.SECUNDARIO);
            b.addActionListener(e -> enviar(s));
            chips.add(b);
        }
        abajo.add(chips, BorderLayout.NORTH);
        abajo.add(escribiendo, BorderLayout.CENTER);
        JPanel linea = new JPanel(new BorderLayout(10, 0));
        linea.setOpaque(false);
        linea.add(entrada, BorderLayout.CENTER);
        Boton enviar = new Boton("Enviar");
        enviar.addActionListener(e -> enviar(entrada.getText()));
        entrada.addActionListener(e -> enviar(entrada.getText()));
        linea.add(enviar, BorderLayout.EAST);
        abajo.add(linea, BorderLayout.SOUTH);
        caja.add(abajo, BorderLayout.SOUTH);

        cuerpo.add(caja, BorderLayout.CENTER);

        // aqui el primer mensaje de bienvenida del bot
        burbuja(ChatBot.responder("hola", Sesion.usuario()), false);
    }

    @Override
    public void refrescar() {
        SwingUtilities.invokeLater(entrada::requestFocusInWindow);
    }

    // aqui pinto el mensaje del usuario y programo la respuesta del bot
    private void enviar(String texto) {
        if (texto == null || texto.isBlank()) {
            return;
        }
        String pregunta = texto.trim();
        entrada.setText("");
        burbuja(pregunta, true);
        escribiendo.setText("Flowy esta escribiendo...");

        // aqui espero un poco para que parezca que esta escribiendo
        Timer t = new Timer(700, e -> {
            escribiendo.setText(" ");
            burbuja(ChatBot.responder(pregunta, Sesion.usuario()), false);
        });
        t.setRepeats(false);
        t.start();
    }

    // aqui creo una burbuja: a la derecha y azul si es del usuario, a la izquierda si es del bot
    private void burbuja(String texto, boolean delUsuario) {
        Color fondo = delUsuario ? Tema.BURBUJA : Tema.PANEL;
        Color borde = delUsuario ? Tema.AZUL : Tema.BORDE;
        Tarjeta b = new Tarjeta(new BorderLayout(0, 4), fondo, borde);
        b.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JLabel quien = Ui.texto(delUsuario ? "Tu" : "Flowy", delUsuario ? Tema.CIAN : Tema.VERDE, 12);
        b.add(quien, BorderLayout.NORTH);
        b.add(Ui.texto("<html><div style='width:420px'>" + texto + "</div></html>", Tema.TEXTO, 14), BorderLayout.CENTER);

        JPanel fila = new JPanel(new FlowLayout(delUsuario ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        fila.setOpaque(false);
        fila.add(b);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, b.getPreferredSize().height));
        mensajes.add(fila);
        mensajes.add(Box.createVerticalStrut(10));
        mensajes.revalidate();
        mensajes.repaint();

        // aqui bajo el scroll al ultimo mensaje
        SwingUtilities.invokeLater(() -> {
            JScrollBar barra = scroll.getVerticalScrollBar();
            barra.setValue(barra.getMaximum());
        });
    }
}
