# NexFlow Core - EasyAutomation

App de escritorio en Java (Swing) del proyecto de 2 DAM

Equipo: Lucas Herrera Moreno, Manuel Delgado Lopes y Karlos Gorrochategui Perez

Tiene registro, login, bienvenida con el nombre del usuario, perfil editable, cuatro tipos de usuario (admin, trabajador, practicas y cliente), panel de administracion, tienda, pedidos, ayuda con consultas, chat bot y flujos de automatizacion

## Que hace falta instalar

| Programa | Para que | Obligatorio |
|---|---|---|
| JDK 17 o superior (por ejemplo Temurin 17 o 21) | compilar y ejecutar Java | Si |
| Visual Studio Code | abrir y ejecutar el proyecto | Si |
| Extension Pack for Java (Microsoft) | que VS Code entienda Java y Maven | Si (VS Code la recomienda sola al abrir la carpeta) |
| Docker | nada | No hace falta |
| MySQL, XAMPP o similar | nada, la base de datos es SQLite y va en un fichero | No hace falta |
| Maven | VS Code ya trae uno dentro | No hace falta |

La primera vez hace falta internet para que se descarguen las librerias del `pom.xml` (Gson, SQLite y jBCrypt)

## Como arrancarlo en VS Code

1. Abre la carpeta del proyecto (`Proyecto_ProyectoDiciembre`) con *Archivo > Abrir carpeta*
2. Si VS Code pregunta por las extensiones recomendadas, pulsa *Instalar*
3. Espera a que abajo a la izquierda ponga que el proyecto Java esta listo (la primera vez tarda un poco porque descarga las librerias)
4. Comprueba que existe el fichero `.env` (si no, copia `.env.example` y llamalo `.env`)
5. Pulsa **F5** y elige **NexFlow Core**, o abre `src/main/java/com/easyautomation/nexflow/App.java` y pulsa *Run* encima del `main`

La base de datos `datos/nexflow.db` se crea sola la primera vez con los usuarios de prueba, los productos de la tienda, flujos y consultas de ejemplo

## Otras formas de arrancarlo

- Doble clic en `ejecutar.bat`: usa `dist/NexFlowCore.jar`, que ya lleva todas las librerias dentro (solo necesita Java 17 o superior). Si has descargado el proyecto de GitHub no viene el jar: genera uno con `mvn package` o arranca desde VS Code
- Con Maven instalado: `mvn exec:java`
- Para generar el jar otra vez: `mvn package` (sale en `target/NexFlowCore.jar`)

## Usuarios de prueba

Tambien salen en la propia app pulsando *Usuarios de prueba* en el login

| Rol | Correo | Contrasena | Que puede hacer |
|---|---|---|---|
| Administrador | admin@nexflow.es | Admin1234 | Todo, mas la gestion de usuarios y el registro de actividad |
| Administrador 2 | admin2@nexflow.es | Admin1234 | Igual que el anterior (sirve para probar que hay varios admins) |
| Trabajador | trabajador@nexflow.es | Trabajador1234 | Pedidos de todos los clientes, crear y gestionar flujos, responder consultas |
| Practicas | practicas@nexflow.es | Practicas1234 | Ver y ejecutar flujos y leer consultas, sin poder modificar nada |
| Cliente | cliente@nexflow.es | Cliente1234 | Tienda, sus pedidos y sus consultas de ayuda |

Todos pueden usar el asistente Flowy y editar su perfil y su contrasena. Las cuentas nuevas que se registran desde la app siempre son de tipo Cliente, y solo un administrador puede cambiarles el rol

## Permisos por rol

| Apartado | Admin | Trabajador | Practicas | Cliente |
|---|---|---|---|---|
| Inicio y Mi perfil | Si | Si | Si | Si |
| Tienda y comprar | Si | No | No | Si |
| Pedidos | Todos y cambiar estado | Todos y cambiar estado | No | Solo los suyos |
| Flujos | Crear, pausar, ejecutar, borrar | Crear, pausar, ejecutar, borrar | Ver y ejecutar | No |
| Ayuda | Ver todas y responder | Ver todas y responder | Ver todas | Crear y ver las suyas |
| Asistente Flowy | Si | Si | Si | Si |
| Usuarios (listar, cambiar rol, eliminar) | Si | No | No | No |
| Actividad | Si | No | No | No |

