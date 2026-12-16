## Ejercicio 3:

# Diagrama ER para un sistema de biblioteca
Temática: Modelado de bases de datos.
Consigna: Representa las entidades Libro, Autor y Préstamo con sus atributos principales y las relaciones entre ellas. Un libro puede tener varios autores, y un préstamo está asociado a un libro y a un usuario.

Pistas:

Usa ||--o{ para relaciones "uno a muchos".

Incluye claves primarias (PK) y foráneas (FK).

```mermaid
erDiagram
    AUTOR ||--o{ LIBRO_AUTOR : escribe
    LIBRO ||--o{ LIBRO_AUTOR : tiene
    LIBRO ||--o{ PRESTAMO : "se presta en"
    USUARIO ||--o{ PRESTAMO : realiza

    LIBRO {
        int id_libro PK
        string titulo
        string isbn
        int anio_publicacion
    }
    AUTOR {
        int id_autor PK
        string nombre
        string nacionalidad
    }
    LIBRO_AUTOR {
        int id_libro PK, FK
        int id_autor PK, FK
    }
    USUARIO {
        int id_usuario PK
        string nombre
        string email
    }
    PRESTAMO {
        int id_prestamo PK
        int id_libro FK
        int id_usuario FK
        date fecha_prestamo
        date fecha_devolucion
    }
```