package com.easyautomation.nexflow.servicio;

import com.easyautomation.nexflow.modelo.ErrorApp;
import com.easyautomation.nexflow.modelo.Rol;
import com.easyautomation.nexflow.modelo.Usuario;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

// aqui decido que puede hacer cada tipo de usuario
// se usa para ensenar el menu y TAMBIEN antes de cada accion (no es solo visual)
public class Permisos {

    // aqui estan todas las acciones de la app
    public enum Accion {
        VER_TIENDA, COMPRAR, VER_MIS_PEDIDOS, GESTIONAR_PEDIDOS,
        VER_FLUJOS, EDITAR_FLUJOS, EJECUTAR_FLUJOS,
        CREAR_TICKET, VER_TODOS_TICKETS, RESPONDER_TICKETS,
        CHATBOT, ADMIN_USUARIOS, VER_ACTIVIDAD
    }

    // aqui la tabla de permisos: rol -> acciones que puede hacer
    private static final Map<Rol, Set<Accion>> TABLA = Map.of(
            Rol.ADMIN, EnumSet.allOf(Accion.class),
            Rol.TRABAJADOR, EnumSet.of(Accion.VER_FLUJOS, Accion.EDITAR_FLUJOS, Accion.EJECUTAR_FLUJOS,
                    Accion.GESTIONAR_PEDIDOS, Accion.VER_TODOS_TICKETS, Accion.RESPONDER_TICKETS, Accion.CHATBOT),
            Rol.PRACTICAS, EnumSet.of(Accion.VER_FLUJOS, Accion.EJECUTAR_FLUJOS, Accion.VER_TODOS_TICKETS, Accion.CHATBOT),
            Rol.CLIENTE, EnumSet.of(Accion.VER_TIENDA, Accion.COMPRAR, Accion.VER_MIS_PEDIDOS, Accion.CREAR_TICKET, Accion.CHATBOT)
    );

    // aqui pregunto si un usuario puede hacer algo
    public static boolean puede(Usuario u, Accion accion) {
        return u != null && TABLA.get(u.getRol()).contains(accion);
    }

    // aqui lo mismo pero si no puede lanzo un error (se llama antes de tocar la base de datos)
    public static void comprobar(Usuario u, Accion accion) throws ErrorApp {
        if (!puede(u, accion)) {
            throw new ErrorApp("No tienes permiso para hacer esto con tu tipo de usuario");
        }
    }
}
