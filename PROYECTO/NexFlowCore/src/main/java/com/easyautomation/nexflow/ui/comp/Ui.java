package com.easyautomation.nexflow.ui.comp;

import com.easyautomation.nexflow.modelo.Rol;
import com.easyautomation.nexflow.ui.Tema;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

// aqui junto pequenas funciones para crear textos, tablas y listas con el estilo de la app
// asi no repito el mismo codigo en cada pantalla
public class Ui {

    // aqui un titulo grande
    public static JLabel titulo(String texto, float tam) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.fuente(Font.BOLD, tam));
        l.setForeground(Tema.TEXTO);
        return l;
    }

    // aqui un texto normal
    public static JLabel texto(String texto, Color color, float tam) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.fuente(Font.PLAIN, tam));
        l.setForeground(color);
        return l;
    }

    // aqui una etiqueta pequena en mayusculas tipo "PASO 1"
    public static JLabel antetitulo(String texto) {
        JLabel l = new JLabel(texto.toUpperCase());
        l.setFont(Tema.fuente(Font.BOLD, 12));
        l.setForeground(Tema.CIAN);
        return l;
    }

    // aqui la etiqueta roja que sale debajo de un campo cuando hay un error
    public static JLabel error() {
        JLabel l = new JLabel(" ");
        l.setFont(Tema.fuente(Font.PLAIN, 12));
        l.setForeground(Tema.ROJO);
        return l;
    }

    // aqui una etiqueta de color con el rol (la "pildora")
    public static JLabel pildora(String texto, Color color) {
        JLabel l = new JLabel(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 40));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(Tema.fuente(Font.BOLD, 12));
        l.setForeground(color);
        l.setBorder(new EmptyBorder(4, 12, 4, 12));
        return l;
    }

    public static JLabel pildoraRol(Rol rol) {
        return pildora(rol.getTexto(), Tema.colorRol(rol));
    }

    // aqui una etiqueta de campo + el campo + su etiqueta de error, uno debajo de otro
    public static JPanel grupo(String etiqueta, JComponent campo, JLabel error) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        JLabel l = texto(etiqueta, Tema.TEXTO_SUAVE, 13);
        p.add(l, BorderLayout.NORTH);
        p.add(campo, BorderLayout.CENTER);
        if (error != null) {
            p.add(error, BorderLayout.SOUTH);
        }
        return p;
    }

    // aqui un area de texto oscura que hace saltos de linea sola
    public static JTextArea area(int filas) {
        JTextArea a = new JTextArea(filas, 20);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setFont(Tema.fuente(Font.PLAIN, 14));
        a.setBackground(Tema.CAMPO);
        a.setForeground(Tema.TEXTO);
        a.setCaretColor(Tema.CIAN);
        a.setBorder(new BordeRedondo());
        return a;
    }

    // aqui un desplegable con estilo oscuro
    public static <T> JComboBox<T> combo(T[] valores) {
        JComboBox<T> c = new JComboBox<>(valores);
        c.setFont(Tema.fuente(Font.PLAIN, 14));
        c.setBackground(Tema.CAMPO);
        c.setForeground(Tema.TEXTO);
        c.setBorder(new BordeRedondo());
        c.setRenderer(new DefaultListCellRendererOscuro());
        c.setUI(new ComboPlano());
        c.setPreferredSize(new Dimension(180, 42));
        return c;
    }

    // aqui una casilla de marcar con estilo oscuro
    public static JCheckBox check(String texto) {
        JCheckBox c = new JCheckBox(texto);
        c.setOpaque(false);
        c.setForeground(Tema.TEXTO_SUAVE);
        c.setFont(Tema.fuente(Font.PLAIN, 13));
        c.setFocusPainted(false);
        return c;
    }

    // aqui pongo el ancho de cada columna de una tabla (en el mismo orden que las columnas)
    public static void anchos(JTable t, int... anchos) {
        for (int i = 0; i < anchos.length && i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    // aqui pongo estilo oscuro a una tabla
    public static void estilizarTabla(JTable t) {
        t.setBackground(Tema.CAMPO);
        t.setForeground(Tema.TEXTO);
        t.setGridColor(Tema.BORDE);
        t.setFont(Tema.fuente(Font.PLAIN, 13));
        t.setRowHeight(Tema.px(36));
        t.setShowVerticalLines(false);
        t.setSelectionBackground(Tema.SELECCION);
        t.setSelectionForeground(Tema.TEXTO_SELECCION);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object v, boolean sel, boolean foco, int fila, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tabla, v, sel, false, fila, col);
                l.setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!sel) {
                    l.setBackground(fila % 2 == 0 ? Tema.CAMPO : Tema.FILA_ALTERNA);
                }
                return l;
            }
        });
        JTableHeader cab = t.getTableHeader();
        cab.setReorderingAllowed(false);
        cab.setPreferredSize(new Dimension(10, Tema.px(40)));
        cab.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object v, boolean sel, boolean foco, int fila, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tabla, v, false, false, fila, col);
                l.setBackground(Tema.PANEL_2);
                l.setForeground(Tema.TEXTO_SUAVE);
                l.setFont(Tema.fuente(Font.BOLD, 13));
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDE), new EmptyBorder(0, 12, 0, 12)));
                return l;
            }
        });
    }

    // aqui un scroll sin borde con el fondo de la ventana (para paginas largas)
    public static JScrollPane scrollLimpio(Component c) {
        JScrollPane s = scroll(c);
        s.setBorder(null);
        s.getViewport().setBackground(Tema.FONDO);
        return s;
    }

    // aqui meto un componente en un scroll con barras finas y oscuras
    public static JScrollPane scroll(Component c) {
        JScrollPane s = new JScrollPane(c);
        s.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        s.getViewport().setBackground(Tema.CAMPO);
        s.getVerticalScrollBar().setUI(new BarraFina());
        s.getHorizontalScrollBar().setUI(new BarraFina());
        s.getVerticalScrollBar().setPreferredSize(new Dimension(10, 10));
        s.getHorizontalScrollBar().setPreferredSize(new Dimension(10, 10));
        s.getVerticalScrollBar().setUnitIncrement(16);
        return s;
    }

    // aqui la barra de desplazamiento fina
    static class BarraFina extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = Tema.BORDE;
            trackColor = Tema.FONDO_2;
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() ? Tema.TEXTO_TENUE : Tema.BORDE);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }

        @Override
        protected JButton createDecreaseButton(int o) { return sinBoton(); }

        @Override
        protected JButton createIncreaseButton(int o) { return sinBoton(); }

        private JButton sinBoton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }
    }

    // aqui un desplegable plano con una flecha dibujada a mano (el de Java por defecto se ve blanco)
    static class ComboPlano extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Tema.TEXTO_SUAVE);
                    int x = getWidth() / 2;
                    int y = getHeight() / 2;
                    g2.fillPolygon(new int[]{x - 5, x + 5, x}, new int[]{y - 2, y - 2, y + 4}, 3);
                    g2.dispose();
                }
            };
            b.setBorder(new EmptyBorder(0, 0, 0, 0));
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setPreferredSize(new Dimension(32, 32));
            return b;
        }
    }

    // aqui los elementos de los desplegables en oscuro
    static class DefaultListCellRendererOscuro extends javax.swing.DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object v, int i, boolean sel, boolean foco) {
            JLabel l = (JLabel) super.getListCellRendererComponent(lista, v, i, sel, foco);
            l.setBorder(new EmptyBorder(6, 8, 6, 8));
            // aqui solo resalto en azul las opciones de la lista abierta, no el valor elegido
            boolean resaltar = sel && i >= 0;
            l.setBackground(resaltar ? Tema.AZUL : Tema.CAMPO);
            l.setForeground(resaltar ? Color.WHITE : Tema.TEXTO);
            lista.setBackground(Tema.CAMPO);
            return l;
        }
    }

    // aqui un hueco vacio para separar cosas
    public static JPanel hueco(int alto) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(1, alto));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, alto));
        return p;
    }
}
