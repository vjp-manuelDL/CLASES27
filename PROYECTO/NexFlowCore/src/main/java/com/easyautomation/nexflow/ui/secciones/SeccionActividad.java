package com.easyautomation.nexflow.ui.secciones;

import com.easyautomation.nexflow.datos.ActividadDAO;
import com.easyautomation.nexflow.ui.comp.Boton;
import com.easyautomation.nexflow.ui.comp.Tarea;
import com.easyautomation.nexflow.ui.comp.Ui;
import com.easyautomation.nexflow.ui.comp.Dialogos;

import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.FlowLayout;

// aqui el admin ve el registro de actividad: quien entra, quien compra o quien borra
public class SeccionActividad extends Seccion {

    private final DefaultTableModel modelo;

    public SeccionActividad() {
        super("Actividad", "Ultimas 200 acciones registradas en la app");

        modelo = new DefaultTableModel(new String[]{"Fecha", "Usuario", "Accion"}, 0) {
            @Override
            public boolean isCellEditable(int f, int c) { return false; }
        };
        JTable tabla = new JTable(modelo);
        Ui.estilizarTabla(tabla);
        Ui.anchos(tabla, 150, 240, 560);
        cuerpo.add(Ui.scroll(tabla));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        // aqui el boton para volver a leer el registro
        Boton recargar = new Boton("Actualizar", Boton.Tipo.SECUNDARIO);
        recargar.addActionListener(e -> refrescar());
        botones.add(recargar);
        accionesCabecera(botones);
    }

    // aqui leo las ultimas 200 acciones y las pongo en la tabla
    @Override
    public void refrescar() {
        Tarea.ejecutar(() -> ActividadDAO.ultimas(200), filas -> {
            modelo.setRowCount(0);
            for (String[] f : filas) {
                modelo.addRow(f);
            }
        }, error -> Dialogos.error(this, "Actividad", error));
    }
}
