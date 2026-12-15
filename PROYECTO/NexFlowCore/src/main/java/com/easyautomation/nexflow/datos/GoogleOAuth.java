package com.easyautomation.nexflow.datos;

import com.easyautomation.nexflow.config.Config;
import com.easyautomation.nexflow.modelo.ErrorApp;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;

import java.awt.Desktop;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

// aqui hago el inicio de sesion con Google para apps de escritorio (OAuth 2.0 con PKCE)
// 1 abro el navegador con la pagina de Google para elegir la cuenta
// 2 Google vuelve a un mini servidor de la app en 127.0.0.1 con un codigo
// 3 cambio ese codigo por un id_token de Google, que luego se le pasa a Firebase
// la app nunca ve la contrasena de Google, eso lo hace la pagina de Google
public class GoogleOAuth {

    private static final String AUTORIZAR = "https://accounts.google.com/o/oauth2/v2/auth";
    private static final String TOKEN = "https://oauth2.googleapis.com/token";
    private static final int ESPERA_SEGUNDOS = 180;

    // aqui digo si el .env tiene los datos del cliente de Google
    public static boolean configurado() {
        return !Config.googleClientId().isBlank() && !Config.googleClientSecret().isBlank();
    }

    // aqui abro Google, espero a que el usuario elija su cuenta y devuelvo el id_token de Google
    public static String pedirToken() throws ErrorApp {
        if (!configurado()) {
            throw new ErrorApp("Falta GOOGLE_CLIENT_ID o GOOGLE_CLIENT_SECRET en el fichero .env");
        }
        // aqui los valores aleatorios de seguridad: state evita respuestas falsas y el verifier es el PKCE
        String state = aleatorio(24);
        String verifier = aleatorio(48);
        String challenge = sha256Base64(verifier);

        CompletableFuture<Map<String, String>> respuesta = new CompletableFuture<>();
        HttpServer servidor;
        try {
            // aqui el mini servidor solo escucha en este ordenador y en un puerto libre
            servidor = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        } catch (IOException e) {
            throw new ErrorApp("No se pudo preparar el inicio de sesion con Google");
        }
        String redirect = "http://127.0.0.1:" + servidor.getAddress().getPort();
        servidor.createContext("/", intercambio -> {
            Map<String, String> datos = leerParametros(intercambio.getRequestURI().getRawQuery());
            boolean ok = datos.containsKey("code");
            String html = "<html><head><meta charset='utf-8'><title>NexFlow Core</title></head>"
                    + "<body style='font-family:Segoe UI,Arial;background:#0d1520;color:#e8f0f8;text-align:center;padding-top:80px'>"
                    + "<h2 style='color:" + (ok ? "#5ee0a0" : "#ef6b7b") + "'>" + (ok ? "Listo" : "No se completo") + "</h2>"
                    + "<p>" + (ok ? "Ya puedes cerrar esta pestana y volver a NexFlow Core" : "Vuelve a NexFlow Core e intentalo de nuevo") + "</p>"
                    + "</body></html>";
            byte[] cuerpo = html.getBytes(StandardCharsets.UTF_8);
            intercambio.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
            intercambio.sendResponseHeaders(200, cuerpo.length);
            try (OutputStream os = intercambio.getResponseBody()) {
                os.write(cuerpo);
            }
            if (datos.containsKey("code") || datos.containsKey("error")) {
                respuesta.complete(datos);
            }
        });
        servidor.start();

        try {
            // aqui abro el navegador con la pagina de Google
            String url = AUTORIZAR
                    + "?client_id=" + cod(Config.googleClientId())
                    + "&redirect_uri=" + cod(redirect)
                    + "&response_type=code"
                    + "&scope=" + cod("openid email profile")
                    + "&code_challenge=" + challenge
                    + "&code_challenge_method=S256"
                    + "&state=" + state
                    + "&prompt=select_account";
            abrirNavegador(url);

            // aqui espero la respuesta de Google (como mucho 3 minutos)
            Map<String, String> datos;
            try {
                datos = respuesta.get(ESPERA_SEGUNDOS, TimeUnit.SECONDS);
            } catch (TimeoutException e) {
                throw new ErrorApp("No se ha completado el inicio de sesion con Google a tiempo, vuelve a intentarlo");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new ErrorApp("Operacion cancelada");
            } catch (ExecutionException e) {
                throw new ErrorApp("No se pudo completar el inicio de sesion con Google");
            }
            if (datos.containsKey("error")) {
                throw new ErrorApp("access_denied".equals(datos.get("error"))
                        ? "Has cancelado el inicio de sesion con Google"
                        : "Google ha devuelto un error: " + datos.get("error"));
            }
            if (!state.equals(datos.get("state"))) {
                throw new ErrorApp("La respuesta de Google no es valida, vuelve a intentarlo");
            }
            return cambiarCodigo(datos.get("code"), verifier, redirect);
        } finally {
            servidor.stop(0);
        }
    }

