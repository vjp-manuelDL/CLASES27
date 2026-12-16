package com.easyautomation.nexflow.datos;

import com.easyautomation.nexflow.modelo.ErrorApp;
import com.easyautomation.nexflow.modelo.Rol;
import com.easyautomation.nexflow.modelo.Usuario;

import java.util.List;

// aqui defino lo que se puede hacer con los usuarios
// hay dos versiones: UsuariosLocal (SQLite) y UsuariosFirebase (Firebase)
// asi el resto de la app no sabe ni le importa donde se guardan
public interface RepositorioUsuarios {

    // aqui se registra un usuario nuevo (siempre como CLIENTE)
    Usuario registrar(Usuario datos, String password) throws ErrorApp;

    // aqui se comprueba el correo y la contrasena y se devuelve el usuario
    Usuario login(String email, String password) throws ErrorApp;

    // aqui se guardan los cambios del perfil (nombre, telefono...)
    void actualizarPerfil(Usuario usuario) throws ErrorApp;

    // aqui se cambia la contrasena comprobando antes la actual
    void cambiarPassword(Usuario usuario, String actual, String nueva) throws ErrorApp;

    // aqui el administrador saca la lista de todos los usuarios
    List<Usuario> listar() throws ErrorApp;

    // aqui el administrador borra un usuario
    void eliminar(String id) throws ErrorApp;

    // aqui el administrador cambia el rol de un usuario
    void cambiarRol(String id, Rol rol) throws ErrorApp;

    // aqui se cierra la sesion (en Firebase se olvidan los tokens)
    void cerrarSesion();

    // aqui se dice donde se guardan los usuarios (para mostrarlo en la barra de estado)
    String descripcion();

    // aqui se dice si se puede cambiar el correo desde la app
    boolean permiteCambiarEmail();

    // ---------- cuenta de Google (solo en Firebase, en local no se puede) ----------

    // aqui se dice si se puede vincular la cuenta con Google
    default boolean permiteGoogle() {
        return false;
    }

    // aqui se entra con una cuenta de Google ya vinculada (sin contrasena)
    default Usuario loginGoogle() throws ErrorApp {
        throw new ErrorApp("El inicio de sesion con Google solo funciona en modo Firebase");
    }

    // aqui se vincula la cuenta de Google a la sesion actual y se devuelve su correo de Google
    default String vincularGoogle() throws ErrorApp {
        throw new ErrorApp("Vincular con Google solo funciona en modo Firebase");
    }

    // aqui se devuelve el correo de Google vinculado, o null si no hay ninguno
    default String googleVinculado() throws ErrorApp {
        return null;
    }

    // aqui se quita la cuenta de Google de la sesion actual
    default void desvincularGoogle() throws ErrorApp {
        throw new ErrorApp("Vincular con Google solo funciona en modo Firebase");
    }
}
