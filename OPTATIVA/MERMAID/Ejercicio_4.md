## Ejercicio 4:

# Diagrama de flujo de una pila de red (modelo TCP/IP simplificado)
Temática: Pilas de protocolos de red.
Consigna: Crea un diagrama de flujo que muestre el recorrido de un paquete desde una aplicación hasta la transmisión por el medio físico, pasando por las capas de Aplicación, Transporte, Red y Enlace.

Pistas:

Puedes usar un diagrama de flujo vertical (flowchart TD) con nodos rectangulares para cada capa.

Añade flechas que indiquen la encapsulación (añadir cabeceras).

```mermaid
flowchart TD
    A[Capa de Aplicación: Datos] -->|+ Cabecera TCP/UDP| B[Capa de Transporte: Segmento]
    B -->|+ Cabecera IP| C[Capa de Red: Paquete]
    C -->|+ Cabecera y cola Ethernet| D[Capa de Enlace: Trama]
    D -->|Bits| E[(Medio físico)]
```