package com.easyautomation.nexflow.ui.secciones;

import com.easyautomation.nexflow.datos.ActividadDAO;
import com.easyautomation.nexflow.datos.TiendaDAO;
import com.easyautomation.nexflow.modelo.Producto;
import com.easyautomation.nexflow.servicio.Permisos;
import com.easyautomation.nexflow.servicio.Sesion;
import com.easyautomation.nexflow.ui.Tema;
import com.easyautomation.nexflow.ui.comp.Boton;
import com.easyautomation.nexflow.ui.comp.Dialogos;
import com.easyautomation.nexflow.ui.comp.Tarea;
import com.easyautomation.nexflow.ui.comp.Tarjeta;
import com.easyautomation.nexflow.ui.comp.Ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// aqui esta la tienda: catalogo de planes y servicios y el carrito de compra
public class SeccionTienda extends Seccion {

    private final JPanel catalogo = new PanelAjustado(new GridLayout(0, 3, 14, 14));
    private final Map<Producto, Integer> carrito = new LinkedHashMap<>();
    private final JPanel lineas = new JPanel();
    private final JLabel subtotal = Ui.texto("", Tema.TEXTO_SUAVE, 14);
    private final JLabel iva = Ui.texto("", Tema.TEXTO_SUAVE, 14);
    private final JLabel total = Ui.titulo("", 22);
    private final JComboBox<String> metodoPago = Ui.combo(new String[]{"Transferencia bancaria", "Domiciliacion SEPA", "Tarjeta (pago simulado)"});
    private final Boton comprar = new Boton("Finalizar compra");

    public SeccionTienda() {
        super("Tienda", "Contrata planes y servicios de NexFlow Core");

        catalogo.setOpaque(false);
        JScrollPane scroll = Ui.scroll(catalogo);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Tema.FONDO);

