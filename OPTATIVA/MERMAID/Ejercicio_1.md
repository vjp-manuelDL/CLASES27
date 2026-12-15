## Ejercicio 1

# Diagrama de flujo de un inicio de sesión
Temática: Flujo de ejecución en un programa.
Consigna: Crea un diagrama de flujo que represente el proceso de inicio de sesión de un usuario. Debe incluir: solicitud de credenciales, verificación de contraseña, y dos caminos posibles (acceso concedido o acceso denegado con mensaje de error).

Pistas:

Usa nodos de decisión (rombos {}) para la validación.

Emplea flechas etiquetadas (-->|Sí| y -->|No|) para las ramas.

```mermaid
flowchart TD
    A([Inicio]) --> B[/Solicitar credenciales/]
    B --> C{¿Credenciales válidas?}
    C -->|Sí| D[Conceder acceso al sistema]
    D --> E([Fin])
    C -->|No| F[Mostrar mensaje de error]
    F --> B
```