    // aqui cambio el codigo que da Google por el id_token (con el verifier del PKCE)
    private static String cambiarCodigo(String codigo, String verifier, String redirect) throws ErrorApp {
        String form = "code=" + cod(codigo)
                + "&client_id=" + cod(Config.googleClientId())
                + "&client_secret=" + cod(Config.googleClientSecret())
                + "&redirect_uri=" + cod(redirect)
                + "&grant_type=authorization_code"
                + "&code_verifier=" + cod(verifier);
        HttpRequest req = HttpRequest.newBuilder(URI.create(TOKEN))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .timeout(Duration.ofSeconds(20))
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();
        try {
            HttpResponse<String> r = HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
            JsonObject j;
            try {
                j = JsonParser.parseString(r.body()).getAsJsonObject();
            } catch (RuntimeException e) {
                // aqui la respuesta no es JSON (por ejemplo un proxy o un corte de red)
                throw new ErrorApp("Google ha devuelto una respuesta no valida (" + r.statusCode() + ")");
            }
            if (r.statusCode() != 200 || !j.has("id_token")) {
                String error = j.has("error") ? j.get("error").getAsString() : String.valueOf(r.statusCode());
                if (error.contains("invalid_client")) {
                    throw new ErrorApp("El GOOGLE_CLIENT_ID o el GOOGLE_CLIENT_SECRET del .env no son validos");
                }
                throw new ErrorApp("Google no ha aceptado el inicio de sesion (" + error + ")");
            }
            return j.get("id_token").getAsString();
        } catch (IOException e) {
            throw new ErrorApp("No hay conexion con Google, revisa tu conexion a internet");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ErrorApp("Operacion cancelada");
        }
    }

    // aqui abro la pagina en el navegador del sistema
    private static void abrirNavegador(String url) throws ErrorApp {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
                return;
            }
            // aqui un plan b si Java no puede abrir el navegador (Windows o Linux)
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
            } else {
                new ProcessBuilder("xdg-open", url).start();
            }
            return;
        } catch (IOException e) {
            // sigo abajo con el error
        }
        throw new ErrorApp("No se pudo abrir el navegador para iniciar sesion con Google");
    }

    // aqui saco los parametros de la direccion (code, state, error)
    private static Map<String, String> leerParametros(String query) {
        Map<String, String> m = new HashMap<>();
        if (query == null) {
            return m;
        }
        for (String par : query.split("&")) {
            int i = par.indexOf('=');
            if (i > 0) {
                m.put(URLDecoder.decode(par.substring(0, i), StandardCharsets.UTF_8),
                        URLDecoder.decode(par.substring(i + 1), StandardCharsets.UTF_8));
            }
        }
        return m;
    }

    private static String aleatorio(int bytes) {
        byte[] b = new byte[bytes];
        new SecureRandom().nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }

    private static String sha256Base64(String texto) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String cod(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
