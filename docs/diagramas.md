# Diagramas del Sistema — Gestión de Turnos Bancarios

## 1. Diagrama de Clases

```mermaid
classDiagram
    direction LR

    class Ticket {
        -int numero
        -String tipo
        +getNumero() int
        +getTipo() String
        +setNumero(int)
        +setTipo(String)
    }

    class Node {
        -Node next
        -Ticket ticket
        +getTicket() Ticket
        +setTicket(Ticket)
        +getNext() Node
        +setNext(Node)
    }

    class ColaLista {
        +Node first
        +Node last
        +estaVacio() boolean
        +encolar(Ticket)
        +desencolar() Ticket
        +obtener(int) Ticket
        +remover(int) Ticket
    }

    class SistemaBancario {
        -ColaLista general
        -ColaLista preferencial
        -ColaLista cambioMoneda
        -int generadorDeNumeros
        -int cantidadTotal
        -int cantidadMaxima
        -int generalesAtentidos
        +registrar(String) Ticket
        +atender() Ticket
        +mostrar()
        +eliminar(int) Ticket
        -min(Ticket, Ticket, Ticket) Ticket
    }

    class VentanaBancaria {
        -SistemaBancario sistema
        -JTextArea textAreaColas
        -JTextField textNumeroEliminar
        -registrarTicket(String)
        -atenderTicket()
        -eliminarTicket()
        -actualizarVista()
    }

    class Main {
        +main(String[])$
        -iniciarModoConsola(Scanner)$
    }

    Node --> Ticket : contiene
    ColaLista --> Node : first / last
    SistemaBancario --> ColaLista : general\npreferencial\ncambioMoneda
    SistemaBancario --> Ticket : crea y retorna
    VentanaBancaria --> SistemaBancario : usa
    Main --> SistemaBancario : modo consola
    Main --> VentanaBancaria : modo gráfico
```

---

## 2. Diagrama de Flujo — Método `atender()`

```mermaid
flowchart TD
    A["atender()"] --> B{"¿Todas las colas vacías?"}
    B -- Sí --> C["RuntimeException: Sin tickets por atender"]
    B -- No --> D["cantidadTotal--"]
    D --> E{"¿Cola preferencial NO vacía?"}
    E -- Sí --> F["Desencolar PREFERENCIAL y retornar"]
    E -- No --> G{"¿generalesAtendidos >= 2 Y cola moneda NO vacía?"}
    G -- Sí --> H["Reiniciar contador a 0\nDesencolar MONEDA y retornar"]
    G -- No --> I{"¿Cola general NO vacía?"}
    I -- Sí --> J["generalesAtendidos++\nDesencolar GENERAL y retornar"]
    I -- No --> K["Desencolar MONEDA y retornar\n(fallback: solo quedan de moneda)"]

    style F fill:#4CAF50,color:#fff
    style H fill:#FF9800,color:#fff
    style J fill:#2196F3,color:#fff
    style K fill:#FF9800,color:#fff
    style C fill:#f44336,color:#fff
```

---

## 3. Diagrama de Flujo — Método `mostrar()` (Mezcla Ordenada)

```mermaid
flowchart TD
    A["mostrar()"] --> B["Crear 3 punteros auxiliares:\nauxGeneral, auxCambioMoneda, auxPreferencial"]
    B --> C{"¿Algún puntero != null?"}
    C -- No --> D["Imprimir 'null' y terminar"]
    C -- Sí --> E["Obtener tickets de cada puntero\n(pueden ser null)"]
    E --> F["min(): encontrar el ticket\ncon número más bajo"]
    F --> G["Imprimir el ticket mínimo"]
    G --> H{"¿Tipo del mínimo?"}
    H -- PREFERENCIAL --> I["Avanzar auxPreferencial"]
    H -- MONEDA --> J["Avanzar auxCambioMoneda"]
    H -- GENERAL --> K["Avanzar auxGeneral"]
    I --> C
    J --> C
    K --> C

    style D fill:#9E9E9E,color:#fff
    style F fill:#673AB7,color:#fff
```

---

## 4. Diagrama de Flujo — Método `registrar(tipo)`

```mermaid
flowchart TD
    A["registrar(tipo)"] --> B{"¿cantidadTotal >= cantidadMaxima?"}
    B -- Sí --> C["RuntimeException:\nCantidad máxima sobrepasada"]
    B -- No --> D["generadorDeNumeros++\ncantidadTotal++\nCrear nuevo Ticket"]
    D --> E{"¿tipo?"}
    E -- PREFERENCIAL --> F["preferencial.encolar(ticket)"]
    E -- MONEDA --> G["cambioMoneda.encolar(ticket)"]
    E -- GENERAL --> H["general.encolar(ticket)"]
    E -- Otro --> I["RuntimeException:\nTipo de ticket inválido"]
    F --> J["Retornar ticket"]
    G --> J
    H --> J

    style C fill:#f44336,color:#fff
    style I fill:#f44336,color:#fff
    style J fill:#4CAF50,color:#fff
```

---

## 5. Arquitectura en Capas

```mermaid
flowchart TB
    subgraph Presentación
        M["Main.java\n(selector de modo)"]
        V["VentanaBancaria.java\n(interfaz gráfica Swing)"]
        CON["Modo Consola\n(terminal)"]
    end

    subgraph Lógica de Negocio
        SB["SistemaBancario.java\n(reglas de prioridad)"]
        CL["ColaLista.java\n(estructura de datos)"]
    end

    subgraph Modelo de Datos
        T["Ticket.java"]
        N["Node.java"]
    end

    M --> V
    M --> CON
    V --> SB
    CON --> SB
    SB --> CL
    CL --> N
    N --> T

    style M fill:#1565C0,color:#fff
    style V fill:#1565C0,color:#fff
    style CON fill:#1565C0,color:#fff
    style SB fill:#E65100,color:#fff
    style CL fill:#E65100,color:#fff
    style T fill:#2E7D32,color:#fff
    style N fill:#2E7D32,color:#fff
```
