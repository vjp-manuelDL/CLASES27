## Ejercicio 2:

# Diagrama de secuencia de una consulta a una API REST
Temática: Comunicaciones en una arquitectura cliente-servidor.
Consigna: Dibuja un diagrama de secuencia donde un cliente móvil solicita una lista de productos a un servidor API, el cual consulta una base de datos y devuelve la respuesta al cliente.

Pistas:

Define tres participantes: Cliente, API y BaseDatos.

Usa mensajes síncronos (->>) para peticiones y mensajes de respuesta (-->>) para las respuestas.

```mermaid
sequenceDiagram
    participant Cliente
    participant API
    participant BaseDatos

    Cliente->>API: GET /api/productos (solicita lista)
    API->>BaseDatos: SELECT * FROM productos
    BaseDatos-->>API: Registros de productos
    API-->>Cliente: 200 OK (Lista en JSON)
```