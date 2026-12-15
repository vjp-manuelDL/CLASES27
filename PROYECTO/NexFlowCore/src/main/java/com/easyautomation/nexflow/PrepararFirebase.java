package com.easyautomation.nexflow;

import com.easyautomation.nexflow.config.Config;
import com.easyautomation.nexflow.datos.BaseDatos;
import com.easyautomation.nexflow.datos.UsuariosFirebase;
import com.easyautomation.nexflow.datos.UsuariosPrueba;
import com.easyautomation.nexflow.modelo.ErrorApp;
import com.easyautomation.nexflow.modelo.Rol;
import com.easyautomation.nexflow.modelo.Usuario;

// aqui una herramienta para preparar Firebase con los usuarios de prueba
// se lanza igual que la app pero con este main (en VS Code: F5 > "Preparar Firebase")
//
// se usa dos veces:
//  1 la primera crea las 5 cuentas (todas como CLIENTE, porque las reglas no dejan registrarse con otro rol)
//  2 despues pones a mano rol = ADMIN a admin@nexflow.es en la consola de Firebase
//  3 la segunda vez entra como ese admin y pone a cada usuario su rol
public class PrepararFirebase {

    public static void main(String[] args) throws Exception {
        Config.cargar();
        BaseDatos.iniciar();
        UsuariosFirebase firebase = new UsuariosFirebase();

        // paso 1: crear las cuentas que falten
        System.out.println("Creando usuarios de prueba en Firebase...");
        for (String[] f : UsuariosPrueba.LISTA) {
            Usuario u = new Usuario();
            u.setNombre(f[1]);
            u.setApellidos(f[2]);
            u.setEmail(f[3]);
            u.setTelefono(f[5]);
            u.setEmpresa("CLIENTE".equals(f[6]) ? "Distribuciones Norte SL" : "EasyAutomation");
            try {
                Usuario creado = firebase.registrar(u, f[4]);
                System.out.println("  creado  " + f[3] + "  uid " + creado.getId());
            } catch (ErrorApp e) {
                // aqui si ya existia lo digo y sigo con el siguiente
                System.out.println("  aviso   " + f[3] + ": " + e.getMessage());
            }
        }

        // paso 2: si el primer admin ya tiene el rol ADMIN, pongo el rol a todos
        String[] admin = UsuariosPrueba.LISTA[0];
        System.out.println();
        Usuario yo = firebase.login(admin[3], admin[4]);
        if (yo.getRol() != Rol.ADMIN) {
            System.out.println("Siguiente paso:");
            System.out.println("  1 Entra en la consola de Firebase > Firestore Database > coleccion usuarios");
            System.out.println("  2 Abre el documento de " + admin[3] + " y cambia el campo rol de CLIENTE a ADMIN");
            System.out.println("  3 Vuelve a lanzar Preparar Firebase para poner el rol al resto");
            firebase.cerrarSesion();
            return;
        }
        System.out.println("Poniendo el rol a cada usuario...");
        for (Usuario u : firebase.listar()) {
            for (String[] f : UsuariosPrueba.LISTA) {
                Rol rol = Rol.valueOf(f[6]);
                if (f[3].equalsIgnoreCase(u.getEmail()) && u.getRol() != rol) {
                    firebase.cambiarRol(u.getId(), rol);
                    System.out.println("  rol     " + u.getEmail() + " -> " + rol.getTexto());
                }
            }
        }
        firebase.cerrarSesion();
        System.out.println();
        System.out.println("Firebase listo: ya puedes arrancar NexFlow Core con MODO_DATOS=firebase");
    }
}
