package com.easyautomation.nexflow.ui.secciones;

import com.easyautomation.nexflow.datos.ActividadDAO;
import com.easyautomation.nexflow.datos.FlujosDAO;
import com.easyautomation.nexflow.modelo.Flujo;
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
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

// aqui se gestionan los flujos de automatizacion
// trabajador y admin pueden crear, pausar, ejecutar y borrar
// el de practicas solo puede verlos y ejecutarlos
public class SeccionFlujos extends Seccion {

    private final boolean edita = Permisos.puede(Sesion.usuario(), Accion.EDITAR_FLUJOS);
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private List<Flujo> flujos = new ArrayList<>();
    private final JLabel numActivos = Ui.titulo("0", 26);
    private final JLabel numEjecuciones = Ui.titulo("0", 26);
    private final JLabel numTotal = Ui.titulo("0", 26);

    public SeccionFlujos() {
        super("Flujos de automatizacion", "Procesos que conectan tus herramientas y trabajan solos");

        // aqui arriba tres numeros de resumen
        JPanel arriba = new JPanel(new BorderLayout(0, 14));
        arriba.setOpaque(false);
        JPanel resumen = new JPanel(new GridLayout(1, 3, 16, 0));
        resumen.setOpaque(false);
        resumen.add(dato("Flujos activos", numActivos, Tema.VERDE));
        resumen.add(dato("Ejecuciones totales", numEjecuciones, Tema.CIAN));
        resumen.add(dato("Flujos creados", numTotal, Tema.VIOLETA));
        arriba.add(resumen, BorderLayout.NORTH);

        // aqui un aviso para el usuario de practicas
        if (!edita) {
            Tarjeta aviso = new Tarjeta(new BorderLayout(), Tema.AVISO, Tema.VIOLETA);
            aviso.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
            aviso.add(Ui.texto("Modo practicas: puedes ver y ejecutar flujos pero no crearlos, pausarlos ni borrarlos", Tema.VIOLETA, 14));
            arriba.add(aviso, BorderLayout.SOUTH);
        }
        cuerpo.add(arriba, BorderLayout.NORTH);

        modelo = new DefaultTableModel(new String[]{"N", "Nombre", "Disparador", "Estado", "Ejecuciones", "Ultima ejecucion", "Creado por"}, 0) {
            @Override
            public boolean isCellEditable(int f, int c) { return false; }
        };
        tabla = new JTable(modelo);
        Ui.estilizarTabla(tabla);
        Ui.anchos(tabla, 35, 230, 170, 80, 95, 150, 120);
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        cuerpo.add(Ui.scroll(tabla), BorderLayout.CENTER);

        // aqui los botones segun el rol
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        if (edita) {
            Boton nuevo = new Boton("Nuevo flujo");
            nuevo.addActionListener(e -> nuevoFlujo());
            botones.add(nuevo);
            Boton pausar = new Boton("Activar / Pausar", Boton.Tipo.SECUNDARIO);
            pausar.addActionListener(e -> activarPausar());
            botones.add(pausar);
        }
        Boton ejecutar = new Boton("Ejecutar ahora", Boton.Tipo.NARANJA);
        ejecutar.addActionListener(e -> ejecutar());
        botones.add(ejecutar);
        if (edita) {
            Boton borrar = new Boton("Eliminar", Boton.Tipo.PELIGRO);
            borrar.addActionListener(e -> eliminar());
            botones.add(borrar);
        }
        accionesCabecera(botones);
    }

    @Override
    public void refrescar() {
        Tarea.ejecutar(FlujosDAO::listar, lista -> {
            flujos = lista;
            modelo.setRowCount(0);
            for (Flujo f : lista) {
                modelo.addRow(new Object[]{f.id, f.nombre, f.disparador, f.activo ? "Activo" : "Pausado",
                        f.ejecuciones, f.ultimaEjecucion == null ? "Nunca" : f.ultimaEjecucion, f.creadoPor});
            }
            int[] r = FlujosDAO.resumen();
            numActivos.setText(String.valueOf(r[0]));
            numEjecuciones.setText(String.valueOf(r[1]));
            numTotal.setText(String.valueOf(r[2]));
        }, error -> Dialogos.error(this, "Flujos", error));
    }

