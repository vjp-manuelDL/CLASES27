package com.easyautomation.nexflow.datos;

import com.easyautomation.nexflow.config.Config;
import com.easyautomation.nexflow.modelo.ErrorApp;
import com.easyautomation.nexflow.modelo.Rol;
import com.easyautomation.nexflow.modelo.Usuario;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

// aqui guardo los usuarios en Firebase (igual que el ejemplo de clase, por su API REST)
//  - Firebase Authentication: registro, login y contrasenas (Google las guarda cifradas)
//    y tambien la cuenta de Google vinculada, para entrar sin contrasena
//  - Cloud Firestore: coleccion "usuarios" con el perfil y el rol de cada uno
public class UsuariosFirebase implements RepositorioUsuarios {

    private static final String AUTH = "https://identitytoolkit.googleapis.com/v1/accounts:";
    private static final String TOKEN = "https://securetoken.googleapis.com/v1/token?key=";

    private final String apiKey;
    private final String urlFirestore;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

    // aqui guardo los tokens de la sesion actual
    private String idToken;
    private String refreshToken;
    private long tokenCaduca;

    public UsuariosFirebase() throws ErrorApp {
        apiKey = Config.apiKeyFirebase();
        String proyecto = Config.proyectoFirebase();
        // aqui compruebo que el .env tenga las claves de Firebase
        if (apiKey.isBlank() || proyecto.isBlank()) {
            throw new ErrorApp("Falta FIREBASE_API_KEY o FIREBASE_PROJECT_ID en el fichero .env");
        }
        urlFirestore = "https://firestore.googleapis.com/v1/projects/" + proyecto + "/databases/(default)/documents/usuarios";
    }

    @Override
    public Usuario registrar(Usuario datos, String password) throws ErrorApp {
        // 1 aqui creo la cuenta en Firebase Authentication
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("email", datos.getEmail().trim().toLowerCase());
        cuerpo.addProperty("password", password);
        cuerpo.addProperty("returnSecureToken", true);
        JsonObject resp = postAuth("signUp", cuerpo);
        guardarTokens(resp.get("idToken").getAsString(), resp.get("refreshToken").getAsString(), resp.get("expiresIn").getAsString());

        datos.setId(resp.get("localId").getAsString());
        datos.setEmail(datos.getEmail().trim().toLowerCase());
        datos.setRol(Rol.CLIENTE);
        datos.setFechaAlta(BaseDatos.ahora());

        // 2 aqui creo su perfil en Firestore, si falla borro la cuenta para no dejarla a medias
        try {
            peticionFirestore("PATCH", "/" + datos.getId(), aDocumento(datos).toString());
        } catch (ErrorApp e) {
            borrarCuentaPropia();
            throw e;
        }
        cerrarSesion();
        return datos;
    }

    @Override
    public Usuario login(String email, String password) throws ErrorApp {
        // 1 aqui compruebo correo y contrasena con Firebase Authentication
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("email", email.trim().toLowerCase());
        cuerpo.addProperty("password", password);
        cuerpo.addProperty("returnSecureToken", true);
        JsonObject resp = postAuth("signInWithPassword", cuerpo);
        guardarTokens(resp.get("idToken").getAsString(), resp.get("refreshToken").getAsString(), resp.get("expiresIn").getAsString());
        String uid = resp.get("localId").getAsString();

        // 2 aqui leo su perfil y su rol de Firestore
        HttpResponse<String> r = peticionFirestoreSinError("GET", "/" + uid, null);
        if (r.statusCode() == 404 && !r.body().contains("does not exist")) {
            // si no tiene perfil es que un administrador lo elimino: borro tambien la cuenta de acceso
            borrarCuentaPropia();
            cerrarSesion();
            throw new ErrorApp("Esta cuenta fue eliminada por un administrador");
        }
        comprobarRespuesta(r);
        return deDocumento(JsonParser.parseString(r.body()).getAsJsonObject());
    }

