# Informe Técnico — Sistema de Gestión de Turnos Bancarios

**Grupo 1**

| Rol | Integrante |
|---|---|
| Líder | Oliva Blanco Jesús Benjamín |
| Integrante | Arnez Pocomani Marcos |
| Integrante | Cartagena Ajuacho Josué Rinaldi |
| Integrante | Durán Cuenca Leonardo |

---

## 1. Descripción del Problema

Un banco necesita un sistema para gestionar los turnos de atención presencial. A cada cliente que llega se le asigna un número de ticket consecutivo junto con un tipo de atención:

- **General**: utilizado por la mayoría de los clientes. Se atiende por orden de llegada.
- **Preferencial**: asignado a personas con discapacidad, embarazadas o adultos mayores. Se atienden antes que cualquier otro tipo, sin importar el orden de llegada.
- **Cambio de Moneda (MONEDA)**: servicio especializado que se atiende luego de cada dos tickets generales atendidos.

### Requisitos funcionales

1. Registrar la llegada de un cliente, generando automáticamente su número de ticket y registrando el tipo de atención solicitado.
2. Determinar cuál es el próximo ticket a atender, respetando las reglas de prioridad.
3. Mostrar el estado actual de la fila de espera, indicando número y tipo de cada ticket en orden de llegada.
4. Eliminar un ticket específico del sistema si el cliente decide retirarse antes de ser atendido.

---

## 2. Decisiones de Diseño

### 2.1. ¿Por qué ColaLista y no un Árbol Balanceado?

La siguiente tabla compara las complejidades temporales de ambas estructuras para las operaciones requeridas por el sistema:

| Operación | Árbol Balanceado (AVL / Red-Black) | ColaLista (nuestra implementación) | ¿Quién gana? |
|---|---|---|---|
| **Registrar** (insertar al final) | O(log n) | **O(1)** | ✅ ColaLista |
| **Atender** (desencolar del frente) | O(log n) | **O(1)** | ✅ ColaLista |
| **Mostrar** (recorrer todos) | O(n) | O(n) | Empate |
| **Eliminar por número** (búsqueda + remoción) | **O(log n)** | O(n) | ✅ Árbol |

La única operación donde un árbol balanceado supera a nuestra implementación es la **eliminación por número de ticket**, con O(log n) frente a O(n). Sin embargo, esta desventaja teórica se neutraliza por dos razones prácticas:

1. **Límite de 500 tickets simultáneos**: El sistema establece un máximo de 500 tickets activos al mismo tiempo. Este valor se define como medida de protección contra uso indebido o saturación del sistema, y también responde a la realidad operativa: es extremadamente inusual que un banco presencial tenga 500 personas esperando simultáneamente. Este límite es configurable y puede ajustarse según las necesidades de la implementación.
2. **Frecuencia de uso**: La eliminación de tickets (clientes que se retiran) es una operación poco frecuente comparada con registrar y atender, que son las operaciones dominantes del sistema y ambas corren en O(1).

**Conclusión**: Para este dominio específico, ColaLista ofrece mejor rendimiento en las operaciones más frecuentes (O(1) vs O(log n)) y su única desventaja (eliminación O(n)) es irrelevante dado el tamaño acotado de los datos. Además, un árbol balanceado introduce complejidad de implementación innecesaria (rotaciones, rebalanceo) para un problema que se resuelve de forma más directa y eficiente con una cola enlazada.

### 2.2. Separación de `Ticket` y `Node`

Se optó por mantener `Ticket` y `Node` como clases independientes por razones de diseño orientado a objetos:

- **`Ticket`** es un modelo de datos puro: contiene únicamente la información del turno (número y tipo). No tiene conocimiento de la estructura que lo contiene.
- **`Node`** es un contenedor estructural: su única responsabilidad es enlazar un `Ticket` con el siguiente nodo de la lista.

Esta separación permite que `Ticket` sea reutilizable en cualquier estructura de datos futura (pila, árbol, tabla hash, arreglo, etc.) sin necesidad de modificar su definición. Si ambos conceptos estuvieran fusionados en una sola clase, cualquier cambio de estructura de datos obligaría a reescribir el modelo de datos.

### 2.3. ¿Por qué se llama `ColaLista`?

Una **cola pura (Queue)** solo permite dos operaciones: encolar al final y desencolar del frente (FIFO). Sin embargo, nuestro sistema requiere operaciones adicionales que rompen la definición estricta de cola:

- **`mostrar()`**: Recorrer todos los elementos sin desencolarlos.
- **`remover(int numero)`**: Eliminar un elemento arbitrario en cualquier posición.
- **`obtener(int numero)`**: Buscar un elemento sin extraerlo.

Estas operaciones son propias de una **lista enlazada**, no de una cola. Por lo tanto, el nombre **`ColaLista`** reconoce explícitamente esta dualidad: opera como cola en su uso principal (FIFO para registrar y atender), pero posee capacidades de lista enlazada para las operaciones complementarias.

---

## 3. Arquitectura del Sistema

El sistema se compone de 5 clases organizadas en 3 capas:

| Capa | Clases | Responsabilidad |
|---|---|---|
| **Modelo de Datos** | `Ticket`, `Node` | Representan la información y la estructura de enlace |
| **Lógica de Negocio** | `ColaLista`, `SistemaBancario` | Implementan las operaciones y las reglas de prioridad |
| **Presentación** | `Main`, `VentanaBancaria` | Interfaz de usuario (consola o ventana gráfica con Swing) |

La capa de presentación (`VentanaBancaria`) es una adición opcional que no altera ni depende del funcionamiento interno del sistema. El proyecto funciona completamente en modo consola sin ella.

---

## 4. Reglas de Atención (Método `atender()`)

El método `atender()` de `SistemaBancario` implementa las siguientes reglas de prioridad en orden:

1. **Prioridad absoluta**: Si hay tickets preferenciales en espera, siempre se atiende uno primero.
2. **Regla de rotación**: Si ya se atendieron 2 tickets generales consecutivos y hay tickets de cambio de moneda en espera, se atiende un ticket de cambio de moneda y se reinicia el contador.
3. **Continuidad general**: Si no hay preferenciales ni aplica la regla de rotación, se atiende un ticket general.
4. **Fallback**: Si solo quedan tickets de cambio de moneda (sin generales ni preferenciales), se atienden directamente.

---

## 5. Método `mostrar()` — Algoritmo de Mezcla Ordenada

El método `mostrar()` necesita imprimir todos los tickets de las 3 colas en **orden de llegada** (por número de ticket ascendente). Como los tickets están distribuidos en 3 colas separadas pero cada una está internamente ordenada por número (porque se asignan secuencialmente), se utiliza un algoritmo similar al paso de **mezcla (merge)** de MergeSort:

1. Se mantienen 3 punteros auxiliares (uno por cola).
2. En cada iteración, se comparan los tickets al frente de cada puntero.
3. Se imprime el ticket con el número menor (el más antiguo).
4. Se avanza el puntero de la cola correspondiente.
5. Se repite hasta que los 3 punteros sean `null`.

Este enfoque es **no destructivo**: no desencola elementos, solo recorre las colas usando punteros temporales.
