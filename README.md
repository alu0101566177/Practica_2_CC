# Práctica 2 — Máquina de Turing Multicinta

Este proyecto implementa una **Máquina de Turing Multicinta** (Multi-Tape Turing Machine) en **Java**, diseñada siguiendo los principios de la **Arquitectura Hexagonal**.

El objetivo es ofrecer una simulación flexible, extensible y desacoplada del modelo de cómputo teórico, permitiendo variar las fuentes de entrada, trazadores y estrategias de ejecución sin modificar el núcleo de dominio.

## Estructura del Proyecto

```
Practica_2_CC/
├── src/
│ ├── domain/ # Núcleo del dominio (Reglas de negocio)
│ │ ├── MultiTapeTuringMachine.java
│ │ ├── MultiTapeTransition.java
│ │ ├── Alphabet.java
│ │ ├── State.java
│ │ ├── Symbol.java
│ │ ├── Movement.java
│ │ └── exceptions/MaxSimulationSteps.java
│ │
│ ├── infrastructure/ # Adaptadores secundarios
│ │ ├── ConsoleTracer.java
│ │ ├── NoOpTracer.java
│ │ ├── MapTransitionProvider.java
│ │ └── FileMultiTapeTuringMachineReader.java
│ │
│ ├── interfaces/ # Puertos del dominio
│ │ ├── MultiTape.java
│ │ ├── MultiTapeTuringMachineReader.java
│ │ ├── TransitionProvider.java
│ │ └── Tracer.java
│ │
│ └── presenter/ # Capa de aplicación / orquestación
│ ├── ArgumentParser.java
│ └── App.java
│
├── inputs/ # Archivos de entrada de ejemplo
│ ├── Ejemplo_MT.txt
│ ├── Ejemplo2_MT.txt
│ ├── Bad_movement_MT.txt
│ ├── Bad_start_MT.txt
│ ├── Bad_blanco_MT.txt
│ └── Bad_not_blanco_MT.txt
│
├── compile.sh # Script de compilación
├── run.sh # Script de ejecución
└── build/ # Archivos .class generados
```

## Diseño Hexagonal

### **Dominio (Core)**

Contiene las clases fundamentales que definen el comportamiento de la máquina:

- **MultiTapeTuringMachine**: Representa la máquina de Turing multicinta. Coordina los estados, las transiciones y la simulación.
- **MultiTapeTransition**: Define las transiciones entre estados para múltiples cintas.
- **Alphabet**, **Symbol**, **State**, **Movement**: Modelos base que encapsulan la semántica del autómata.
- **MaxSimulationSteps**: Excepción de control para limitar la cantidad de pasos de simulación.

El dominio **no depende de ninguna tecnología externa**.

### **Interfaces (Ports)**

Define las abstracciones que el dominio utiliza:

- **MultiTape**: Interfaz que describe las operaciones sobre una cinta múltiple.
- **TransitionProvider**: Fuente de transiciones (por ejemplo, un mapa en memoria).
- **MultiTapeTuringMachineReader**: Lector de definiciones de máquinas desde diferentes fuentes (archivo, red, etc.).
- **Tracer**: Interfaz para observar la ejecución (logging, depuración, etc.).

### **Infraestructura (Adapters)**

Implementa las dependencias concretas del dominio:

- **FileMultiTapeTuringMachineReader**: Lee la definición de la máquina desde archivos `.txt`.
- **MapTransitionProvider**: Implementación en memoria del proveedor de transiciones.
- **ConsoleTracer**: Muestra el estado de la simulación en consola.
- **NoOpTracer**: Trazador vacío para ejecuciones silenciosas.

### **Presentador (Application Layer)**

Punto de entrada de la aplicación:

- **App**: Orquesta el flujo principal: parsea argumentos, carga la máquina y ejecuta la simulación.
- **ArgumentParser**: Maneja los parámetros de entrada (nombre del archivo, modo de traza, etc.).

## Funcionalidades Implementadas

- Lectura de máquinas de Turing multicinta desde archivo (`inputs/*.txt`)
- Validación del alfabeto, símbolos y estados
- Simulación paso a paso con límite de iteraciones
- Soporte para trazado por consola o ejecución silenciosa
- Manejo de errores comunes (movimientos inválidos, estados no definidos, cintas mal formadas)
- Arquitectura modular y extensible para añadir nuevas fuentes o trazadores

## Ejemplo de uso

Supongamos que tenemos un archivo de entrada:

```bash
inputs/Ejemplo_MT.txt
```

### Compilación

El script `compile.sh` compila todos los archivos fuente y genera las clases en `build/`:

```bash
./compile.sh
```

> Asegúrate de tener permisos de ejecución:
>
> ```bash
> chmod +x compile.sh run.sh
> ```

---

### Ejecución

El script `run.sh` ejecuta la simulación.
Por ejemplo:

```bash
./run.sh inputs/Ejemplo_MT.txt [--help] abbab 00101 [las cadenas que se quieran simular...]
# Para mas detalle ejecutar
./run.sh --help
```

Si el archivo es válido, verás la traza de ejecución de la máquina paso a paso.
En caso contrario, se mostrará un mensaje de error explicativo.