    @Override
    public void actualizarPerfil(Usuario u) throws ErrorApp {
        // aqui solo actualizo los campos del perfil (el rol no se toca, lo prohiben las reglas)
        String mascara = "?updateMask.fieldPaths=nombre&updateMask.fieldPaths=apellidos"
                + "&updateMask.fieldPaths=telefono&updateMask.fieldPaths=empresa";
        JsonObject campos = new JsonObject();
        campos.add("nombre", texto(u.getNombre()));
        campos.add("apellidos", texto(u.getApellidos()));
        campos.add("telefono", texto(u.getTelefono()));
        campos.add("empresa", texto(u.getEmpresa()));
        JsonObject doc = new JsonObject();
        doc.add("fields", campos);
        peticionFirestore("PATCH", "/" + u.getId() + mascara, doc.toString());
    }

    @Override
    public void cambiarPassword(Usuario u, String actual, String nueva) throws ErrorApp {
        // 1 aqui vuelvo a iniciar sesion con la contrasena actual para comprobar que es suya
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("email", u.getEmail());
        cuerpo.addProperty("password", actual);
        cuerpo.addProperty("returnSecureToken", true);
        JsonObject resp;
        try {
            resp = postAuth("signInWithPassword", cuerpo);
        } catch (ErrorApp e) {
            throw new ErrorApp("La contrasena actual no es correcta");
        }
        // 2 aqui cambio la contrasena en Firebase Authentication
        JsonObject cambio = new JsonObject();
        cambio.addProperty("idToken", resp.get("idToken").getAsString());
        cambio.addProperty("password", nueva);
        cambio.addProperty("returnSecureToken", true);
        JsonObject r = postAuth("update", cambio);
        guardarTokens(r.get("idToken").getAsString(), r.get("refreshToken").getAsString(), r.get("expiresIn").getAsString());
    }

    @Override
    public List<Usuario> listar() throws ErrorApp {
        // aqui pido todos los documentos de la coleccion usuarios (solo lo permite a admins)
        List<Usuario> lista = new ArrayList<>();
        String pagina = "";
        do {
            String ruta = "?pageSize=100" + (pagina.isEmpty() ? "" : "&pageToken=" + URLEncoder.encode(pagina, StandardCharsets.UTF_8));
            HttpResponse<String> r = peticionFirestore("GET", ruta, null);
            JsonObject json = JsonParser.parseString(r.body()).getAsJsonObject();
            if (json.has("documents")) {
                for (JsonElement e : json.getAsJsonArray("documents")) {
                    lista.add(deDocumento(e.getAsJsonObject()));
                }
            }
            pagina = json.has("nextPageToken") ? json.get("nextPageToken").getAsString() : "";
        } while (!pagina.isEmpty());
        return lista;
    }

    @Override
    public void eliminar(String id) throws ErrorApp {
        // aqui borro el perfil de Firestore
        // la cuenta de acceso se borra sola la proxima vez que ese usuario intente entrar
        peticionFirestore("DELETE", "/" + id, null);
    }

    @Override
    public void cambiarRol(String id, Rol rol) throws ErrorApp {
        JsonObject campos = new JsonObject();
        campos.add("rol", texto(rol.name()));
        JsonObject doc = new JsonObject();
        doc.add("fields", campos);
        peticionFirestore("PATCH", "/" + id + "?updateMask.fieldPaths=rol", doc.toString());
    }

    @Override
    public void cerrarSesion() {
        // aqui olvido los tokens, asi nadie puede seguir usando la sesion
        idToken = null;
        refreshToken = null;
        tokenCaduca = 0;
    }

    @Override
    public String descripcion() {
        return "Firebase (Authentication + Firestore)";
    }

    // ---------- cuenta de Google ----------

    @Override
    public boolean permiteGoogle() {
        return GoogleOAuth.configurado();
    }

    @Override
    public Usuario loginGoogle() throws ErrorApp {
        // 1 aqui el usuario elige su cuenta en la pagina de Google y me llega su token
        String tokenGoogle = GoogleOAuth.pedirToken();
        // 2 aqui se lo paso a Firebase Authentication, que devuelve el usuario que tiene esa cuenta vinculada
        JsonObject resp = postAuthGoogle(cuerpoGoogle(tokenGoogle, null));
        guardarTokens(resp.get("idToken").getAsString(), resp.get("refreshToken").getAsString(), resp.get("expiresIn").getAsString());
        String uid = resp.get("localId").getAsString();

        // 3 aqui leo su perfil: si no tiene es que esa cuenta de Google no esta vinculada a nadie
        HttpResponse<String> r = peticionFirestoreSinError("GET", "/" + uid, null);
        if (r.statusCode() == 404 && !r.body().contains("does not exist")) {
            // aqui Firebase habra creado una cuenta nueva vacia, la borro para no dejar cuentas sueltas
            borrarCuentaPropia();
            cerrarSesion();
            throw new ErrorApp("Esa cuenta de Google no esta vinculada a ningun usuario. Entra con tu correo y contrasena y vinculala desde Mi perfil");
        }
        comprobarRespuesta(r);
        return deDocumento(JsonParser.parseString(r.body()).getAsJsonObject());
    }

