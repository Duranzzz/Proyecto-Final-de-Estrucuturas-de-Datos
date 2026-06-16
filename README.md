# Sistema de Gestión de Turnos Bancarios

**Grupo 1** — Estructura de Datos

| Rol | Integrante |
|---|---|
| Líder | Oliva Blanco Jesús Benjamín |
| Integrante | Arnez Pocomani Marcos |
| Integrante | Cartagena Ajuacho Josué Rinaldi |
| Integrante | Durán Cuenca Leonardo |

---

## Descripción

Sistema de gestión de turnos para atención presencial bancaria. Soporta tres tipos de tickets (General, Preferencial y Cambio de Moneda) con reglas de prioridad configurables. Implementado en Java puro con interfaz gráfica opcional (Swing).

---

## Estructura del Proyecto

```
SistemaBancario/
├── src/                        ← Código fuente
│   ├── Ticket.java             ← Modelo de datos del turno
│   ├── Node.java               ← Nodo de la lista enlazada
│   ├── ColaLista.java          ← Estructura de datos (Cola + Lista)
│   ├── SistemaBancario.java    ← Lógica de negocio y reglas de prioridad
│   ├── VentanaBancaria.java    ← Interfaz gráfica (Swing)
│   └── Main.java               ← Punto de entrada (Modo Gráfico / Consola)
├── docs/                       ← Documentación
│   ├── informe_tecnico.md      ← Justificaciones de diseño y análisis
│   └── diagramas.md            ← Diagramas de clases, flujo y arquitectura
├── enunciado_original.txt      ← Enunciado original del proyecto
├── run.bat                     ← Ejecutar en Windows (doble clic)
├── run.sh                      ← Ejecutar en Linux / macOS
└── README.md                   ← Este archivo
```

---

## Cómo Ejecutar

### Opción 1: Desde un IDE (IntelliJ, Eclipse, VS Code)
Abrir la carpeta del proyecto, configurar `src/` como directorio de fuentes y ejecutar `Main.java`.

### Opción 2: Desde la terminal

**Windows:**
```
run.bat
```
O doble clic sobre `run.bat`.

**Linux / macOS:**
```bash
chmod +x run.sh
./run.sh
```

### Opción 3: Compilación manual
```bash
mkdir -p bin
javac -d bin src/*.java
java -cp bin SistemaBancario.Main
```

---

## Requisitos

- **Java JDK 8** o superior (cualquier distribución: Oracle, OpenJDK, Adoptium, etc.).
- Compatible con **Windows**, **Linux** y **macOS**.
