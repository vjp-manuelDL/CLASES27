package com.easyautomation.nexflow.servicio;

import java.util.regex.Pattern;

// aqui compruebo que los datos que escribe el usuario son correctos
// cada metodo devuelve null si esta bien o el mensaje de error si esta mal
public class Validador {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$");
    // \p{L} acepta cualquier letra (tambien las que llevan tilde o la enie)
    private static final Pattern NOMBRE = Pattern.compile("^[\\p{L} '-]{2,40}$");
    private static final Pattern TELEFONO = Pattern.compile("^(\\+34)?[6789]\\d{8}$");

    public static String nombre(String valor, String campo) {
        if (vacio(valor)) return campo + " es obligatorio";
        if (!NOMBRE.matcher(valor.trim()).matches()) return campo + " solo puede tener letras (2 a 40)";
        return null;
    }

    public static String email(String valor) {
        if (vacio(valor)) return "El correo es obligatorio";
        if (!EMAIL.matcher(valor.trim()).matches()) return "El correo no tiene un formato valido (ejemplo: nombre@empresa.com)";
        return null;
    }

    // aqui el telefono es opcional, pero si se pone tiene que ser valido
    public static String telefono(String valor) {
        if (vacio(valor)) return null;
        if (!TELEFONO.matcher(valor.replace(" ", "")).matches()) return "El telefono debe tener 9 cifras y empezar por 6, 7, 8 o 9";
        return null;
    }

    // aqui la politica de contrasenas: 8 caracteres, mayuscula, minuscula y numero
    public static String password(String valor) {
        if (vacio(valor)) return "La contrasena es obligatoria";
        if (valor.length() < 8) return "La contrasena debe tener al menos 8 caracteres";
        if (!valor.matches(".*[A-Z].*")) return "La contrasena debe tener al menos una mayuscula";
        if (!valor.matches(".*[a-z].*")) return "La contrasena debe tener al menos una minuscula";
        if (!valor.matches(".*\\d.*")) return "La contrasena debe tener al menos un numero";
        return null;
    }

    public static String repetir(String password, String repetida) {
        if (vacio(repetida)) return "Repite la contrasena";
        if (!password.equals(repetida)) return "Las contrasenas no coinciden";
        return null;
    }

    public static String obligatorio(String valor, String campo) {
        return vacio(valor) ? campo + " es obligatorio" : null;
    }

    // aqui devuelvo un numero del 0 al 4 segun lo fuerte que sea la contrasena (para la barrita)
    public static int fuerza(String pw) {
        int f = 0;
        if (pw.length() >= 8) f++;
        if (pw.matches(".*[A-Z].*") && pw.matches(".*[a-z].*")) f++;
        if (pw.matches(".*\\d.*")) f++;
        if (pw.matches(".*[^A-Za-z0-9].*") || pw.length() >= 12) f++;
        return f;
    }

    public static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }
}
