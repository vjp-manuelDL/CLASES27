package com.easyautomation.nexflow.servicio;

import com.easyautomation.nexflow.config.Config;
import com.easyautomation.nexflow.config.Preferencias;
import com.easyautomation.nexflow.datos.PerfilDAO;
import com.easyautomation.nexflow.datos.RepositorioUsuarios;
import com.easyautomation.nexflow.modelo.Perfil;
import com.easyautomation.nexflow.modelo.Usuario;

import javax.swing.Timer;
import java.awt.AWTEvent;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// aqui guardo quien ha iniciado sesion y controlo el tiempo sin actividad
// si pasan X minutos sin tocar raton ni teclado, la sesion se cierra sola
public class Sesion {

    private static Usuario usuario;
    private static Perfil perfil;
    private static boolean avisado;
    private static RepositorioUsuarios repo;
    private static String horaInicio;
    private static long ultimaActividad;
    private static Timer reloj;
    private static AWTEventListener escuchador;

    // aqui empieza la sesion cuando el login es correcto
    public static void iniciar(Usuario u, RepositorioUsuarios repositorio, Runnable alCaducar) {
        iniciar(u, repositorio, alCaducar, () -> { });
    }

    // aqui lo mismo pero con un aviso un minuto antes de cerrar (si esta activado en Ajustes > Notificaciones)
    public static void iniciar(Usuario u, RepositorioUsuarios repositorio, Runnable alCaducar, Runnable alAvisar) {
        usuario = u;
        repo = repositorio;
        perfil = PerfilDAO.cargar(u.getId());
        avisado = false;
        horaInicio = LocalTime.now().format(DateTimeFormatter.ofPattern(Preferencias.hora24() ? "HH:mm" : "hh:mm a", Locale.US));
        ultimaActividad = System.currentTimeMillis();

        // aqui escucho cualquier movimiento de raton o tecla para saber que sigue ahi
        escuchador = e -> {
            ultimaActividad = System.currentTimeMillis();
            avisado = false;
        };
        Toolkit.getDefaultToolkit().addAWTEventListener(escuchador, AWTEvent.MOUSE_EVENT_MASK | AWTEvent.KEY_EVENT_MASK);

        // aqui cada segundo miro si se ha pasado el tiempo
        reloj = new Timer(1000, e -> {
            long quedan = segundosRestantes();
            if (quedan <= 0) {
                cerrar();
                alCaducar.run();
            } else if (quedan <= 60 && !avisado && Preferencias.avisoInactividad()) {
                // aqui aviso una sola vez cuando queda un minuto
                avisado = true;
                alAvisar.run();
            }
        });
        reloj.start();
    }

    // aqui termino la sesion y borro todo
    public static void cerrar() {
        if (reloj != null) {
            reloj.stop();
        }
        if (escuchador != null) {
            Toolkit.getDefaultToolkit().removeAWTEventListener(escuchador);
        }
        if (repo != null) {
            repo.cerrarSesion();
        }
        usuario = null;
    }

    public static long segundosRestantes() {
        long limite = Config.minutosInactividad() * 60_000L;
        return (limite - (System.currentTimeMillis() - ultimaActividad)) / 1000;
    }

    public static Usuario usuario() { return usuario; }
    public static Perfil perfil() { return perfil; }
    public static void setPerfil(Perfil p) { perfil = p; }
    public static RepositorioUsuarios repo() { return repo; }
    public static String horaInicio() { return horaInicio; }
    public static boolean activa() { return usuario != null; }
}
