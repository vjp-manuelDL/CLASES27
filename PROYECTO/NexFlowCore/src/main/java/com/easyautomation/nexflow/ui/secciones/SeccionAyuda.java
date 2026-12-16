package com.easyautomation.nexflow.ui.secciones;

import com.easyautomation.nexflow.datos.ActividadDAO;
import com.easyautomation.nexflow.datos.AyudaDAO;
import com.easyautomation.nexflow.modelo.Ticket;
import com.easyautomation.nexflow.servicio.Permisos;
import com.easyautomation.nexflow.servicio.Permisos.Accion;
import com.easyautomation.nexflow.servicio.Sesion;
import com.easyautomation.nexflow.servicio.Validador;
import com.easyautomation.nexflow.ui.Tema;
import com.easyautomation.nexflow.ui.comp.Boton;
import com.easyautomation.nexflow.ui.comp.Campo;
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
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

// aqui esta la ayuda: preguntas frecuentes y consultas (tickets)
// el cliente abre consultas y ve las suyas, el trabajador y el admin las ven todas y las responden
public class SeccionAyuda extends Seccion {

    private final boolean veTodos = Permisos.puede(Sesion.usuario(), Accion.VER_TODOS_TICKETS);
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final JTextArea detalle = Ui.area(6);
    private List<Ticket> tickets = new ArrayList<>();

    // aqui las preguntas frecuentes (pregunta, respuesta)
    private static final String[][] FAQ = {
            {"Como cambio mi contrasena?", "En Mi perfil, escribe la contrasena actual y la nueva dos veces"},
            {"Puedo cambiar de plan?", "Si, compra el plan nuevo en la Tienda y te ajustamos la factura"},
            {"Que es un flujo?", "Un proceso automatico que conecta tus herramientas, por ejemplo CRM con ERP"},
            {"Cuanto tardais en responder?", "Normalmente menos de 24 horas en dias laborables"},
            {"Mis datos estan seguros?", "Las contrasenas se guardan cifradas y cada rol solo ve lo suyo"},
            {"Por que se cerro mi sesion?", "Por seguridad se cierra sola tras unos minutos sin actividad"}
    };

    public SeccionAyuda() {
        super("Ayuda", veTodosTexto());

        // aqui a la izquierda las preguntas frecuentes
        Tarjeta faq = new Tarjeta(new BorderLayout(0, 12));
        faq.setPreferredSize(new Dimension(300, 10));
        faq.add(Ui.titulo("Preguntas frecuentes", 18), BorderLayout.NORTH);
        JPanel lista = new JPanel();
        lista.setOpaque(false);
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        for (String[] p : FAQ) {
            JLabel q = Ui.texto(p[0], Tema.CIAN, 14);
            JLabel r = Ui.texto("<html><div style='width:170px'>" + p[1] + "</div></html>", Tema.TEXTO_SUAVE, 13);
            q.setAlignmentX(Component.LEFT_ALIGNMENT);
            r.setAlignmentX(Component.LEFT_ALIGNMENT);
            lista.add(q);
            lista.add(Box.createVerticalStrut(4));
            lista.add(r);
            lista.add(Box.createVerticalStrut(14));
        }
        JScrollPane sf = Ui.scroll(lista);
        sf.setBorder(BorderFactory.createEmptyBorder());
        sf.getViewport().setBackground(Tema.PANEL);
        faq.add(sf, BorderLayout.CENTER);
        faq.add(Ui.texto("Contacto: hola@easyautomation-nexflow.es", Tema.TEXTO_TENUE, 12), BorderLayout.SOUTH);

        // aqui a la derecha la tabla de consultas y el detalle de la elegida
        modelo = new DefaultTableModel(veTodos
                ? new String[]{"N", "Fecha", "Cliente", "Asunto", "Estado"}
                : new String[]{"N", "Fecha", "Asunto", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int f, int c) { return false; }
        };
        tabla = new JTable(modelo);
        Ui.estilizarTabla(tabla);
        if (veTodos) {
            Ui.anchos(tabla, 35, 100, 120, 260, 100);
        } else {
            Ui.anchos(tabla, 35, 100, 300, 100);
        }
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        tabla.getSelectionModel().addListSelectionListener(e -> mostrarDetalle());

        detalle.setEditable(false);
        detalle.setText("Selecciona una consulta para ver el mensaje y la respuesta");

        Tarjeta consultas = new Tarjeta(new BorderLayout(0, 12));
        consultas.add(Ui.titulo(veTodos ? "Consultas de clientes" : "Mis consultas", 18), BorderLayout.NORTH);
        consultas.add(Ui.scroll(tabla), BorderLayout.CENTER);
        JScrollPane sd = Ui.scroll(detalle);
        sd.setPreferredSize(new Dimension(10, 150));
        consultas.add(sd, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new BorderLayout(18, 0));
        centro.setOpaque(false);
        centro.add(faq, BorderLayout.WEST);
        centro.add(consultas, BorderLayout.CENTER);
        cuerpo.add(centro, BorderLayout.CENTER);

        // aqui los botones segun el rol
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        if (Permisos.puede(Sesion.usuario(), Accion.CREAR_TICKET)) {
            Boton nueva = new Boton("Nueva consulta");
            nueva.addActionListener(e -> nuevaConsulta());
            botones.add(nueva);
        }
        if (Permisos.puede(Sesion.usuario(), Accion.RESPONDER_TICKETS)) {
            Boton responder = new Boton("Responder", Boton.Tipo.NARANJA);
            responder.addActionListener(e -> responder());
            botones.add(responder);
        }
        Boton recargar = new Boton("Actualizar", Boton.Tipo.SECUNDARIO);
        recargar.addActionListener(e -> refrescar());
        botones.add(recargar);
        accionesCabecera(botones);
    }