Los permisos estan en `servicio/Permisos.java`. El menu solo muestra lo que puede ver cada rol y ademas cada accion vuelve a comprobar el permiso antes de tocar la base de datos

## Estado actual: conectado a Firebase

El proyecto ya esta dado de alta en Firebase y el `.env` que se entrega apunta a el:

| Servicio | Estado |
|---|---|
| Proyecto Firebase | `nexflow-core` (plan Spark gratuito) |
| Authentication | Correo electronico/contrasena activado, con las 5 cuentas de prueba |
| Cloud Firestore | Base de datos `(default)` en europe-southwest1 (Madrid), modo produccion |
| Reglas de Firestore | Publicadas desde `firebase/firestore.rules` |
| Coleccion `usuarios` | Un documento por usuario con su perfil y su rol |
| Acceso con Google | Proveedor Google activado y cliente OAuth "App de escritorio" en Google Cloud |

Si quieres probar sin internet, pon `MODO_DATOS=local` en el `.env` y los usuarios pasan a SQLite con BCrypt

## Configuracion (.env)

| Clave | Valor | Para que |
|---|---|---|
| MODO_DATOS | `local` o `firebase` | donde se guardan los usuarios |
| FIREBASE_API_KEY | clave web de Firebase | solo en modo firebase |
| FIREBASE_PROJECT_ID | id del proyecto | solo en modo firebase |
| DB_RUTA | `datos/nexflow.db` | fichero SQLite |
| MINUTOS_INACTIVIDAD | `15` | minutos sin tocar la app antes de cerrar la sesion (se puede cambiar en Ajustes) |
| GOOGLE_CLIENT_ID | id del cliente OAuth de escritorio | para vincular la cuenta con Google |
| GOOGLE_CLIENT_SECRET | secreto de ese cliente | para vincular la cuenta con Google |

El `.env` esta en el `.gitignore`, asi las claves nunca se suben al repositorio

## Modo Firebase (paso a paso)

1. Entra en https://console.firebase.google.com y crea un proyecto
2. *Authentication > Comenzar > Correo electronico/contrasena* y activalo
3. *Firestore Database > Crear base de datos*, modo produccion, ubicacion europea
4. En *Firestore > Reglas* pega el contenido de `firebase/firestore.rules` y pulsa *Publicar*
5. En *Configuracion del proyecto > General* copia la *Clave de API web* y el *ID del proyecto* en el `.env` y pon `MODO_DATOS=firebase`
6. En VS Code pulsa F5 y elige **Preparar Firebase**: crea las 5 cuentas de prueba (todas como Cliente, porque las reglas no dejan registrarse con otro rol)
7. En *Firestore > usuarios* abre el documento de `admin@nexflow.es` y cambia el campo `rol` a `ADMIN`
8. Vuelve a lanzar **Preparar Firebase**: entra como ese admin y pone a cada cuenta su rol
9. Arranca la app con **NexFlow Core**

Con un proyecto de Firebase nuevo solo hace falta repetir estos pasos y cambiar las dos claves del `.env`

En modo Firebase las contrasenas las guarda Firebase Authentication y los perfiles van en la coleccion `usuarios` de Firestore. La tienda, los pedidos, las consultas y los flujos siguen en SQLite

Cuando un admin elimina a un usuario se borra su perfil de Firestore, y la proxima vez que ese usuario intenta entrar la app borra tambien su cuenta de Authentication y le avisa

## Ajustes (rueda dentada)

La rueda de arriba a la derecha abre los Ajustes, una ventana grande parecida a la de Discord: a la izquierda las categorias con un buscador y a la derecha la pagina de cada una. Se cierra con la X o con Esc. Pulsando la foto de perfil de arriba se abre directamente *Perfil*