    @Override
    public String vincularGoogle() throws ErrorApp {
        asegurarToken();
        String tokenGoogle = GoogleOAuth.pedirToken();
        // aqui al mandar tambien el idToken de la sesion, Firebase une la cuenta de Google a este usuario
        JsonObject resp = postAuthGoogle(cuerpoGoogle(tokenGoogle, idToken));
        guardarTokens(resp.get("idToken").getAsString(), resp.get("refreshToken").getAsString(), resp.get("expiresIn").getAsString());
        String correo = googleVinculado();
        return correo == null ? (resp.has("email") ? resp.get("email").getAsString() : "") : correo;
    }

    @Override
    public String googleVinculado() throws ErrorApp {
        asegurarToken();
        // aqui pido los datos de la cuenta y miro si entre sus proveedores esta google.com
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("idToken", idToken);
        JsonObject resp = postAuth("lookup", cuerpo);
        if (!resp.has("users")) {
            return null;
        }
        JsonObject user = resp.getAsJsonArray("users").get(0).getAsJsonObject();
        if (!user.has("providerUserInfo")) {
            return null;
        }
        for (JsonElement e : user.getAsJsonArray("providerUserInfo")) {
            JsonObject p = e.getAsJsonObject();
            if ("google.com".equals(p.get("providerId").getAsString())) {
                return p.has("email") ? p.get("email").getAsString() : "cuenta de Google";
            }
        }
        return null;
    }

    @Override
    public void desvincularGoogle() throws ErrorApp {
        asegurarToken();
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("idToken", idToken);
        JsonArray quitar = new JsonArray();
        quitar.add("google.com");
        cuerpo.add("deleteProvider", quitar);
        cuerpo.addProperty("returnSecureToken", true);
        JsonObject resp = postAuth("update", cuerpo);
        if (resp.has("idToken")) {
            guardarTokens(resp.get("idToken").getAsString(), resp.get("refreshToken").getAsString(), resp.get("expiresIn").getAsString());
        }
    }

    // aqui el cuerpo para signInWithIdp: el token de Google y, si se esta vinculando, el idToken de la sesion
    private JsonObject cuerpoGoogle(String tokenGoogle, String idTokenSesion) {
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("postBody", "id_token=" + URLEncoder.encode(tokenGoogle, StandardCharsets.UTF_8) + "&providerId=google.com");
        cuerpo.addProperty("requestUri", "http://localhost");
        cuerpo.addProperty("returnSecureToken", true);
        cuerpo.addProperty("returnIdpCredential", true);
        if (idTokenSesion != null) {
            cuerpo.addProperty("idToken", idTokenSesion);
        }
        return cuerpo;
    }

