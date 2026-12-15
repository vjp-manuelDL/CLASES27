package com.easyautomation.nexflow.ui.secciones;

import com.easyautomation.nexflow.datos.ActividadDAO;
import com.easyautomation.nexflow.modelo.Rol;
import com.easyautomation.nexflow.modelo.Usuario;
import com.easyautomation.nexflow.servicio.Permisos;
import com.easyautomation.nexflow.servicio.Permisos.Accion;
import com.easyautomation.nexflow.servicio.Sesion;
import com.easyautomation.nexflow.ui.Tema;
import com.easyautomation.nexflow.ui.comp.Boton;
import com.easyautomation.nexflow.ui.comp.Campo;
import com.easyautomation.nexflow.ui.comp.Dialogos;
import com.easyautomation.nexflow.ui.comp.Tarea;
import com.easyautomation.nexflow.ui.comp.Ui;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

// aqui esta la vista exclusiva del administrador: lista de usuarios, cambiar rol y eliminar
public class SeccionUsuarios extends Seccion {

    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final Campo buscar = new Campo("Buscar por nombre o correo");
    private final JComboBox<String> filtroRol = Ui.combo(new String[]{"Todos los roles", "Administrador", "Trabajador", "Practicas", "Cliente"});
    private final JPanel contadores = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private List<Usuario> todos = new ArrayList<>();
    private List<Usuario> visibles = new ArrayList<>();