| Categoria | Que se puede hacer |
|---|---|
| Mi cuenta | Ver nombre, correo y telefono (tapados hasta pulsar *Mostrar*), contrasena, estado de Google, rol, fecha de alta e ID de usuario |
| Perfil | Foto de perfil, alias, estado (Disponible, Ocupado, Ausente, Invisible), mensaje de estado, *Sobre mi* y color del perfil, con vista previa |
| Privacidad y datos | Donde se guarda cada dato, exportar mis datos a JSON, olvidar el correo recordado y como darse de baja |
| Dispositivos y sesiones | Este ordenador, ultimos inicios de sesion y actividad reciente |
| Apariencia | Tema oscuro o claro, color de acento (6 colores) y tamano de letra, con vista previa |
| Accesibilidad | Alto contraste y descripciones al pasar el raton |
| Notificaciones | Resumen de lo pendiente al entrar, aviso un minuto antes del cierre por inactividad y sonido |
| Sesion y seguridad | Minutos de inactividad, confirmar al cerrar sesion y recordar el correo |
| Idioma y hora | Formato de 24 o 12 horas y reloj en la barra de abajo |
| Avanzado | Pantalla de carga, abrir la carpeta de datos y restablecer los ajustes |
| Acerca de | Version, equipo y tecnologias |

Desde el login la rueda solo ensena los ajustes de la app (no hay sesion)

Donde se guarda: los ajustes en `datos/preferencias.properties` (cada ordenador los suyos) y el perfil personalizado (foto en 256x256, alias, estado...) en la tabla `perfiles` de SQLite, por el id del usuario, asi funciona igual en modo local y en modo Firebase

## Entrar con Google (sin contrasena)

1. Entra con tu correo y tu contrasena
2. Ve a *Mi perfil > Iniciar sesion con Google* y pulsa **Vincular con Google**
3. Se abre el navegador, eliges tu cuenta de Google y vuelves a la app
4. Desde entonces, en el login pulsa **Continuar con Google** y entras sin escribir la contrasena

Como funciona: la app abre la pagina de Google (OAuth 2.0 con PKCE), Google devuelve un codigo a un mini servidor de la app en `127.0.0.1`, la app lo cambia por un token de Google y se lo pasa a Firebase Authentication (`signInWithIdp`). Al vincular se manda tambien el token de la sesion, asi Firebase une la cuenta de Google al usuario. La app nunca ve la contrasena de Google

Para configurarlo en otro proyecto: *Firebase > Authentication > Metodo de acceso > Google > Habilitar*, y en *Google Cloud > Google Auth Platform > Clientes > Crear cliente* de tipo **App de escritorio**. El ID y el secreto van en `GOOGLE_CLIENT_ID` y `GOOGLE_CLIENT_SECRET` del `.env`

Solo funciona en modo Firebase. En modo local Mi perfil explica que no esta disponible

## Estructura

```
NexFlowCore
├── pom.xml                  librerias y version de Java
├── .env.example             plantilla de configuracion
├── ejecutar.bat             arranque con doble clic
├── firebase/firestore.rules reglas de seguridad de Firestore
├── dist/NexFlowCore.jar     app lista para ejecutar
├── CREDENCIALES.txt         cuentas de prueba con contrasena y rol
├── documentacion            memoria en PDF y Word
├── extras                   capturas sueltas y copia de seguridad (no hacen falta para que funcione)
└── src/main
    ├── java/com/easyautomation/nexflow
    │   ├── App.java             main
    │   ├── PrepararFirebase.java crea los usuarios de prueba en Firebase
    │   ├── config               lectura del .env y ajustes guardados (Preferencias)
    │   ├── modelo               Usuario, Perfil, Rol, Producto, Pedido, Ticket, Flujo
    │   ├── datos                SQLite, usuarios local y Firebase, Google OAuth, DAOs
    │   ├── servicio             permisos, validaciones, sesion y chat bot
    │   └── ui                   ventanas (login, principal, Ajustes), secciones y componentes
    └── resources/img            icono, logos (oscuro y claro) y gif de bienvenida
```

## Seguridad

- Contrasenas con BCrypt en modo local y con Firebase Authentication en modo Firebase, nunca en texto plano
- Validacion de todos los campos: vacios, formato de correo, telefono, contrasena fuerte (8 caracteres, mayuscula, minuscula y numero) y correos repetidos
- Bloqueo de 60 segundos despues de 5 intentos fallidos
- Cierre de sesion automatico por inactividad con cuenta atras en la barra de abajo
- El admin no puede borrarse ni cambiarse el rol a si mismo y siempre queda al menos un administrador
- Confirmacion antes de borrar, comprar o cerrar sesion