        JPanel centro = new JPanel(new BorderLayout(18, 0));
        centro.setOpaque(false);
        centro.add(scroll, BorderLayout.CENTER);
        centro.add(crearCarrito(), BorderLayout.EAST);
        cuerpo.add(centro, BorderLayout.CENTER);
    }

    // aqui el panel del carrito a la derecha
    private JPanel crearCarrito() {
        Tarjeta t = new Tarjeta(new BorderLayout(0, 14));
        t.setPreferredSize(new Dimension(300, 10));
        t.add(Ui.titulo("Tu carrito", 18), BorderLayout.NORTH);

        lineas.setOpaque(false);
        lineas.setLayout(new BoxLayout(lineas, BoxLayout.Y_AXIS));
        JScrollPane sl = Ui.scroll(lineas);
        sl.setBorder(BorderFactory.createEmptyBorder());
        sl.getViewport().setBackground(Tema.PANEL);
        t.add(sl, BorderLayout.CENTER);

        JPanel abajo = new JPanel();
        abajo.setOpaque(false);
        abajo.setLayout(new BoxLayout(abajo, BoxLayout.Y_AXIS));
        abajo.add(fila("Subtotal", subtotal));
        abajo.add(fila("IVA (21%)", iva));
        abajo.add(Box.createVerticalStrut(6));
        abajo.add(fila("Total", total));
        abajo.add(Box.createVerticalStrut(12));
        abajo.add(izq(Ui.texto("Metodo de pago", Tema.TEXTO_SUAVE, 13)));
        abajo.add(Box.createVerticalStrut(6));
        metodoPago.setAlignmentX(Component.LEFT_ALIGNMENT);
        metodoPago.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        abajo.add(metodoPago);
        abajo.add(Box.createVerticalStrut(12));
        comprar.setAlignmentX(Component.LEFT_ALIGNMENT);
        comprar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        comprar.addActionListener(e -> finalizarCompra());
        abajo.add(comprar);
        abajo.add(Box.createVerticalStrut(8));
        abajo.add(izq(Ui.texto("Pago simulado: no se cobra nada real", Tema.TEXTO_TENUE, 12)));
        t.add(abajo, BorderLayout.SOUTH);
        pintarCarrito();
        return t;
    }

    @Override
    public void refrescar() {
        Tarea.ejecutar(TiendaDAO::listarProductos, this::pintarCatalogo,
                error -> Dialogos.error(this, "Tienda", error));
    }

    // aqui pinto una tarjeta por cada producto
    private void pintarCatalogo(List<Producto> productos) {
        catalogo.removeAll();
        for (Producto p : productos) {
            Tarjeta t = new Tarjeta(new BorderLayout(0, 10));
            JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            arriba.setOpaque(false);
            Color c = switch (p.getCategoria()) {
                case "Planes" -> Tema.CIAN;
                case "Servicios" -> Tema.NARANJA;
                default -> Tema.VIOLETA;
            };
            arriba.add(Ui.pildora(p.getCategoria(), c));
            t.add(arriba, BorderLayout.NORTH);

            JPanel medio = new JPanel(new BorderLayout(0, 6));
            medio.setOpaque(false);
            medio.add(Ui.titulo("<html><div style='width:140px'>" + p.getNombre() + "</div></html>", 17), BorderLayout.NORTH);
            medio.add(Ui.texto("<html><div style='width:140px'>" + p.getDescripcion() + "</div></html>", Tema.TEXTO_SUAVE, 13), BorderLayout.CENTER);
            t.add(medio, BorderLayout.CENTER);

            JPanel pie = new JPanel(new BorderLayout(0, 10));
            pie.setOpaque(false);
            JLabel precio = Ui.titulo(euros(p.getPrecio()) + ("mes".equals(p.getPeriodo()) ? " / mes" : ""), 20);
            precio.setForeground(c);
            pie.add(precio, BorderLayout.NORTH);
            Boton anadir = new Boton("Anadir al carrito", Boton.Tipo.SECUNDARIO);
            anadir.addActionListener(e -> {
                carrito.merge(p, 1, Integer::sum);
                pintarCarrito();
            });
            pie.add(anadir, BorderLayout.SOUTH);
            t.add(pie, BorderLayout.SOUTH);
            catalogo.add(t);
        }
        catalogo.revalidate();
        catalogo.repaint();
    }

    // aqui pinto las lineas del carrito y recalculo los totales
    private void pintarCarrito() {
        lineas.removeAll();
        double sub = 0;
        if (carrito.isEmpty()) {
            lineas.add(izq(Ui.texto("Todavia no has anadido nada", Tema.TEXTO_TENUE, 13)));
        }
        for (Map.Entry<Producto, Integer> e : carrito.entrySet()) {
            Producto p = e.getKey();
            int cant = e.getValue();
            sub += p.getPrecio() * cant;
            JPanel l = new JPanel(new BorderLayout(8, 0));
            l.setOpaque(false);
            l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDE), BorderFactory.createEmptyBorder(8, 0, 8, 0)));
            JPanel txt = new JPanel(new GridLayout(2, 1));
            txt.setOpaque(false);
            txt.add(Ui.texto(p.getNombre(), Tema.TEXTO, 14));
            txt.add(Ui.texto(cant + " x " + euros(p.getPrecio()), Tema.TEXTO_TENUE, 12));
            l.add(txt, BorderLayout.CENTER);
            JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
            botones.setOpaque(false);
            Boton menos = new Boton("-", Boton.Tipo.SECUNDARIO);
            menos.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            menos.addActionListener(ev -> {
                if (cant <= 1) carrito.remove(p); else carrito.put(p, cant - 1);
                pintarCarrito();
            });
            Boton mas = new Boton("+", Boton.Tipo.SECUNDARIO);
            mas.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            mas.addActionListener(ev -> {
                carrito.put(p, cant + 1);
                pintarCarrito();
            });
            botones.add(menos);
            botones.add(mas);
            l.add(botones, BorderLayout.EAST);
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            lineas.add(l);
        }
        double impuesto = sub * TiendaDAO.IVA;
        subtotal.setText(euros(sub));
        iva.setText(euros(impuesto));
        total.setText(euros(sub + impuesto));
        comprar.setEnabled(!carrito.isEmpty());
        lineas.revalidate();
        lineas.repaint();
    }

    // aqui confirmo y guardo el pedido
    private void finalizarCompra() {
        try {
            // aqui compruebo el permiso antes de comprar (no basta con esconder el boton)
            Permisos.comprobar(Sesion.usuario(), Permisos.Accion.COMPRAR);
        } catch (Exception ex) {
            Dialogos.error(this, "Sin permiso", ex.getMessage());
            return;
        }
        String metodo = (String) metodoPago.getSelectedItem();
        if (!Dialogos.confirmar(this, "Confirmar compra", "Vas a realizar un pedido de " + total.getText()
                + " pagando con " + metodo + ". Quieres continuar?", "Comprar")) {
            return;
        }
        Map<Producto, Integer> copia = new LinkedHashMap<>(carrito);
        Tarea.ejecutar(() -> TiendaDAO.crearPedido(Sesion.usuario(), copia, metodo), id -> {
            ActividadDAO.registrar(Sesion.usuario().getEmail(), "Compra realizada, pedido numero " + id);
            carrito.clear();
            pintarCarrito();
            Dialogos.exito(this, "Pedido realizado", "Tu pedido numero " + id + " se ha registrado. Puedes seguir su estado en Mis pedidos");
        }, error -> Dialogos.error(this, "No se pudo comprar", error));
    }

    // ---------------- ayudas ----------------

    public static String euros(double v) {
        return String.format("%,.2f EUR", v).replace(',', 'X').replace('.', ',').replace('X', '.');
    }

    private JPanel fila(String etiqueta, JLabel valor) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(Ui.texto(etiqueta, Tema.TEXTO_SUAVE, 14), BorderLayout.WEST);
        p.add(valor, BorderLayout.EAST);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        return p;
    }

    private JLabel izq(JLabel l) {
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    // aqui un panel que se ajusta al ancho de la pantalla, asi las tarjetas no se salen por la derecha
    private static class PanelAjustado extends JPanel implements Scrollable {
        PanelAjustado(LayoutManager layout) {
            super(layout);
        }

        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 20; }
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 120; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