    public SeccionUsuarios() {
        super("Usuarios", "Gestion de cuentas: solo el administrador puede ver esta pantalla");

        // aqui arriba el buscador, el filtro de rol y los contadores
        JPanel arriba = new JPanel(new BorderLayout(12, 10));
        arriba.setOpaque(false);
        buscar.setPreferredSize(new Dimension(320, 42));
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filtros.setOpaque(false);
        filtros.add(buscar);
        filtros.add(filtroRol);
        arriba.add(filtros, BorderLayout.WEST);
        contadores.setOpaque(false);
        arriba.add(contadores, BorderLayout.SOUTH);
        cuerpo.add(arriba, BorderLayout.NORTH);

        // aqui cada vez que escribe o cambia el filtro, vuelvo a pintar la tabla
        buscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { pintar(); }
            public void removeUpdate(DocumentEvent e) { pintar(); }
            public void changedUpdate(DocumentEvent e) { pintar(); }
        });
        filtroRol.addActionListener(e -> pintar());

        modelo = new DefaultTableModel(new String[]{"Nombre", "Correo", "Telefono", "Empresa", "Rol", "Fecha de alta"}, 0) {
            @Override
            public boolean isCellEditable(int f, int c) { return false; }
        };
        tabla = new JTable(modelo);
        Ui.estilizarTabla(tabla);
        Ui.anchos(tabla, 200, 240, 100, 170, 110, 130);
        cuerpo.add(Ui.scroll(tabla), BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        Boton rol = new Boton("Cambiar rol");
        rol.addActionListener(e -> cambiarRol());
        Boton borrar = new Boton("Eliminar usuario", Boton.Tipo.PELIGRO);
        borrar.addActionListener(e -> eliminar());
        Boton recargar = new Boton("Actualizar", Boton.Tipo.SECUNDARIO);
        recargar.addActionListener(e -> refrescar());
        botones.add(rol);
        botones.add(borrar);
        botones.add(recargar);
        accionesCabecera(botones);
    }

    @Override
    public void refrescar() {
        // aqui pido la lista actualizada (en local a SQLite y en Firebase a Firestore)
        Tarea.ejecutar(() -> {
            Permisos.comprobar(Sesion.usuario(), Accion.ADMIN_USUARIOS);
            return Sesion.repo().listar();
        }, lista -> {
            todos = lista;
            pintar();
        }, error -> Dialogos.error(this, "Usuarios", error));
    }

    // aqui aplico el buscador y el filtro y relleno la tabla
    private void pintar() {
        String texto = buscar.getText().trim().toLowerCase();
        String rolElegido = (String) filtroRol.getSelectedItem();
        visibles = new ArrayList<>();
        modelo.setRowCount(0);
        for (Usuario u : todos) {
            boolean encajaTexto = texto.isEmpty() || u.getNombreCompleto().toLowerCase().contains(texto)
                    || u.getEmail().toLowerCase().contains(texto);
            boolean encajaRol = filtroRol.getSelectedIndex() == 0 || u.getRol().getTexto().equals(rolElegido);
            if (encajaTexto && encajaRol) {
                visibles.add(u);
                String nombre = u.getNombreCompleto() + (u.getId().equals(Sesion.usuario().getId()) ? "  (tu)" : "");
                modelo.addRow(new Object[]{nombre, u.getEmail(), vacio(u.getTelefono()), vacio(u.getEmpresa()),
                        u.getRol().getTexto(), u.getFechaAlta()});
            }
        }

        // aqui los contadores de usuarios por rol
        contadores.removeAll();
        contadores.add(Ui.texto(todos.size() + " usuarios en total", Tema.TEXTO_SUAVE, 13));
        for (Rol r : Rol.values()) {
            long n = todos.stream().filter(u -> u.getRol() == r).count();
            contadores.add(Ui.pildora(r.getTexto() + ": " + n, Tema.colorRol(r)));
        }
        contadores.revalidate();
        contadores.repaint();
    }

    private Usuario seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            Dialogos.info(this, "Elige un usuario", "Selecciona primero un usuario de la tabla");
            return null;
        }
        return visibles.get(tabla.convertRowIndexToModel(fila));
    }

    private long numAdmins() {
        return todos.stream().filter(u -> u.getRol() == Rol.ADMIN).count();
    }

    // aqui el admin cambia el rol de otro usuario
    private void cambiarRol() {
        Usuario u = seleccionado();
        if (u == null) return;
        // aqui no dejo que el admin se cambie el rol a si mismo (se quedaria sin acceso)
        if (u.getId().equals(Sesion.usuario().getId())) {
            Dialogos.error(this, "No permitido", "No puedes cambiar tu propio rol, pidelo a otro administrador");
            return;
        }
        JComboBox<Rol> combo = Ui.combo(Rol.values());
        combo.setSelectedItem(u.getRol());
        JPanel form = new JPanel(new BorderLayout(0, 10));
        form.setOpaque(false);
        form.setPreferredSize(new Dimension(380, 110));
        form.add(Ui.texto("Usuario: " + u.getNombreCompleto() + " (" + u.getEmail() + ")", Tema.TEXTO_SUAVE, 13), BorderLayout.NORTH);
        form.add(Ui.grupo("Nuevo rol", combo, null), BorderLayout.CENTER);
        if (!Dialogos.formulario(this, "Cambiar rol", form, "Guardar")) {
            return;
        }
        Rol nuevo = (Rol) combo.getSelectedItem();
        if (nuevo == u.getRol()) {
            return;
        }
        // aqui no dejo quitar el ultimo administrador
        if (u.getRol() == Rol.ADMIN && numAdmins() <= 1) {
            Dialogos.error(this, "No permitido", "Debe quedar al menos un administrador");
            return;
        }
        Tarea.ejecutar(() -> {
            Permisos.comprobar(Sesion.usuario(), Accion.ADMIN_USUARIOS);
            Sesion.repo().cambiarRol(u.getId(), nuevo);
            return true;
        }, ok -> {
            ActividadDAO.registrar(Sesion.usuario().getEmail(), "Rol de " + u.getEmail() + " cambiado a " + nuevo.getTexto());
            Dialogos.exito(this, "Rol cambiado", u.getNombreCompleto() + " ahora es " + nuevo.getTexto());
            refrescar();
        }, error -> Dialogos.error(this, "Usuarios", error));
    }

    // aqui el admin elimina un usuario despues de confirmar
    private void eliminar() {
        Usuario u = seleccionado();
        if (u == null) return;
        // aqui bloqueo que el admin se borre a si mismo
        if (u.getId().equals(Sesion.usuario().getId())) {
            Dialogos.error(this, "No permitido", "No puedes eliminar tu propia cuenta mientras estas conectado");
            return;
        }
        if (u.getRol() == Rol.ADMIN && numAdmins() <= 1) {
            Dialogos.error(this, "No permitido", "No se puede eliminar el ultimo administrador");
            return;
        }
        // aqui pido confirmacion antes de borrar
        if (!Dialogos.confirmar(this, "Eliminar usuario", "Vas a eliminar a " + u.getNombreCompleto() + " (" + u.getEmail()
                + "). Esta accion no se puede deshacer. Quieres continuar?", "Eliminar")) {
            return;
        }
        Tarea.ejecutar(() -> {
            Permisos.comprobar(Sesion.usuario(), Accion.ADMIN_USUARIOS);
            Sesion.repo().eliminar(u.getId());
            return true;
        }, ok -> {
            ActividadDAO.registrar(Sesion.usuario().getEmail(), "Usuario eliminado: " + u.getEmail());
            Dialogos.exito(this, "Usuario eliminado", "La cuenta de " + u.getEmail() + " se ha eliminado");
            refrescar();
        }, error -> Dialogos.error(this, "Usuarios", error));
    }

    private String vacio(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }
}