    // aqui devuelvo el flujo seleccionado o null si no hay ninguno
    private Flujo seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            Dialogos.info(this, "Elige un flujo", "Selecciona primero un flujo de la tabla");
            return null;
        }
        return flujos.get(tabla.convertRowIndexToModel(fila));
    }

    // aqui un formulario para crear un flujo nuevo
    private void nuevoFlujo() {
        Campo nombre = new Campo("Ejemplo: Alta de cliente a factura");
        JComboBox<String> disparador = Ui.combo(new String[]{"Nuevo cliente en CRM", "Correo recibido", "Factura emitida",
                "Pedido en tienda", "Todos los dias a las 8:00", "Formulario web"});
        JTextArea descripcion = Ui.area(4);
        JLabel error = Ui.error();

        JPanel form = new JPanel(new BorderLayout(0, 12));
        form.setOpaque(false);
        form.setPreferredSize(new Dimension(440, 300));
        JPanel arriba = new JPanel(new GridLayout(0, 1, 0, 12));
        arriba.setOpaque(false);
        arriba.add(Ui.grupo("Nombre del flujo", nombre, null));
        arriba.add(Ui.grupo("Que lo pone en marcha", disparador, null));
        form.add(arriba, BorderLayout.NORTH);
        form.add(Ui.grupo("Que hace (descripcion)", Ui.scroll(descripcion), error), BorderLayout.CENTER);

        while (Dialogos.formulario(this, "Nuevo flujo", form, "Crear flujo")) {
            // aqui valido antes de guardar
            String fallo = Validador.obligatorio(nombre.getText(), "El nombre");
            if (fallo == null) fallo = Validador.obligatorio(descripcion.getText(), "La descripcion");
            if (fallo != null) {
                error.setText(fallo);
                continue;
            }
            String n = nombre.getText().trim();
            String d = descripcion.getText().trim();
            String disp = (String) disparador.getSelectedItem();
            Tarea.ejecutar(() -> {
                Permisos.comprobar(Sesion.usuario(), Accion.EDITAR_FLUJOS);
                FlujosDAO.crear(n, d, disp, Sesion.usuario().getNombreCompleto());
                return true;
            }, ok -> {
                ActividadDAO.registrar(Sesion.usuario().getEmail(), "Flujo creado: " + n);
                Dialogos.exito(this, "Flujo creado", "El flujo " + n + " se ha creado y ya esta activo");
                refrescar();
            }, err -> Dialogos.error(this, "Flujos", err));
            return;
        }
    }

    private void activarPausar() {
        Flujo f = seleccionado();
        if (f == null) return;
        Tarea.ejecutar(() -> {
            Permisos.comprobar(Sesion.usuario(), Accion.EDITAR_FLUJOS);
            FlujosDAO.cambiarActivo(f.id, !f.activo);
            return true;
        }, ok -> {
            ActividadDAO.registrar(Sesion.usuario().getEmail(), (f.activo ? "Flujo pausado: " : "Flujo activado: ") + f.nombre);
            refrescar();
        }, err -> Dialogos.error(this, "Flujos", err));
    }

    private void ejecutar() {
        Flujo f = seleccionado();
        if (f == null) return;
        // aqui no dejo ejecutar un flujo pausado
        if (!f.activo) {
            Dialogos.info(this, "Flujo pausado", "Este flujo esta pausado, activalo antes de ejecutarlo");
            return;
        }
        Tarea.ejecutar(() -> {
            Permisos.comprobar(Sesion.usuario(), Accion.EJECUTAR_FLUJOS);
            FlujosDAO.ejecutar(f.id);
            return true;
        }, ok -> {
            ActividadDAO.registrar(Sesion.usuario().getEmail(), "Flujo ejecutado: " + f.nombre);
            Dialogos.exito(this, "Ejecucion completada", "El flujo " + f.nombre + " se ha ejecutado correctamente");
            refrescar();
        }, err -> Dialogos.error(this, "Flujos", err));
    }

    private void eliminar() {
        Flujo f = seleccionado();
        if (f == null) return;
        if (!Dialogos.confirmar(this, "Eliminar flujo", "Seguro que quieres eliminar el flujo " + f.nombre + "? No se puede deshacer", "Eliminar")) {
            return;
        }
        Tarea.ejecutar(() -> {
            Permisos.comprobar(Sesion.usuario(), Accion.EDITAR_FLUJOS);
            FlujosDAO.eliminar(f.id);
            return true;
        }, ok -> {
            ActividadDAO.registrar(Sesion.usuario().getEmail(), "Flujo eliminado: " + f.nombre);
            refrescar();
        }, err -> Dialogos.error(this, "Flujos", err));
    }

    // aqui una tarjeta pequena con un numero grande
    private JPanel dato(String texto, JLabel numero, Color color) {
        Tarjeta t = new Tarjeta(new BorderLayout(0, 4));
        numero.setForeground(color);
        t.add(numero, BorderLayout.CENTER);
        t.add(Ui.texto(texto, Tema.TEXTO_SUAVE, 13), BorderLayout.SOUTH);
        return t;
    }
}
