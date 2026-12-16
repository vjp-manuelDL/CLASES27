package com.easyautomation.nexflow.ui;

import com.easyautomation.nexflow.config.Preferencias;

import javax.swing.ImageIcon;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// aqui estan los colores y las fuentes de la app (los mismos que la landing page)
public class Tema {

    // aqui los colores que se usan en toda la app
    // no son final porque cambian al elegir el tema claro u oscuro en Ajustes
    public static Color FONDO, FONDO_2, PANEL, PANEL_2, CAMPO, BORDE;
    public static Color TEXTO, TEXTO_SUAVE, TEXTO_TENUE;
    public static Color CIAN, AZUL, NARANJA, VERDE, ROJO, VIOLETA;

    // aqui colores de detalles concretos (texto encima de botones de color, filas de tablas...)
    public static Color SOBRE_COLOR, SELECCION, TEXTO_SELECCION, FILA_ALTERNA;
    public static Color DEGRADADO, BANNER_1, BANNER_2, BURBUJA, AVISO, BRILLO;

    private static String familia = "SansSerif";
    private static boolean claro;
    private static double escala = 1.0;

    static {
        colores(false);
    }

    // aqui pongo los colores del tema oscuro (el de la landing page) o del tema claro
    private static void colores(boolean temaClaro) {
        claro = temaClaro;
        if (!temaClaro) {
            FONDO = new Color(0x0d1520);
            FONDO_2 = new Color(0x111b28);
            PANEL = new Color(0x172331);
            PANEL_2 = new Color(0x1c2a3a);
            CAMPO = new Color(0x0f1924);
            BORDE = new Color(0x2a3a4d);
            TEXTO = new Color(0xe8f0f8);
            TEXTO_SUAVE = new Color(0x9db0c3);
            TEXTO_TENUE = new Color(0x6f8399);
            CIAN = new Color(0x3cc8f0);
            AZUL = new Color(0x2f8fe8);
            NARANJA = new Color(0xf5a23a);
            VERDE = new Color(0x5ee0a0);
            ROJO = new Color(0xef6b7b);
            VIOLETA = new Color(0xb3a4ff);
            SOBRE_COLOR = new Color(0x0d1520);
            SELECCION = new Color(0x1f4a63);
            TEXTO_SELECCION = Color.WHITE;
            FILA_ALTERNA = new Color(0x132030);
            DEGRADADO = new Color(0x132235);
            BANNER_1 = new Color(0x16324a);
            BANNER_2 = new Color(0x172331);
            BURBUJA = new Color(0x16405f);
            AVISO = new Color(0x2a2540);
            BRILLO = new Color(255, 255, 255, 14);
        } else {
            FONDO = new Color(0xf2f5f9);
            FONDO_2 = new Color(0xffffff);
            PANEL = new Color(0xffffff);
            PANEL_2 = new Color(0xeaf0f6);
            CAMPO = new Color(0xf7f9fc);
            BORDE = new Color(0xd3dce7);
            TEXTO = new Color(0x15212f);
            TEXTO_SUAVE = new Color(0x485a6e);
            TEXTO_TENUE = new Color(0x77889b);
            CIAN = new Color(0x0b93c4);
            AZUL = new Color(0x2a78d4);
            NARANJA = new Color(0xd47a12);
            VERDE = new Color(0x18a067);
            ROJO = new Color(0xd6475a);
            VIOLETA = new Color(0x6f57d9);
            SOBRE_COLOR = Color.WHITE;
            SELECCION = new Color(0xcfe7f5);
            TEXTO_SELECCION = new Color(0x15212f);
            FILA_ALTERNA = new Color(0xf0f4f9);
            DEGRADADO = new Color(0xdcebf8);
            BANNER_1 = new Color(0xdcedfa);
            BANNER_2 = new Color(0xffffff);
            BURBUJA = new Color(0xd8edfa);
            AVISO = new Color(0xeeeaff);
            BRILLO = new Color(0, 0, 0, 12);
        }
    }

    // aqui aplico los ajustes elegidos (tema y tamano de letra) a toda la app
    public static void aplicar(boolean temaClaro, double escalaLetra) {
        colores(temaClaro);
        escala = escalaLetra;
        aplicarGlobal();
    }

    // aqui aplico todos los ajustes de apariencia guardados: tema, letra, color de acento y alto contraste
    public static void aplicarPreferencias() {
        colores(Preferencias.temaClaro());
        escala = Preferencias.escala();
        CIAN = acento(Preferencias.acento());
        if (Preferencias.altoContraste()) {
            // aqui los textos grises pasan a ser mas fuertes y los bordes se marcan mas
            TEXTO_SUAVE = TEXTO;
            TEXTO_TENUE = claro ? new Color(0x3a4a5c) : new Color(0xc3d0dd);
            BORDE = claro ? new Color(0x7d8ea3) : new Color(0x6c829b);
        }
        aplicarGlobal();
        javax.swing.ToolTipManager.sharedInstance().setEnabled(Preferencias.tooltips());
    }