    // aqui llamo a signInWithIdp y traduzco los errores propios de Google
    private JsonObject postAuthGoogle(JsonObject cuerpo) throws ErrorApp {
        String url = AUTH + "signInWithIdp?key=" + URLEncoder.encode(apiKey, StandardCharsets.UTF_8);
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(20))
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo.toString()))
                .build();
        HttpResponse<String> r = enviar(req);
        if (r.statusCode() != 200) {
            String b = r.body();
            if (b.contains("FEDERATED_USER_ID_ALREADY_LINKED")) throw new ErrorApp("Esa cuenta de Google ya esta vinculada a otro usuario");
            if (b.contains("OPERATION_NOT_ALLOWED")) throw new ErrorApp("Activa el proveedor Google en Firebase Authentication");
            if (b.contains("INVALID_IDP_RESPONSE")) throw new ErrorApp("Firebase no ha aceptado la cuenta de Google, revisa el GOOGLE_CLIENT_ID del .env");
            if (b.contains("EMAIL_EXISTS")) throw new ErrorApp("Ya hay otro usuario con el correo de esa cuenta de Google");
        }
        comprobarRespuesta(r);
        JsonObject j = JsonParser.parseString(r.body()).getAsJsonObject();
        // aqui needConfirmation sale si ese correo ya tiene otra cuenta con contrasena sin vincular
        if (j.has("needConfirmation") && j.get("needConfirmation").getAsBoolean()) {
            throw new ErrorApp("Ese correo ya tiene una cuenta con contrasena. Entra con ella y vincula Google desde Mi perfil");
        }
        return j;
    }

    @Override
    public boolean permiteCambiarEmail() {
        // Firebase pide verificar el correo nuevo por email, por eso aqui no se cambia
        return false;
    }

    // ---------- peticiones a Firebase Authentication ----------

    private JsonObject postAuth(String accion, JsonObject cuerpo) throws ErrorApp {
        String url = AUTH + accion + "?key=" + URLEncoder.encode(apiKey, StandardCharsets.UTF_8);
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(20))
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo.toString()))
                .build();
        HttpResponse<String> r = enviar(req);
        comprobarRespuesta(r);
        return JsonParser.parseString(r.body()).getAsJsonObject();
    }

    // aqui borro la cuenta con la que hay sesion (Firebase solo deja borrar la propia sin Admin SDK)
    private void borrarCuentaPropia() {
        if (idToken == null) {
            return;
        }
        try {
            JsonObject cuerpo = new JsonObject();
            cuerpo.addProperty("idToken", idToken);
            postAuth("delete", cuerpo);
        } catch (ErrorApp e) {
            System.out.println("No se pudo borrar la cuenta de acceso: " + e.getMessage());
        }
    }

    // aqui guardo los tokens y calculo cuando caducan
    private void guardarTokens(String id, String refresh, String segundos) {
        idToken = id;
        refreshToken = refresh;
        tokenCaduca = System.currentTimeMillis() + Long.parseLong(segundos) * 1000;
    }

    // aqui renuevo el token si le queda menos de un minuto (duran 1 hora)
    private void asegurarToken() throws ErrorApp {
        if (idToken == null) {
            throw new ErrorApp("La sesion ha terminado, vuelve a iniciar sesion");
        }
        if (System.currentTimeMillis() < tokenCaduca - 60_000) {
            return;
        }
        String form = "grant_type=refresh_token&refresh_token=" + URLEncoder.encode(refreshToken, StandardCharsets.UTF_8);
        HttpRequest req = HttpRequest.newBuilder(URI.create(TOKEN + URLEncoder.encode(apiKey, StandardCharsets.UTF_8)))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();
        HttpResponse<String> r = enviar(req);
        comprobarRespuesta(r);
        JsonObject j = JsonParser.parseString(r.body()).getAsJsonObject();
        guardarTokens(j.get("id_token").getAsString(), j.get("refresh_token").getAsString(), j.get("expires_in").getAsString());
    }

    // ---------- peticiones a Cloud Firestore ----------

    private HttpResponse<String> peticionFirestore(String metodo, String ruta, String cuerpo) throws ErrorApp {
        HttpResponse<String> r = peticionFirestoreSinError(metodo, ruta, cuerpo);
        comprobarRespuesta(r);
        return r;
    }

    private HttpResponse<String> peticionFirestoreSinError(String metodo, String ruta, String cuerpo) throws ErrorApp {
        asegurarToken();
        HttpRequest.BodyPublisher pub = cuerpo == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(cuerpo);
        HttpRequest req = HttpRequest.newBuilder(URI.create(urlFirestore + ruta))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + idToken)
                .timeout(Duration.ofSeconds(20))
                .method(metodo, pub)
                .build();
        return enviar(req);
    }

    private HttpResponse<String> enviar(HttpRequest req) throws ErrorApp {
        try {
            return http.send(req, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new ErrorApp("No hay conexion con Firebase, revisa tu conexion a internet");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ErrorApp("Operacion cancelada");
        }
    }

    // aqui traduzco los errores de Firebase a mensajes claros en castellano
    private void comprobarRespuesta(HttpResponse<String> r) throws ErrorApp {
        if (r.statusCode() >= 200 && r.statusCode() < 300) {
            return;
        }
        String msg = "";
        try {
            JsonObject err = JsonParser.parseString(r.body()).getAsJsonObject().getAsJsonObject("error");
            msg = err.get("message").getAsString();
        } catch (Exception ignorado) {
            // si la respuesta no es JSON me quedo con el codigo
        }
        if (msg.startsWith("EMAIL_EXISTS")) throw new ErrorApp("Ya existe una cuenta con ese correo");
        if (msg.startsWith("INVALID_LOGIN_CREDENTIALS") || msg.startsWith("EMAIL_NOT_FOUND") || msg.startsWith("INVALID_PASSWORD"))
            throw new ErrorApp("Correo o contrasena incorrectos");
        if (msg.startsWith("WEAK_PASSWORD")) throw new ErrorApp("La contrasena es demasiado debil");
        if (msg.startsWith("INVALID_EMAIL")) throw new ErrorApp("El formato del correo no es valido");
        if (msg.startsWith("USER_DISABLED")) throw new ErrorApp("Esta cuenta esta desactivada");
        if (msg.startsWith("TOO_MANY_ATTEMPTS")) throw new ErrorApp("Demasiados intentos, espera unos minutos y vuelve a probar");
        if (msg.startsWith("OPERATION_NOT_ALLOWED") || msg.startsWith("CONFIGURATION_NOT_FOUND"))
            throw new ErrorApp("Activa el acceso con Correo/Contrasena en Firebase Authentication");
        if (msg.startsWith("TOKEN_EXPIRED") || msg.startsWith("INVALID_ID_TOKEN") || msg.startsWith("CREDENTIAL_TOO_OLD"))
            throw new ErrorApp("La sesion ha caducado, vuelve a iniciar sesion");
        if (msg.contains("API key not valid")) throw new ErrorApp("La FIREBASE_API_KEY del .env no es valida");
        if (msg.contains("database") && msg.contains("does not exist")) throw new ErrorApp("Crea la base de datos Firestore en la consola de Firebase");
        if (msg.contains("has not been used") || msg.contains("is disabled")) throw new ErrorApp("Activa Cloud Firestore en la consola de Firebase");
        if (r.statusCode() == 403) throw new ErrorApp("No tienes permiso para esta accion (reglas de Firestore)");
        if (r.statusCode() == 404) throw new ErrorApp("No se ha encontrado el usuario");
        throw new ErrorApp("Firebase ha devuelto un error (" + r.statusCode() + ")");
    }

    // ---------- conversion entre Usuario y documento de Firestore ----------

    // aqui paso un Usuario al formato que entiende Firestore {"fields": {"nombre": {"stringValue": ...}}}
    private JsonObject aDocumento(Usuario u) {
        JsonObject campos = new JsonObject();
        campos.add("nombre", texto(u.getNombre()));
        campos.add("apellidos", texto(u.getApellidos()));
        campos.add("email", texto(u.getEmail()));
        campos.add("telefono", texto(u.getTelefono()));
        campos.add("empresa", texto(u.getEmpresa()));
        campos.add("rol", texto(u.getRol().name()));
        campos.add("fechaAlta", texto(u.getFechaAlta()));
        JsonObject doc = new JsonObject();
        doc.add("fields", campos);
        return doc;
    }

    // aqui hago lo contrario: de documento de Firestore a Usuario
    private Usuario deDocumento(JsonObject doc) {
        String nombreDoc = doc.get("name").getAsString();
        String id = nombreDoc.substring(nombreDoc.lastIndexOf('/') + 1);
        JsonObject f = doc.has("fields") ? doc.getAsJsonObject("fields") : new JsonObject();
        return new Usuario(id, leer(f, "nombre"), leer(f, "apellidos"), leer(f, "email"), leer(f, "telefono"),
                leer(f, "empresa"), Rol.desdeTexto(leer(f, "rol")), leer(f, "fechaAlta"));
    }

    private static JsonObject texto(String valor) {
        JsonObject o = new JsonObject();
        o.addProperty("stringValue", valor == null ? "" : valor);
        return o;
    }

    private static String leer(JsonObject campos, String clave) {
        if (!campos.has(clave)) {
            return "";
        }
        JsonObject v = campos.getAsJsonObject(clave);
        return v.has("stringValue") ? v.get("stringValue").getAsString() : "";
    }
}
