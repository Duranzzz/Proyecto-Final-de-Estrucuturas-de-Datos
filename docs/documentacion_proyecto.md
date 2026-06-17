# Sistema de Gestión de Turnos Bancarios

## Documentación General del Proyecto Final — Estructura de Datos

---

| Rol | Integrante |
|---|---|
| **Líder** | Oliva Blanco Jesús Benjamín |
| Integrante | Arnez Pocomani Marcos |
| Integrante | Cartagena Ajuacho Josué Rinaldi |
| Integrante | Durán Cuenca Leonardo |

---

## Tabla de Contenidos

1. [Objetivos](#1-objetivos)
2. [Descripción del Problema](#2-descripción-del-problema)
3. [Análisis Funcional](#3-análisis-funcional)
4. [Arquitectura del Sistema](#4-arquitectura-del-sistema)
5. [Descripción Detallada de Clases](#5-descripción-detallada-de-clases)
6. [Estructura de Datos: ColaLista](#6-estructura-de-datos-colalista)
7. [Algoritmos Principales](#7-algoritmos-principales)
8. [Justificación Técnica](#8-justificación-técnica)
9. [Capa de Presentación](#9-capa-de-presentación)
10. [Ejecución del Proyecto](#10-ejecución-del-proyecto)
11. [Conclusiones](#11-conclusiones)
12. [Referencias](#12-referencias)

---

## 1. Objetivos

### 1.1. Objetivo General

Diseñar e implementar un sistema de gestión de turnos bancarios en Java que administre tres tipos de tickets con reglas de prioridad específicas, utilizando una estructura de datos personalizada basada en colas y listas enlazadas simples.

### 1.2. Objetivos Específicos

1. Implementar una estructura de datos híbrida (`ColaLista`) que combine las propiedades FIFO de una cola con las capacidades de recorrido y remoción arbitraria de una lista enlazada simple.
2. Diseñar un algoritmo de atención por prioridad que respete la jerarquía: Preferencial > Rotación con Cambio de Moneda > General.
3. Desarrollar un algoritmo de mezcla ordenada (merge) que permita visualizar todos los tickets de tres colas separadas en un solo listado ordenado por orden de llegada.
4. Aplicar principios de diseño orientado a objetos separando el modelo de datos (`Ticket`) del contenedor estructural (`Node`) para garantizar la reutilizabilidad del modelo.
5. Construir una arquitectura en tres capas (Modelo, Lógica, Presentación) que permita extender la interfaz de usuario sin modificar la lógica de negocio.

---

## 2. Descripción del Problema

### 2.1. Contexto

Un banco de atención presencial requiere un sistema automatizado para gestionar los turnos de sus clientes. Al llegar, cada cliente recibe un número de ticket consecutivo y selecciona el tipo de servicio que necesita. El sistema debe determinar el orden de atención respetando reglas de prioridad predefinidas.

### 2.2. Tipos de Ticket

| Tipo | Descripción | Regla de atención |
|---|---|---|
| **General** | Servicio estándar para la mayoría de clientes. | Orden de llegada (FIFO). Se atienden normalmente. |
| **Preferencial** | Para personas con discapacidad, embarazo o adultos mayores. | **Prioridad absoluta**: se atiende antes que cualquier otro tipo. |
| **Cambio de Moneda** | Servicio especializado de cambio de divisas. | Se atiende **cada 2 tickets generales** atendidos, si hay alguno en espera. |

### 2.3. Enunciado Original

> _"Un banco desea implementar un sistema para la gestión de turnos de atención presencial. A cada cliente que llega se le asigna un número de ticket consecutivo junto con un tipo de atención [...] Registrar la llegada de un cliente, generando automáticamente su número de ticket y registrando el tipo de atención solicitado. Determinar cuál es el próximo ticket a ser atendido, respetando las reglas de prioridad. Mostrar el estado actual de la fila de espera. Eliminar un ticket específico del sistema."_

---

## 3. Análisis Funcional

### 3.1. Requisitos Funcionales

| ID | Requisito | Entrada | Salida | Complejidad |
|---|---|---|---|---|
| RF-01 | **Registrar** la llegada de un cliente | Tipo de atención (`String`) | Ticket generado con número y tipo | O(1) |
| RF-02 | **Atender** al próximo cliente según prioridad | Ninguna | Ticket desencolado (el atendido) | O(1) |
| RF-03 | **Mostrar** el estado de la fila completa en orden de llegada | Ninguna | Listado impreso en consola | O(n) |
| RF-04 | **Eliminar** un ticket si el cliente se retira | Número de ticket (`int`) | Ticket eliminado o `null` | O(n) |

### 3.2. Diagrama de Casos de Uso

```mermaid
flowchart LR
    U((Cliente)) --> R["RF-01: Registrar ticket"]
    U --> E["RF-04: Retirar ticket"]

    O((Operador)) --> A["RF-02: Atender siguiente"]
    O --> M["RF-03: Mostrar fila"]
    O --> E
```

### 3.3. Restricciones del Sistema

- **Límite de tickets simultáneos**: 500 tickets activos como máximo. Este valor es configurable y actúa como medida de protección contra saturación o uso indebido. En la práctica, es extremadamente inusual que un banco presencial tenga 500 personas esperando simultáneamente; este límite puede ajustarse según las necesidades de cada implementación.
- **Numeración consecutiva**: El generador de números nunca retrocede, aun cuando se eliminan tickets. Esto garantiza un identificador único e irrepetible por sesión.
- **Compatibilidad**: Java 8+. El código utiliza expresiones lambda (disponibles desde Java 8).

---

## 4. Arquitectura del Sistema

### 4.1. Arquitectura en 3 Capas

El sistema se organiza en tres capas con dependencias estrictamente descendentes: cada capa solo conoce a la inmediatamente inferior.

```mermaid
flowchart TB
    subgraph "Capa de Presentación"
        M["Main.java<br/>(selector de modo)"]
        V["VentanaBancaria.java<br/>(interfaz gráfica Swing)"]
        CON["Modo Consola<br/>(terminal interactiva)"]
    end

    subgraph "Capa de Lógica de Negocio"
        SB["SistemaBancario.java<br/>(reglas de prioridad)"]
        CL["ColaLista.java<br/>(estructura de datos)"]
    end

    subgraph "Capa de Modelo de Datos"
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

### 4.2. Tabla de Componentes

| Capa | Clase | Responsabilidad |
|---|---|---|
| **Modelo de Datos** | `Ticket` | Almacena la información del turno: número y tipo. |
| **Modelo de Datos** | `Node` | Contenedor estructural que enlaza un `Ticket` con el siguiente nodo. |
| **Lógica de Negocio** | `ColaLista` | Estructura de datos híbrida: cola + lista enlazada. Operaciones CRUD. |
| **Lógica de Negocio** | `SistemaBancario` | Orquesta 3 instancias de `ColaLista`, aplica reglas de prioridad. |
| **Presentación** | `Main` | Punto de entrada. Permite elegir modo consola o modo gráfico. |
| **Presentación** | `VentanaBancaria` | Interfaz gráfica con Java Swing. **Opcional**: el sistema funciona 100% en consola sin esta clase. |

### 4.3. Estructura de Archivos

```
SistemaBancario/
├── src/
│   ├── Ticket.java           # Modelo de datos
│   ├── Node.java             # Contenedor estructural
│   ├── ColaLista.java        # Estructura de datos (cola + lista)
│   ├── SistemaBancario.java  # Lógica de negocio y reglas de prioridad
│   ├── Main.java             # Punto de entrada del programa
│   └── VentanaBancaria.java  # Interfaz gráfica Swing (opcional)
├── docs/
│   ├── documentacion_proyecto.md  # Este documento
│   ├── informe_tecnico.md         # Informe técnico detallado
│   ├── diagramas.md               # Diagramas Mermaid
│   └── presentation/             # Presentación HTML interactiva
├── run.bat                        # Script de ejecución (Windows)
├── run.sh                         # Script de ejecución (Linux/macOS)
├── README.md                      # Instrucciones rápidas
└── enunciado_original.txt         # Enunciado del problema
```

---

## 5. Descripción Detallada de Clases

### 5.1. Diagrama de Clases

```mermaid
classDiagram
    direction LR

    class Ticket {
        -int numero
        -String tipo
        +Ticket(int, String)
        +getNumero() int
        +getTipo() String
        +setNumero(int)
        +setTipo(String)
    }

    class Node {
        -Node next
        -Ticket ticket
        +Node(Ticket)
        +getTicket() Ticket
        +setTicket(Ticket)
        +getNext() Node
        +setNext(Node)
    }

    class ColaLista {
        +Node first
        +Node last
        +ColaLista()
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
        -int generalesAtendidos
        +SistemaBancario()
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
    SistemaBancario --> ColaLista : general, preferencial, cambioMoneda
    SistemaBancario --> Ticket : crea y retorna
    VentanaBancaria --> SistemaBancario : usa
    Main --> SistemaBancario : modo consola
    Main --> VentanaBancaria : modo gráfico
```

### 5.2. Clase `Ticket`

**Tipo**: Modelo de datos puro (POJO).

| Atributo | Tipo | Descripción |
|---|---|---|
| `numero` | `int` | Identificador único y secuencial. Generado automáticamente por `SistemaBancario`. Nunca retrocede. |
| `tipo` | `String` | Tipo de atención: `"GENERAL"`, `"PREFERENCIAL"` o `"MONEDA"`. |

**Diseño**: `Ticket` no tiene referencia alguna a nodos, listas ni colas. Es un objeto de datos independiente de la estructura que lo contiene.

### 5.3. Clase `Node`

**Tipo**: Contenedor estructural para lista enlazada simple.

| Atributo | Tipo | Descripción |
|---|---|---|
| `ticket` | `Ticket` | El dato almacenado (referencia al ticket). |
| `next` | `Node` | Puntero al siguiente nodo en la lista, o `null` si es el último. |

**¿Por qué separar `Ticket` de `Node`?** Si `Ticket` contuviera el puntero `next` dentro de sí mismo, estaría permanentemente acoplado a la estructura de lista enlazada. Al separar ambos conceptos:

- `Ticket` es **reutilizable**: podría almacenarse mañana en un arreglo, una pila, un árbol, un `HashMap` o cualquier otra estructura sin modificar su definición.
- `Node` es **descartable**: su único propósito es servir como enlace dentro de la `ColaLista`. Si la estructura cambia, solo `Node` se modifica.

Este es un principio fundamental de diseño orientado a objetos: **Principio de Responsabilidad Única (SRP)**.

### 5.4. Clase `ColaLista`

Se describe en detalle en la [Sección 6](#6-estructura-de-datos-colalista).

### 5.5. Clase `SistemaBancario`

**Tipo**: Lógica de negocio. Orquestador principal.

| Atributo | Tipo | Descripción |
|---|---|---|
| `general` | `ColaLista` | Cola de tickets generales. |
| `preferencial` | `ColaLista` | Cola de tickets preferenciales. |
| `cambioMoneda` | `ColaLista` | Cola de tickets de cambio de moneda. |
| `generadorDeNumeros` | `int` | Contador secuencial para generar números de ticket (1, 2, 3...). |
| `cantidadTotal` | `int` | Número de tickets activos en todas las colas. |
| `cantidadMaxima` | `int` | Límite configurable (por defecto 500). |
| `generalesAtendidos` | `int` | Contador de tickets generales atendidos consecutivamente. |

**Métodos principales**: `registrar()`, `atender()`, `mostrar()`, `eliminar()`. Se detallan en la [Sección 7](#7-algoritmos-principales).

### 5.6. Clases de Presentación

- **`Main`**: Punto de entrada. Ofrece al usuario dos modos de operación: consola interactiva (terminal) o ventana gráfica (Swing).
- **`VentanaBancaria`**: Interfaz gráfica construida con Java Swing. Es una capa **completamente opcional** que no modifica ni extiende la lógica de `SistemaBancario`. Para obtener el estado de la fila sin alterar el código original, utiliza una técnica de interceptación de `System.out`: redirige temporalmente la salida estándar a un buffer de memoria, ejecuta `mostrar()`, captura el texto y restaura la salida original.

---

## 6. Estructura de Datos: ColaLista

### 6.1. ¿Qué es una ColaLista?

`ColaLista` es una estructura de datos **híbrida** que combina dos conceptos:

- **Cola (Queue)**: Permite encolar al final y desencolar del frente (FIFO).
- **Lista Enlazada Simple**: Permite recorrer todos los elementos, buscar por valor y remover nodos arbitrarios.

### 6.2. ¿Por qué se llama "ColaLista" y no simplemente "Cola"?

Una **cola pura** solo permite dos operaciones estrictas: `encolar` (insertar al final) y `desencolar` (extraer del frente). Sin embargo, el sistema bancario requiere operaciones que violan la definición formal de cola:

| Operación | ¿Es operación de Cola? | ¿Es operación de Lista? |
|---|---|---|
| `encolar(ticket)` | ✅ Sí | ✅ Sí |
| `desencolar()` | ✅ Sí | ✅ Sí |
| `obtener(numero)` — buscar sin extraer | ❌ No | ✅ Sí |
| `remover(numero)` — eliminar arbitrariamente | ❌ No | ✅ Sí |
| `estaVacio()` | ✅ Sí | ✅ Sí |

Al nombrarla **ColaLista** reconocemos explícitamente esta dualidad: opera como cola en su uso principal (registrar y atender son FIFO), pero posee las capacidades de recorrido y remoción arbitraria de una lista enlazada.

### 6.3. Representación Visual

```
first                                            last
  │                                                │
  ▼                                                ▼
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│ Ticket #1   │───>│ Ticket #2   │───>│ Ticket #3   │───> null
│ (GENERAL)   │    │ (PREF)      │    │ (MONEDA)    │
└─────────────┘    └─────────────┘    └─────────────┘
    Node 1             Node 2             Node 3
```

**Punteros**:
- `first`: apunta al **frente** de la cola (siguiente en ser desencolado).
- `last`: apunta al **final** de la cola (donde se insertan nuevos nodos).

### 6.4. Descripción de Métodos

#### `estaVacio()` — O(1)

Retorna `true` si `first == null`. No hay nodos en la cola.

#### `encolar(Ticket ticket)` — O(1)

Inserta un nuevo nodo al **final** de la cola.

```
Caso 1 — Cola vacía:
    first = last = newNode

Caso 2 — Cola con elementos:
    last.next = newNode
    last = newNode
```

No requiere recorrido. Acceso directo al final via puntero `last`.

#### `desencolar()` — O(1)

Extrae y retorna el ticket del **frente** de la cola.

```py
ticket = first.ticket
first = first.next
Si first == null → last = null (la cola quedó vacía)
return ticket
```

No requiere recorrido. Acceso directo al frente via puntero `first`.

#### `obtener(int numero)` — O(n)

Busca un ticket por su número **sin extraerlo**. Recorre la lista desde `first` hasta encontrar coincidencia o llegar a `null`.

```py
aux = first
while aux != null:
    if aux.ticket.numero == numero → return aux.ticket
    aux = aux.next
return null
```

#### `remover(int numero)` — O(n)

Busca y elimina un nodo con el número de ticket especificado. Utiliza dos punteros (`actual` y `anterior`) para mantener el enlace de la lista al remover:

```py
actual = first, anterior = null
while actual != null:
    if actual.ticket.numero == numero:
        if anterior == null:
            first = actual.next          // Era el primero
        else:
            anterior.next = actual.next  // Saltar el nodo
        return actual.ticket
    anterior = actual
    actual = actual.next
return null
```

**Diagrama de remoción** (eliminando Ticket #2):

```
ANTES:
  [#1] → [#2] → [#3] → null

DURANTE (anterior=#1, actual=#2):
  anterior.next = actual.next

DESPUÉS:
  [#1] ────────> [#3] → null
```

---

## 7. Algoritmos Principales

### 7.1. `registrar(String tipo)` — O(1)

Crea un ticket nuevo y lo encola en la cola correspondiente según su tipo.

```mermaid
flowchart TD
    A["registrar(tipo)"] --> B{"¿cantidadTotal >= cantidadMaxima?"}
    B -- Sí --> C["RuntimeException: Cantidad máxima sobrepasada"]
    B -- No --> D["generadorDeNumeros++\ncantidadTotal++\nCrear nuevo Ticket"]
    D --> E{"¿tipo?"}
    E -- PREFERENCIAL --> F["preferencial.encolar(ticket)"]
    E -- MONEDA --> G["cambioMoneda.encolar(ticket)"]
    E -- GENERAL --> H["general.encolar(ticket)"]
    E -- Otro --> I["RuntimeException: Tipo de ticket inválido"]
    F --> J["Retornar ticket"]
    G --> J
    H --> J

    style C fill:#f44336,color:#fff
    style I fill:#f44336,color:#fff
    style J fill:#4CAF50,color:#fff
```

**Complejidad**: O(1) porque `encolar()` es O(1) en `ColaLista`.

### 7.2. `atender()` — O(1)

Determina el próximo ticket a atender aplicando las reglas de prioridad en cascada.

```mermaid
flowchart TD
    A["atender()"] --> B{"¿Todas las colas vacías?"}
    B -- Sí --> C["RuntimeException: Sin tickets por atender"]
    B -- No --> D["cantidadTotal--"]
    D --> E{"¿Cola preferencial NO vacía?"}
    E -- Sí --> F["Desencolar PREFERENCIAL y retornar"]
    E -- No --> G{"¿generalesAtendidos >= 2\nY cola moneda NO vacía?"}
    G -- Sí --> H["Reiniciar generalesAtendidos = 0\nDesencolar MONEDA y retornar"]
    G -- No --> I{"¿Cola general NO vacía?"}
    I -- Sí --> J["generalesAtendidos++\nDesencolar GENERAL y retornar"]
    I -- No --> K["Desencolar MONEDA y retornar\n(fallback: solo quedan de moneda)"]

    style F fill:#E53935,color:#fff
    style H fill:#FF9800,color:#fff
    style J fill:#43A047,color:#fff
    style K fill:#FF9800,color:#fff
    style C fill:#757575,color:#fff
```

**Reglas de prioridad (en orden)**:

1. **Prioridad absoluta**: Si hay tickets preferenciales → atender preferencial.
2. **Regla de rotación**: Si `generalesAtendidos >= 2` y hay tickets de moneda → atender moneda y reiniciar contador.
3. **Continuidad general**: Si hay tickets generales → atender general e incrementar contador.
4. **Fallback**: Si solo quedan tickets de moneda → atenderlos directamente.

**Complejidad**: O(1) porque `desencolar()` es O(1) y todas las verificaciones son comparaciones simples.

### 7.3. `mostrar()` — O(n) — Algoritmo de Mezcla Ordenada

Los tickets están distribuidos en **3 colas separadas**, pero cada cola está internamente ordenada por número de ticket (ya que se asignan secuencialmente). Para imprimirlos en orden global de llegada, se utiliza un algoritmo análogo al paso de **mezcla (merge) de MergeSort**:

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

**Ejemplo de ejecución**:

```
Cola General:       [1, GEN] → [4, GEN] → null
Cola Preferencial:  [2, PREF] → [5, PREF] → null
Cola Moneda:        [3, MON] → null

Iteración 1: min(1, 2, 3) = 1 → Imprimir [1, GEN], avanzar auxGeneral
Iteración 2: min(4, 2, 3) = 2 → Imprimir [2, PREF], avanzar auxPreferencial
Iteración 3: min(4, 5, 3) = 3 → Imprimir [3, MON], avanzar auxCambioMoneda
Iteración 4: min(4, 5, -) = 4 → Imprimir [4, GEN], avanzar auxGeneral
Iteración 5: min(-, 5, -) = 5 → Imprimir [5, PREF], avanzar auxPreferencial

Resultado: [1, GEN] → [2, PREF] → [3, MON] → [4, GEN] → [5, PREF] → null
```

**Características**:
- **No destructivo**: No desencola elementos. Utiliza punteros auxiliares temporales.
- **Complejidad**: O(n) donde n = total de tickets en las 3 colas.
- **Método auxiliar `min()`**: Compara hasta 3 tickets (algunos pueden ser `null`) y retorna el de menor número.

### 7.4. `eliminar(int numero)` — O(n)

Busca un ticket por número en las tres colas y lo remueve.

```
Buscar en general.remover(numero) → si lo encuentra, retornar
Buscar en preferencial.remover(numero) → si lo encuentra, retornar
Buscar en cambioMoneda.remover(numero) → si lo encuentra, retornar
Retornar null (no existe en ninguna cola)
```

**Estrategia de búsqueda secuencial**: Como el cliente no indica el tipo de su ticket al retirarse, el sistema busca en las 3 colas en orden. Se detiene en la primera coincidencia gracias al `return` anticipado (short-circuit).

**Complejidad**: O(n) en el peor caso. La búsqueda recorre una, dos o las tres colas hasta encontrar el ticket.

---

## 8. Justificación Técnica

### 8.1. ¿Por qué ColaLista y no un Árbol Balanceado?

La siguiente tabla compara las complejidades temporales de un Árbol Balanceado (AVL / Red-Black Tree) contra nuestra implementación de `ColaLista` para las 4 operaciones requeridas:

| Operación | Árbol Balanceado (AVL / RB) | ColaLista (nuestra) | Ganador |
|---|---|---|---|
| **Registrar** (insertar) | O(log n) — requiere localizar posición + rebalanceo | **O(1)** — insertar al final con puntero `last` | ✅ **ColaLista** |
| **Atender** (desencolar) | O(log n) — extraer mínimo + rebalanceo | **O(1)** — desencolar del frente con puntero `first` | ✅ **ColaLista** |
| **Mostrar** (recorrer) | O(n) — recorrido in-order | O(n) — recorrido lineal con merge | **Empate** |
| **Eliminar por número** | **O(log n)** — búsqueda + remoción + rebalanceo | O(n) — búsqueda lineal | ✅ **Árbol** |

### 8.2. ¿Por qué O(n) en eliminar no es un problema?

La única operación donde un árbol balanceado supera a `ColaLista` es la **eliminación por número** (O(log n) vs O(n)). Esta desventaja teórica se neutraliza por tres razones:

#### 1. Límite práctico de 500 tickets

El sistema establece un máximo de 500 tickets simultáneos. En un contexto bancario presencial, es extraordinariamente inusual que haya 500 personas esperando al mismo tiempo. Con n acotado a un valor pequeño, la diferencia entre O(n) y O(log n) es **imperceptible** en tiempo de ejecución.

> **Nota**: Este límite es configurable. El valor de `cantidadMaxima` puede ajustarse según las necesidades de cada implementación sin afectar la lógica del sistema.

#### 2. Frecuencia de uso

| Operación | Frecuencia en uso real | Complejidad en ColaLista |
|---|---|---|
| Registrar | **Muy alta** (cada cliente que llega) | O(1) |
| Atender | **Muy alta** (cada cliente atendido) | O(1) |
| Mostrar | **Alta** (consulta frecuente) | O(n) |
| Eliminar | **Baja** (pocos clientes se retiran) | O(n) |

Las operaciones **dominantes** del sistema (registrar y atender) corren en O(1) con ColaLista y en O(log n) con un árbol. La operación más costosa (eliminar) es la menos frecuente.

#### 3. Complejidad de implementación

Un árbol balanceado (AVL o Red-Black) introduce:
- Rotaciones simples y dobles tras cada inserción/eliminación.
- Factor de balanceo o color de nodo como atributo adicional.
- Código significativamente más complejo sin beneficio proporcional para este dominio.

`ColaLista` resuelve el problema de forma **directa, clara y eficiente** sin la sobrecarga algorítmica ni la complejidad de mantenimiento de un árbol.

### 8.3. Principio de Responsabilidad Única (SRP)

La separación entre `Ticket` y `Node` no es accidental. Cada clase tiene una única responsabilidad:

```mermaid
flowchart LR
    T["Ticket\n(datos: número, tipo)"] -. "es contenido por" .-> N["Node\n(estructura: next)"]
    N -. "puede ser parte de" .-> CL["ColaLista"]
    T -. "podría estar en" .-> OTHER["Pila, Árbol,\nHashMap, Arreglo..."]

    style T fill:#2E7D32,color:#fff
    style N fill:#E65100,color:#fff
    style CL fill:#E65100,color:#fff
    style OTHER fill:#455A64,color:#fff
```

Si mañana el banco necesita una estructura diferente (ejemplo: un árbol para búsquedas más rápidas), solo habría que crear un nuevo contenedor (análogo a `Node`) y una nueva estructura (análoga a `ColaLista`). **`Ticket` no se modifica**. Esto es extensibilidad por diseño.

---

## 9. Capa de Presentación

### 9.1. Modo Consola

El modo consola presenta un menú interactivo en terminal que permite ejecutar las 4 operaciones. Después de cada acción, el sistema muestra automáticamente el estado actualizado de la fila.

```
==============================================
=== SISTEMA DE GESTIÓN DE TURNOS BANCARIOS ===
==============================================
1. Registrar Ticket General
2. Registrar Ticket Preferencial
3. Registrar Ticket de Cambio de Moneda
4. Atender al siguiente cliente
5. Eliminar un Ticket (Cliente se retira)
6. Salir
```

### 9.2. Modo Gráfico (Java Swing)

`VentanaBancaria` es una interfaz gráfica construida con Java Swing que encapsula las mismas 4 operaciones en botones. Es una **capa opcional** que no altera la lógica del sistema.

**Técnica de captura de `System.out`**: Para mostrar el estado de la fila en el área de texto de la ventana sin modificar `SistemaBancario.mostrar()` (que imprime a consola), la ventana utiliza la siguiente técnica:

1. Guarda la referencia original de `System.out`.
2. Redirige `System.out` a un `ByteArrayOutputStream` en memoria.
3. Invoca `sistema.mostrar()`, que imprime al buffer.
4. Captura el texto del buffer y lo muestra en el `JTextArea`.
5. Restaura `System.out` original.

Esta técnica es **no intrusiva**: no requiere modificar ni una línea del código de `SistemaBancario`.

---

## 10. Ejecución del Proyecto

### 10.1. Requisitos

- **Java JDK 8** o superior instalado.
- `javac` y `java` accesibles desde la línea de comandos (o usar los scripts incluidos).

### 10.2. Desde un IDE

1. Abrir el proyecto en cualquier IDE Java (IntelliJ, Eclipse, VS Code, NetBeans).
2. Marcar `src/` como directorio de fuentes.
3. Ejecutar `Main.java`.

### 10.3. Desde Terminal

```bash
# Compilar
mkdir -p bin
javac -d bin src/*.java

# Ejecutar
java -cp bin SistemaBancario.Main
```

### 10.4. Scripts de Ejecución

| Plataforma | Script | Uso |
|---|---|---|
| Windows | `run.bat` | Doble clic o ejecutar desde `cmd`. Auto-busca `javac` si no está en el PATH. |
| Linux / macOS | `run.sh` | Ejecutar `chmod +x run.sh && ./run.sh` desde la terminal. |

---

## 11. Conclusiones

1. **`ColaLista`** demostró ser la estructura más adecuada para este dominio: ofrece O(1) en las operaciones dominantes (registrar y atender) y su limitación en eliminación (O(n)) es irrelevante dado el tamaño acotado de los datos y la baja frecuencia de esa operación.

2. La **separación `Ticket`/`Node`** permite que el modelo de datos sea independiente de la estructura, facilitando extensiones futuras sin reescritura.

3. El **algoritmo de mezcla ordenada** en `mostrar()` permite visualizar el estado global del sistema a partir de 3 colas separadas sin destruir su contenido, aprovechando la propiedad de que cada cola está internamente ordenada por número de ticket.

4. La **arquitectura en 3 capas** con una capa de presentación opcional permite que el sistema sea evaluado y utilizado tanto en modo consola como en modo gráfico sin cambios en la lógica de negocio.

5. El **límite configurable de 500** tickets simultáneos actúa como medida de protección y es un valor razonable para un contexto bancario presencial real.

---

## 12. Referencias

1. **Cormen, T. H., Leiserson, C. E., Rivest, R. L., & Stein, C.** (2009). _Introduction to Algorithms_ (3rd ed.). MIT Press. — Capítulos 10 (Estructuras de datos elementales: listas enlazadas, colas) y 12-13 (Árboles de búsqueda binaria, árboles Red-Black).

2. **Goodrich, M. T., & Tamassia, R.** (2014). _Data Structures and Algorithms in Java_ (6th ed.). Wiley. — Capítulos 6 (Colas) y 11 (Árboles de búsqueda).

3. **Oracle Corporation.** _Java SE Documentation - Collections Framework_. Disponible en: https://docs.oracle.com/javase/8/docs/technotes/guides/collections/ — Referencia oficial de las interfaces `Queue` y `List` en Java.

4. **Oracle Corporation.** _Java SE Documentation - Swing (javax.swing)_. Disponible en: https://docs.oracle.com/javase/8/docs/api/javax/swing/package-summary.html — Documentación de la API de interfaz gráfica utilizada en `VentanaBancaria`.

5. **Martin, R. C.** (2003). _Agile Software Development: Principles, Patterns, and Practices_. Pearson. — Principio de Responsabilidad Única (SRP) y principios SOLID aplicados a la separación `Ticket`/`Node`.

6. **Sedgewick, R., & Wayne, K.** (2011). _Algorithms_ (4th ed.). Addison-Wesley. — Capítulo 2 (Sorting: MergeSort y su paso de mezcla, base del algoritmo `mostrar()`).

---

> **Nota**: Los diagramas de este documento están escritos en sintaxis [Mermaid](https://mermaid.js.org/) y se renderizan automáticamente en visualizadores compatibles (GitHub, GitLab, Obsidian, VS Code con extensión, etc.).
