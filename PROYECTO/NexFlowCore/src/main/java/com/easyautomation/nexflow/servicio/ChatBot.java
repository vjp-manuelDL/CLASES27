package com.easyautomation.nexflow.servicio;

import com.easyautomation.nexflow.modelo.Usuario;

import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.Map;

// aqui esta el asistente virtual "Flowy"
// funciona con palabras clave: busca palabras en la pregunta y elige la respuesta
public class ChatBot {

    // aqui cada grupo de palabras clave tiene su respuesta
    private static final Map<String[], String> RESPUESTAS = new LinkedHashMap<>();

    static {
        RESPUESTAS.put(new String[]{"hola", "buenas", "hey", "saludos"},
                "Hola {nombre}! Soy Flowy, el asistente de NexFlow Core. Preguntame por planes, pedidos, flujos o tu cuenta");
        RESPUESTAS.put(new String[]{"precio", "plan", "cuesta", "tarifa", "coste"},
                "Tenemos tres planes: Business (149 euros/mes), Corporate (399 euros/mes) y Enterprise (990 euros/mes). Los ves en la seccion Tienda");
        RESPUESTAS.put(new String[]{"comprar", "compra", "compro", "carrito", "pagar"},
                "Para comprar entra en Tienda, anade productos al carrito y pulsa Finalizar compra. El pedido aparece en Mis pedidos");
        RESPUESTAS.put(new String[]{"pedido", "factura", "estado"},
                "Puedes ver el estado de tus compras en Mis pedidos. Pasan por Pendiente, En proceso y Completado");
        RESPUESTAS.put(new String[]{"contrasena", "password", "clave"},
                "Para cambiar la contrasena entra en Mi perfil, escribe la actual y la nueva (8 caracteres, mayuscula, minuscula y numero)");
        RESPUESTAS.put(new String[]{"perfil", "mis datos", "nombre", "telefono"},
                "Tus datos personales los puedes cambiar en Mi perfil y se guardan al momento");
        RESPUESTAS.put(new String[]{"flujo", "automatiz", "rpa", "robot"},
                "Un flujo conecta tus herramientas: por ejemplo cuando entra un cliente en el CRM se crea su factura en el ERP. Los trabajadores los gestionan en la seccion Flujos");
        RESPUESTAS.put(new String[]{"conector", "erp", "crm", "api"},
                "NexFlow conecta con CRM, ERP, correo, bases de datos y cualquier API REST. Si tu sistema no tiene API usamos robots RPA");
        RESPUESTAS.put(new String[]{"ayuda", "soporte", "problema", "error", "incidencia"},
                "Si tienes un problema abre una consulta en la seccion Ayuda y un trabajador te respondera lo antes posible");
        RESPUESTAS.put(new String[]{"horario", "contacto", "correo", "email"},
                "Puedes escribirnos a hola@easyautomation-nexflow.es, atendemos de lunes a viernes de 9:00 a 18:00");
        RESPUESTAS.put(new String[]{"seguridad", "cifrado", "privacidad"},
                "Las contrasenas se guardan cifradas y cada usuario solo ve lo que le permite su rol");
        RESPUESTAS.put(new String[]{"gracias", "genial", "perfecto"},
                "De nada {nombre}! Si necesitas algo mas aqui estoy");
        RESPUESTAS.put(new String[]{"adios", "hasta luego", "chao"},
                "Hasta luego {nombre}, que tengas un buen dia");
    }

    // aqui recibo la pregunta y devuelvo la respuesta
    public static String responder(String pregunta, Usuario u) {
        String texto = normalizar(pregunta);
        String nombre = u == null ? "" : u.getNombre();

        // aqui una respuesta especial que depende del rol del usuario
        if (texto.contains("que puedo hacer") || texto.contains("mi rol") || texto.contains("permiso")) {
            return quePuedeHacer(u);
        }
        // aqui recorro las palabras clave y devuelvo la primera respuesta que encaje
        for (Map.Entry<String[], String> e : RESPUESTAS.entrySet()) {
            for (String clave : e.getKey()) {
                if (texto.contains(clave)) {
                    return e.getValue().replace("{nombre}", nombre);
                }
            }
        }
        return "No he entendido la pregunta. Prueba con palabras como planes, pedido, contrasena, flujos o ayuda";
    }

    // aqui explico que puede hacer cada tipo de usuario
    private static String quePuedeHacer(Usuario u) {
        if (u == null) {
            return "Inicia sesion para saber que puedes hacer";
        }
        return switch (u.getRol()) {
            case ADMIN -> "Eres administrador: gestionas usuarios y roles, ves la actividad y puedes usar todas las secciones";
            case TRABAJADOR -> "Eres trabajador: gestionas flujos, pedidos de clientes y respondes las consultas de ayuda";
            case PRACTICAS -> "Estas en practicas: puedes ver y probar los flujos y leer las consultas, pero no modificarlas";
            default -> "Eres cliente: puedes comprar en la tienda, ver tus pedidos y abrir consultas de ayuda";
        };
    }

    // aqui quito tildes y mayusculas para comparar mejor las palabras
    private static String normalizar(String s) {
        String sinTildes = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase().trim();
    }
}
