## Ejercicio 5:

# Diagrama de clases para un sistema de gestión de tareas
Temática: Diseño orientado a objetos.
Consigna: Diseña un diagrama de clases con las entidades Tarea (con atributos titulo, descripcion, completada y métodos marcarCompletada()) y Usuario (con nombre y email). Establece una relación de asociación: un usuario puede tener muchas tareas.

Pistas:

Usa classDiagram y define las clases con sus atributos y métodos.

La relación de uno a muchos se puede indicar con "1" --> "*".

```mermaid
classDiagram
    class Usuario {
        -String nombre
        -String email
    }
    class Tarea {
        -String titulo
        -String descripcion
        -boolean completada
        +marcarCompletada() void
    }
    Usuario "1" --> "*" Tarea : tiene
```