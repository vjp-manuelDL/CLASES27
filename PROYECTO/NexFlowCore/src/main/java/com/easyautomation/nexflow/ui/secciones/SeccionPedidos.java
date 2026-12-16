package com.easyautomation.nexflow.ui.secciones;

import com.easyautomation.nexflow.datos.ActividadDAO;
import com.easyautomation.nexflow.datos.TiendaDAO;
import com.easyautomation.nexflow.modelo.Pedido;
import com.easyautomation.nexflow.servicio.Permisos;
import com.easyautomation.nexflow.servicio.Permisos.Accion;
import com.easyautomation.nexflow.servicio.Sesion;
import com.easyautomation.nexflow.ui.Tema;
import com.easyautomation.nexflow.ui.comp.Boton;
import com.easyautomation.nexflow.ui.comp.Dialogos;
import com.easyautomation.nexflow.ui.comp.Tarea;
import com.easyautomation.nexflow.ui.comp.Ui;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

// aqui se ven los pedidos: el cliente ve los suyos y el trabajador/admin todos (y cambia su estado)
public class SeccionPedidos extends Seccion {

    private final boolean gestiona;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private List<Pedido> pedidos = new ArrayList<>();
    private final JComboBox<String> estado = Ui.combo(new String[]{"Pendiente", "En proceso", "Completado", "Cancelado"});

    public SeccionPedidos() {
        super(Permisos.puede(Sesion.usuario(), Accion.GESTIONAR_PEDIDOS) ? "Pedidos" : "Mis pedidos",
                Permisos.puede(Sesion.usuario(), Accion.GESTIONAR_PEDIDOS)
                        ? "Pedidos de todos los clientes, cambia su estado segun se van tramitando"
                        : "Historial de tus compras y su estado");
        gestiona = Permisos.puede(Sesion.usuario(), Accion.GESTIONAR_PEDIDOS);

        String[] columnas = gestiona
                ? new String[]{"N", "Fecha", "Cliente", "Productos", "Pago", "Total", "Estado"}
                : new String[]{"N", "Fecha", "Productos", "Pago", "Total", "Estado"};
        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int f, int c) { return false; }
        };
        tabla = new JTable(modelo);
        Ui.estilizarTabla(tabla);
        if (gestiona) {
            Ui.anchos(tabla, 35, 150, 120, 300, 170, 110, 95);
        } else {
            Ui.anchos(tabla, 35, 150, 400, 170, 110, 95);
        }
        tabla.getColumnModel().getColumn(0).setMaxWidth(60);
        cuerpo.add(Ui.scroll(tabla));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        if (gestiona) {
            botones.add(Ui.texto("Nuevo estado", Tema.TEXTO_SUAVE, 13));
            botones.add(estado);
            Boton cambiar = new Boton("Cambiar estado");
            cambiar.addActionListener(e -> cambiarEstado());
            botones.add(cambiar);
        }
        // aqui el boton para volver a leer los pedidos de la base de datos
        Boton recargar = new Boton("Actualizar", Boton.Tipo.SECUNDARIO);
        recargar.addActionListener(e -> refrescar());
        botones.add(recargar);
        accionesCabecera(botones);
    }

    // aqui cargo los pedidos cada vez que se entra en la seccion
    @Override
    public void refrescar() {
        // aqui el cliente pide solo sus pedidos (su id) y el trabajador todos (null)
        String filtro = gestiona ? null : Sesion.usuario().getId();
        Tarea.ejecutar(() -> TiendaDAO.listarPedidos(filtro), lista -> {
            pedidos = lista;
            modelo.setRowCount(0);
            for (Pedido p : lista) {
                if (gestiona) {
                    modelo.addRow(new Object[]{p.id, p.fecha, p.usuarioNombre, p.resumen, p.metodoPago, SeccionTienda.euros(p.total), p.estado});
                } else {
                    modelo.addRow(new Object[]{p.id, p.fecha, p.resumen, p.metodoPago, SeccionTienda.euros(p.total), p.estado});
                }
            }
        }, error -> Dialogos.error(this, "Pedidos", error));
    }

    // aqui el trabajador o el admin cambia el estado del pedido elegido (comprobando antes el permiso)
    private void cambiarEstado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            Dialogos.info(this, "Elige un pedido", "Selecciona primero un pedido de la tabla");
            return;
        }
        Pedido p = pedidos.get(tabla.convertRowIndexToModel(fila));
        String nuevo = (String) estado.getSelectedItem();
        Tarea.ejecutar(() -> {
            Permisos.comprobar(Sesion.usuario(), Accion.GESTIONAR_PEDIDOS);
            TiendaDAO.cambiarEstado(p.id, nuevo);
            return true;
        }, ok -> {
            ActividadDAO.registrar(Sesion.usuario().getEmail(), "Pedido " + p.id + " cambiado a " + nuevo);
            refrescar();
        }, error -> Dialogos.error(this, "Pedidos", error));
    }
}