    // aqui el color de acento numero i, un poco mas oscuro en el tema claro para que se lea bien
    public static Color acento(int i) {
        int[] oscuro = {0x3cc8f0, 0x5b9dff, 0xa48bff, 0x4fd88f, 0xf5a23a, 0xf27fb5};
        int[] claroC = {0x0b93c4, 0x2a6fd6, 0x6f57d9, 0x16975e, 0xc8700c, 0xc9407f};
        return new Color(claro ? claroC[i] : oscuro[i]);
    }

    public static boolean esClaro() {
        return claro;
    }

    // aqui elijo la primera fuente que tenga el ordenador de esta lista
    public static void aplicarGlobal() {
        List<String> instaladas = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String f : new String[]{"Segoe UI", "Inter", "Helvetica Neue", "DejaVu Sans"}) {
            if (instaladas.contains(f)) {
                familia = f;
                break;
            }
        }
        // aqui pongo los colores por defecto de Swing para que todo combine
        UIManager.put("Panel.background", new ColorUIResource(FONDO));
        UIManager.put("OptionPane.background", new ColorUIResource(PANEL));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXTO));
        UIManager.put("Label.foreground", new ColorUIResource(TEXTO));
        UIManager.put("ToolTip.background", new ColorUIResource(PANEL_2));
        UIManager.put("ToolTip.foreground", new ColorUIResource(TEXTO));
        UIManager.put("ToolTip.border", javax.swing.BorderFactory.createLineBorder(BORDE));
        UIManager.put("ComboBox.background", new ColorUIResource(CAMPO));
        UIManager.put("ComboBox.foreground", new ColorUIResource(TEXTO));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(AZUL));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("ComboBox.buttonBackground", new ColorUIResource(PANEL_2));
        UIManager.put("CheckBox.background", new ColorUIResource(FONDO));
        UIManager.put("CheckBox.foreground", new ColorUIResource(TEXTO_SUAVE));
        UIManager.put("ScrollPane.background", new ColorUIResource(FONDO));
        UIManager.put("Viewport.background", new ColorUIResource(FONDO));
        UIManager.put("TextArea.background", new ColorUIResource(CAMPO));
        UIManager.put("TextArea.foreground", new ColorUIResource(TEXTO));
        UIManager.put("TextArea.caretForeground", new ColorUIResource(CIAN));
        UIManager.put("Spinner.background", new ColorUIResource(CAMPO));
        UIManager.put("FormattedTextField.background", new ColorUIResource(CAMPO));
        UIManager.put("FormattedTextField.foreground", new ColorUIResource(TEXTO));
    }

    // aqui agrando o encojo una medida segun el tamano de letra (para altos de filas, etc)
    public static int px(int medida) {
        return (int) Math.round(medida * escala);
    }

    // aqui el tamano de una ventana segun la letra elegida, sin pasarse de la pantalla
    public static java.awt.Dimension ventana(int ancho, int alto) {
        java.awt.Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        return new java.awt.Dimension(Math.min(px(ancho), pantalla.width), Math.min(px(alto), pantalla.height));
    }

    // aqui el logo grande: en el tema claro uso el que tiene las letras oscuras
    public static ImageIcon logo(int ancho, int alto) {
        return imagen(claro ? "logo-claro.png" : "logo-transparente.png", ancho, alto);
    }

    // aqui creo una fuente con el tamano que quiera
    // (se multiplica por el tamano de letra elegido en Ajustes)
    public static Font fuente(int estilo, float tam) {
        return new Font(familia, estilo, (int) Math.round(tam * escala));
    }

    // aqui cargo una imagen de la carpeta resources/img
    public static ImageIcon imagen(String nombre) {
        URL url = Tema.class.getResource("/img/" + nombre);
        return url == null ? new ImageIcon() : new ImageIcon(url);
    }

    // aqui cargo una imagen y la escalo
    public static ImageIcon imagen(String nombre, int ancho, int alto) {
        Image img = imagen(nombre).getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    // aqui devuelvo el icono de la app en varios tamanos (Windows elige el que necesita)
    public static List<Image> iconos() {
        List<Image> lista = new ArrayList<>();
        for (int t : new int[]{16, 32, 48, 64, 128, 256}) {
            lista.add(imagen("icono-" + t + ".png").getImage());
        }
        return lista;
    }

    // aqui devuelvo el color de cada rol para las etiquetas
    public static Color colorRol(com.easyautomation.nexflow.modelo.Rol rol) {
        return switch (rol) {
            case ADMIN -> NARANJA;
            case TRABAJADOR -> CIAN;
            case PRACTICAS -> VIOLETA;
            default -> VERDE;
        };
    }
}
