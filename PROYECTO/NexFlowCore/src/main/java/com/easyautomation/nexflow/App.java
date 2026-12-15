package com.easyautomation.nexflow;

import com.easyautomation.nexflow.config.Config;
import com.easyautomation.nexflow.config.Preferencias;
import com.easyautomation.nexflow.datos.ActividadDAO;
import com.easyautomation.nexflow.datos.BaseDatos;
import com.easyautomation.nexflow.datos.RepositorioUsuarios;
import com.easyautomation.nexflow.datos.UsuariosFirebase;
import com.easyautomation.nexflow.datos.UsuariosLocal;
import com.easyautomation.nexflow.modelo.ErrorApp;
import com.easyautomation.nexflow.modelo.Usuario;
import com.easyautomation.nexflow.servicio.Sesion;
import com.easyautomation.nexflow.ui.PantallaCarga;
import com.easyautomation.nexflow.ui.Tema;
import com.easyautomation.nexflow.ui.comp.Aviso;
import com.easyautomation.nexflow.ui.VentanaAcceso;
import com.easyautomation.nexflow.ui.VentanaPrincipal;
import com.easyautomation.nexflow.ui.comp.Dialogos;

import javax.swing.SwingUtilities;
import java.awt.Rectangle;
import java.sql.SQLException;

// aqui empieza todo: este es el main de NexFlow Core
// orden: leer .env y ajustes -> colores -> base de datos -> pantalla de carga -> login -> ventana principal
public class App {

    private static RepositorioUsuarios repo;
    private static VentanaAcceso acceso;
    private static VentanaPrincipal principal;

    public static void main(String[] args) {
        // aqui leo la configuracion del fichero .env
        Config.cargar();
        // aqui leo los ajustes guardados (tema, tamano de letra...) y aplico los colores a toda la app
        Preferencias.cargar();
        Tema.aplicarPreferencias();
        // aqui arranco la interfaz en el hilo de Swing
        SwingUtilities.invokeLater(App::arrancar);
    }

    private static void arrancar() {
        // aqui abro (o creo la primera vez) la base de datos SQLite
        try {
            BaseDatos.iniciar();
        } catch (SQLException e) {
            Dialogos.error(null, "Base de datos", "No se pudo abrir la base de datos: " + e.getMessage());
            System.exit(1);
        }
        repo = crearRepositorio();
        // aqui la pantalla de carga se puede quitar desde Ajustes
        if (Preferencias.pantallaCarga()) {
            new PantallaCarga(App::mostrarAcceso).setVisible(true);
        } else {
            mostrarAcceso();
        }
    }

    // aqui elijo donde se guardan los usuarios segun MODO_DATOS del .env
    private static RepositorioUsuarios crearRepositorio() {
        if (Config.usarFirebase()) {
            try {
                return new UsuariosFirebase();
            } catch (ErrorApp e) {
                // aqui si falta la configuracion de Firebase aviso y sigo en modo local
                Dialogos.error(null, "Firebase", e.getMessage() + ". La app arranca en modo local");
            }
        }
        try {
            return new UsuariosLocal();
        } catch (SQLException e) {
            Dialogos.error(null, "Base de datos", "No se pudo preparar la tabla de usuarios: " + e.getMessage());
            System.exit(1);
            return null;
        }
    }

    // aqui abro la ventana de login y registro
    private static void mostrarAcceso() {
        acceso = new VentanaAcceso(repo, App::entrar, App::recargarAcceso);
        acceso.setVisible(true);
    }

    // aqui vuelvo a crear el login en el mismo sitio cuando cambia el tema o la letra
    private static void recargarAcceso() {
        Rectangle sitio = acceso.getBounds();
        acceso.dispose();
        mostrarAcceso();
        acceso.setBounds(sitio);
    }

    // aqui entra el usuario cuando el login es correcto
    private static void entrar(Usuario u) {
        // aqui, si es un usuario de prueba de Firebase, le paso sus datos de ejemplo
        BaseDatos.vincularDatosDePrueba(u);

        // aqui empieza la sesion, y digo que hacer si caduca por inactividad
        Sesion.iniciar(u, repo, () -> {
            ActividadDAO.registrar(u.getEmail(), "Sesion cerrada por inactividad");
            principal.cerrarSesion(true);
            Dialogos.info(null, "Sesion cerrada", "Tu sesion se ha cerrado tras " + Config.minutosInactividad()
                    + " minutos sin actividad. Vuelve a iniciar sesion");
        }, () -> Aviso.mostrar(principal, "Tu sesion se va a cerrar",
                "Queda 1 minuto para el cierre por inactividad. Mueve el raton para seguir dentro", Tema.NARANJA));

        principal = new VentanaPrincipal(App::mostrarAcceso, App::recargarPrincipal);
        principal.setVisible(true);
        // aqui el aviso con lo pendiente (se puede quitar en Ajustes > Notificaciones)
        if (Preferencias.resumenAlEntrar()) {
            principal.mostrarResumen();
        }
    }

    // aqui vuelvo a crear la ventana principal con el tema nuevo, en la misma seccion y el mismo sitio
    private static void recargarPrincipal(String seccion) {
        VentanaPrincipal vieja = principal;
        principal = new VentanaPrincipal(App::mostrarAcceso, App::recargarPrincipal);
        principal.setBounds(vieja.getBounds());
        principal.setExtendedState(vieja.getExtendedState());
        principal.irA(seccion);
        principal.setVisible(true);
        vieja.cerrarSinSesion();
    }
}