    private static String veTodosTexto() {
        if (Permisos.puede(Sesion.usuario(), Accion.RESPONDER_TICKETS)) {
            return "Preguntas frecuentes y consultas de los clientes para responder";
        }
        if (Permisos.puede(Sesion.usuario(), Accion.VER_TODOS_TICKETS)) {
            return "Preguntas frecuentes y consultas de los clientes (solo lectura)";
        }
        return "Preguntas frecuentes y tus consultas al equipo de soporte";
    }

    @Override
    public void refrescar() {
        // aqui el cliente pide solo las suyas y el personal todas
        String filtro = veTodos ? null : Sesion.usuario().getId();
        Tarea.ejecutar(() -> AyudaDAO.listar(filtro), lista -> {
            tickets = lista;
            modelo.setRowCount(0);
            for (Ticket t : lista) {
                if (veTodos) {
                    modelo.addRow(new Object[]{t.id, dia(t.fecha), t.usuarioNombre, t.asunto, t.estado});
                } else {
                    modelo.addRow(new Object[]{t.id, dia(t.fecha), t.asunto, t.estado});
                }
            }
        }, error -> Dialogos.error(this, "Ayuda", error));
    }

    // aqui enseno el mensaje y la respuesta de la consulta elegida
    private void mostrarDetalle() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= tickets.size()) {
            return;
        }
        Ticket t = tickets.get(tabla.convertRowIndexToModel(fila));
        String texto = "Consulta " + t.id + " del " + t.fecha + "  -  Categoria: " + t.categoria + "\nMensaje de " + t.usuarioNombre + ":\n" + t.mensaje + "\n\n";
        if (t.respuesta == null || t.respuesta.isBlank()) {
            texto += "Respuesta: todavia sin responder";
        } else {
            texto += "Respuesta de " + t.respondidoPor + ":\n" + t.respuesta;
        }
        detalle.setText(texto);
        detalle.setCaretPosition(0);
    }

    // aqui me quedo solo con el dia (sin la hora) para que quepa en la tabla
    private String dia(String fecha) {
        return fecha != null && fecha.length() >= 10 ? fecha.substring(0, 10) : fecha;
    }

    // aqui el cliente abre una consulta nueva
    private void nuevaConsulta() {
        Campo asunto = new Campo("Resumen corto del problema");
        JComboBox<String> categoria = Ui.combo(new String[]{"Facturacion", "Problema tecnico", "Duda sobre planes", "Flujos", "Otro"});
        JTextArea mensaje = Ui.area(5);
        JLabel error = Ui.error();

        JPanel form = new JPanel(new BorderLayout(0, 12));
        form.setOpaque(false);
        form.setPreferredSize(new Dimension(460, 320));
        JPanel arriba = new JPanel(new GridLayout(0, 1, 0, 12));
        arriba.setOpaque(false);
        arriba.add(Ui.grupo("Asunto", asunto, null));
        arriba.add(Ui.grupo("Categoria", categoria, null));
        form.add(arriba, BorderLayout.NORTH);
        form.add(Ui.grupo("Explica tu consulta", Ui.scroll(mensaje), error), BorderLayout.CENTER);

        while (Dialogos.formulario(this, "Nueva consulta", form, "Enviar consulta")) {
            // aqui valido que no vengan vacios y que el mensaje tenga algo de contenido
            String fallo = Validador.obligatorio(asunto.getText(), "El asunto");
            if (fallo == null) fallo = Validador.obligatorio(mensaje.getText(), "El mensaje");
            if (fallo == null && mensaje.getText().trim().length() < 10) fallo = "Explica un poco mas la consulta (minimo 10 caracteres)";
            if (fallo != null) {
                error.setText(fallo);
                continue;
            }
            String a = asunto.getText().trim();
            String c = (String) categoria.getSelectedItem();
            String m = mensaje.getText().trim();
            Tarea.ejecutar(() -> {
                Permisos.comprobar(Sesion.usuario(), Accion.CREAR_TICKET);
                AyudaDAO.crearTicket(Sesion.usuario(), a, c, m);
                return true;
            }, ok -> {
                ActividadDAO.registrar(Sesion.usuario().getEmail(), "Consulta abierta: " + a);
                Dialogos.exito(this, "Consulta enviada", "Hemos recibido tu consulta, te responderemos lo antes posible");
                refrescar();
            }, err -> Dialogos.error(this, "Ayuda", err));
            return;
        }
    }

    // aqui el trabajador o el admin responde la consulta elegida
    private void responder() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            Dialogos.info(this, "Elige una consulta", "Selecciona primero una consulta de la tabla");
            return;
        }
        Ticket t = tickets.get(tabla.convertRowIndexToModel(fila));
        JTextArea respuesta = Ui.area(6);
        if (t.respuesta != null) {
            respuesta.setText(t.respuesta);
        }
        JLabel error = Ui.error();
        JPanel form = new JPanel(new BorderLayout(0, 10));
        form.setOpaque(false);
        form.setPreferredSize(new Dimension(460, 280));
        form.add(Ui.texto("<html><div style='width:330px'><b>" + t.asunto + "</b><br>" + t.mensaje + "</div></html>",
                Tema.TEXTO_SUAVE, 13), BorderLayout.NORTH);
        form.add(Ui.grupo("Tu respuesta", Ui.scroll(respuesta), error), BorderLayout.CENTER);

        while (Dialogos.formulario(this, "Responder consulta " + t.id, form, "Enviar respuesta")) {
            String fallo = Validador.obligatorio(respuesta.getText(), "La respuesta");
            if (fallo != null) {
                error.setText(fallo);
                continue;
            }
            String r = respuesta.getText().trim();
            Tarea.ejecutar(() -> {
                Permisos.comprobar(Sesion.usuario(), Accion.RESPONDER_TICKETS);
                AyudaDAO.responder(t.id, r, Sesion.usuario().getNombreCompleto());
                return true;
            }, ok -> {
                ActividadDAO.registrar(Sesion.usuario().getEmail(), "Consulta " + t.id + " respondida");
                refrescar();
            }, err -> Dialogos.error(this, "Ayuda", err));
            return;
        }
    }
}
