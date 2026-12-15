package com.easyautomation.nexflow.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

// aqui guardo los ajustes que elige cada usuario en la rueda de ajustes
// se guardan en datos/preferencias.properties, asi se recuerdan al volver a abrir la app
public class Preferencias {

    private static final Path FICHERO = Path.of("datos", "preferencias.properties");
    private static final Properties valores = new Properties();

    // aqui los tamanos de letra que se pueden elegir y cuanto se agranda cada uno
    public static final String[] TAMANOS = {"Pequena", "Normal", "Grande", "Muy grande"};
    private static final double[] ESCALAS = {0.9, 1.0, 1.12, 1.25};

    // aqui los minutos de inactividad que se pueden elegir (0 es usar el valor del .env)
    public static final int[] MINUTOS = {0, 5, 10, 15, 30, 60};

    // aqui leo el fichero al arrancar (si no existe se usan los valores por defecto)
    public static void cargar() {
        if (!Files.exists(FICHERO)) {
            return;
        }
        try (Reader r = Files.newBufferedReader(FICHERO, StandardCharsets.UTF_8)) {
            valores.load(r);
        } catch (IOException e) {
            System.out.println("No se pudieron leer los ajustes, uso los de por defecto");
        }
    }

    // aqui guardo los ajustes en el fichero
    public static void guardar() {
        try {
            Files.createDirectories(FICHERO.getParent());
            try (Writer w = Files.newBufferedWriter(FICHERO, StandardCharsets.UTF_8)) {
                valores.store(w, "aqui se guardan los ajustes de NexFlow Core");
            }
        } catch (IOException e) {
            System.out.println("No se pudieron guardar los ajustes: " + e.getMessage());
        }
    }

    // aqui vuelvo a los valores por defecto (menos el correo recordado)
    public static void restablecer() {
        String correo = correoRecordado();
        valores.clear();
        setCorreoRecordado(correo);
    }

    // ---------- apariencia ----------

    public static boolean temaClaro() {
        return "claro".equals(valores.getProperty("tema", "oscuro"));
    }

    public static void setTemaClaro(boolean claro) {
        valores.setProperty("tema", claro ? "claro" : "oscuro");
    }

    // aqui devuelvo la posicion del tamano de letra en TAMANOS (1 es Normal)
    public static int tamanoLetra() {
        try {
            int i = Integer.parseInt(valores.getProperty("letra", "1"));
            return Math.max(0, Math.min(TAMANOS.length - 1, i));
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    public static void setTamanoLetra(int i) {
        valores.setProperty("letra", String.valueOf(i));
    }

    // aqui lo que hay que multiplicar el tamano de las letras
    public static double escala() {
        return ESCALAS[tamanoLetra()];
    }

    // aqui lo que se agranda la letra con el tamano numero i
    public static double escalaDe(int i) {
        return ESCALAS[i];
    }

    // ---------- sesion ----------

    // aqui los minutos sin actividad elegidos (0 = el valor del .env)
    public static int minutosInactividad() {
        try {
            return Integer.parseInt(valores.getProperty("minutos", "0"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static void setMinutosInactividad(int m) {
        valores.setProperty("minutos", String.valueOf(m));
    }

    public static boolean confirmarCerrarSesion() {
        return Boolean.parseBoolean(valores.getProperty("confirmarSalir", "true"));
    }

    public static void setConfirmarCerrarSesion(boolean b) {
        valores.setProperty("confirmarSalir", String.valueOf(b));
    }

    public static boolean recordarCorreo() {
        return Boolean.parseBoolean(valores.getProperty("recordarCorreo", "false"));
    }

    public static void setRecordarCorreo(boolean b) {
        valores.setProperty("recordarCorreo", String.valueOf(b));
        if (!b) {
            setCorreoRecordado("");
        }
    }

    public static String correoRecordado() {
        return valores.getProperty("correo", "");
    }

    public static void setCorreoRecordado(String correo) {
        valores.setProperty("correo", correo == null ? "" : correo);
    }

    // ---------- apariencia y accesibilidad ----------

    // aqui los colores de acento que se pueden elegir (0 es el cian de la web)
    public static final String[] ACENTOS = {"Cian", "Azul", "Violeta", "Verde", "Naranja", "Rosa"};

    public static int acento() {
        return entero("acento", 0, 0, ACENTOS.length - 1);
    }

    public static void setAcento(int i) {
        valores.setProperty("acento", String.valueOf(i));
    }

    public static boolean altoContraste() {
        return booleano("altoContraste", false);
    }

    public static void setAltoContraste(boolean b) {
        valores.setProperty("altoContraste", String.valueOf(b));
    }

    public static boolean tooltips() {
        return booleano("tooltips", true);
    }

    public static void setTooltips(boolean b) {
        valores.setProperty("tooltips", String.valueOf(b));
    }

    // ---------- notificaciones ----------

    public static boolean resumenAlEntrar() {
        return booleano("resumen", true);
    }

    public static void setResumenAlEntrar(boolean b) {
        valores.setProperty("resumen", String.valueOf(b));
    }

    public static boolean avisoInactividad() {
        return booleano("avisoInactividad", true);
    }

    public static void setAvisoInactividad(boolean b) {
        valores.setProperty("avisoInactividad", String.valueOf(b));
    }

    public static boolean sonido() {
        return booleano("sonido", false);
    }

    public static void setSonido(boolean b) {
        valores.setProperty("sonido", String.valueOf(b));
    }

    // ---------- idioma y hora ----------

    public static boolean hora24() {
        return booleano("hora24", true);
    }

    public static void setHora24(boolean b) {
        valores.setProperty("hora24", String.valueOf(b));
    }

    public static boolean relojBarra() {
        return booleano("reloj", true);
    }

    public static void setRelojBarra(boolean b) {
        valores.setProperty("reloj", String.valueOf(b));
    }

    private static boolean booleano(String clave, boolean defecto) {
        return Boolean.parseBoolean(valores.getProperty(clave, String.valueOf(defecto)));
    }

    private static int entero(String clave, int defecto, int min, int max) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(valores.getProperty(clave, String.valueOf(defecto)))));
        } catch (NumberFormatException e) {
            return defecto;
        }
    }

    // ---------- al abrir la app ----------

    public static boolean pantallaCarga() {
        return Boolean.parseBoolean(valores.getProperty("pantallaCarga", "true"));
    }

    public static void setPantallaCarga(boolean b) {
        valores.setProperty("pantallaCarga", String.valueOf(b));
    }
}
