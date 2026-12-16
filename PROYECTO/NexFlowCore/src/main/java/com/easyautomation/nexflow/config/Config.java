package com.easyautomation.nexflow.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// aqui leo el fichero .env para que las claves no esten escritas en el codigo
public class Config {

    private static final Map<String, String> valores = new HashMap<>();

    // aqui cargo el .env al arrancar (si no existe uso el .env.example y si no, valores por defecto)
    public static void cargar() {
        Path env = Path.of(".env");
        if (!Files.exists(env)) {
            env = Path.of(".env.example");
        }
        if (Files.exists(env)) {
            try {
                List<String> lineas = Files.readAllLines(env, StandardCharsets.UTF_8);
                for (String linea : lineas) {
                    linea = linea.trim();
                    // aqui me salto los comentarios y las lineas vacias
                    if (linea.isEmpty() || linea.startsWith("#") || !linea.contains("=")) {
                        continue;
                    }
                    int pos = linea.indexOf('=');
                    valores.put(linea.substring(0, pos).trim(), linea.substring(pos + 1).trim());
                }
            } catch (IOException e) {
                System.out.println("No se pudo leer el fichero .env, uso valores por defecto");
            }
        }
    }

    // aqui devuelvo un valor del .env o el valor por defecto si no esta
    public static String get(String clave, String porDefecto) {
        // las variables de entorno del sistema tienen prioridad sobre el fichero
        String sistema = System.getenv(clave);
        if (sistema != null && !sistema.isBlank()) {
            return sistema.trim();
        }
        String valor = valores.get(clave);
        return (valor == null || valor.isBlank()) ? porDefecto : valor;
    }

    // aqui digo si la app trabaja con Firebase o con la base de datos local
    public static boolean usarFirebase() {
        return "firebase".equalsIgnoreCase(get("MODO_DATOS", "local"));
    }

    public static String apiKeyFirebase() {
        return get("FIREBASE_API_KEY", "");
    }

    public static String proyectoFirebase() {
        return get("FIREBASE_PROJECT_ID", "");
    }

    public static String rutaBaseDatos() {
        return get("DB_RUTA", "datos/nexflow.db");
    }

    // aqui los minutos sin actividad: manda lo elegido en Ajustes y si no, lo del .env
    public static int minutosInactividad() {
        int elegido = Preferencias.minutosInactividad();
        if (elegido > 0) {
            return elegido;
        }
        try {
            return Integer.parseInt(get("MINUTOS_INACTIVIDAD", "15"));
        } catch (NumberFormatException e) {
            return 15;
        }
    }

    // aqui los datos del cliente de Google para vincular cuentas (Google Cloud > Credenciales)
    public static String googleClientId() {
        return get("GOOGLE_CLIENT_ID", "");
    }

    public static String googleClientSecret() {
        return get("GOOGLE_CLIENT_SECRET", "");
    }
}
