# Compilador para el "PokeLang"

Compilador completo para **PokeLang**, un lenguaje de programación de propósito general con una ligera temática *Pokémon*. Este proyecto fue desarrollado como trabajo final para la asignatura optativa de **Compiladores** del Grado en Ingeniería Informática. El trabajo fue realizado de forma **individual**.

El compilador es capaz de procesar código fuente escrito en PokeLang, realizar todas las fases de análisis (léxico, sintáctico y semántico), generar código intermedio (TAC - *Three Address Code*) y, finalmente, traducirlo a ensamblador para el microprocesador **Motorola 68000**, siendo compatible con el simulador **EASy68K**.

## Fases del Compilador

El proyecto implementa un pipeline de compilación completo dividido en las siguientes etapas:

1. **Análisis Léxico:** Implementado con **JFlex**. Se encarga de tokenizar el código fuente, reconociendo palabras clave, identificadores, literales y operadores.
2. **Análisis Sintáctico:** Implementado con **Java CUP**. Construye el Árbol de Sintaxis Abstracta (AST) a partir de los tokens, aplicando las reglas gramaticales definidas en `sintaxis.cup`.
3. **Análisis Semántico:** Recorre el AST para verificar la coherencia del programa. Utiliza una **Tabla de Símbolos** con soporte para ámbitos anidados (*scopes*), comprobación de tipos, existencia de variables y funciones, etc.
4. **Generación de Código Intermedio:** Traduce el AST a código de tres direcciones (TAC), una representación intermedia más sencilla de optimizar y traducir que el código fuente original.
5. **Generación de Código Ensamblador:** Traduce el TAC a ensamblador de Motorola 68000, gestionando registros, pila de llamadas a funciones y llamadas al sistema (a través de `TRAP #15` para E/S).

## Características del Lenguaje PokeLang

*   **Tipos de datos:** `int`, `float`, `bool` (también acepta `boolbasur`), `char` (también acepta `charmander`) y `void`.
*   **Declaración de funciones:** Se utiliza la palabra reservada `pika` o `pikachu` (ej. `pika int suma(int a, int b) { ... }`).
*   **Estructuras de control:** Bucles `while` y `for`, condicionales `if-else`.
*   **Entrada/Salida:** Instrucciones nativas `INPUT` y `OUTPUT`.
*   **Arrays:** Soporte para declaración estática y dinámica (con `new`), y acceso mediante corchetes `[]`.
*   **Gestión de errores:** El compilador incluye un sistema de recuperación de errores que informa de fallos léxicos, sintácticos y semánticos sin detener la compilación en el primer error, permitiendo al programador ver todos los problemas de una pasada.

## Estructura del Proyecto

El proyecto está desarrollado en Java (utilizando NetBeans) y sigue una estructura modular basada en las fases del compilador:

```text
.
└── compilador/
    ├── src/
    │   └── compilador/
    │       ├── Compiler.java           # Clase principal, orquesta las fases
    │       ├── lexico/
    │       │   └── lexico.flex         # Definición léxica (JFlex)
    │       ├── sintactico/
    │       │   ├── sintaxis.cup        # Gramática (Java CUP)
    │       │   ├── ASTNode.java        # Nodo base del AST
    │       │   ├── [*]Node.java        # Nodos específicos del AST (If, While, Assign...)
    │       │   └── ...
    │       ├── simbolos/
    │       │   ├── SymbolTable.java    # Tabla de símbolos con scopes anidados
    │       │   ├── Type.java           # Enum de tipos de datos
    │       │   └── [*]Symbol.java      # Símbolos (Var, Func, Const...)
    │       ├── intermedio/
    │       │   └── TACGenerator.java   # Generador de código de 3 direcciones
    │       └── ensamblador/
    │           └── TACToM68K.java      # Traductor de TAC a ensamblador 68K
    ├── CODE_IN/                        # Directorio de archivos fuente de entrada (.txt)
    │   ├── ok1.txt                     # Ejemplos válidos
    │   ├── mal1.txt                    # Ejemplos con errores
    │   └── ...
    └── CODE_OUT/                       # Directorio de artefactos generados
        ├── [nombre]_tokens.txt         # Salida del análisis léxico
        ├── [nombre]_symbolTable.txt    # Volcado de la tabla de símbolos
        ├── [nombre]_tac.txt            # Código intermedio TAC
        └── [nombre].X68                # Ensamblador para EASy68K
```

## Ejecución

### Requisitos previos
*   **Java JDK** (8 o superior).
*   **NetBeans** (recomendado, ya que el proyecto está configurado con Ant).
*   **EASy68K** (opcional, para ejecutar el ensamblador generado).

### Ejecución desde NetBeans
1. Abrir el proyecto en NetBeans.
2. Ejecutar la clase principal `Compilador.java` o `Compiler.java`.
3. El programa solicitará por consola el nombre de un archivo de prueba ubicado en la carpeta `CODE_IN/` (o se puede ejecutar con argumentos).
4. Los resultados (tokens, tabla de símbolos, TAC y ensamblador) se volcarán tanto por consola como en la carpeta `CODE_OUT/`.

### Ejecución por línea de comandos
Si se compila el proyecto a un `.jar`, se puede ejecutar de la siguiente manera:
```bash
java -jar Compilador.jar nombre_archivo.txt
```

## Detalles de Implementación

*   **Tabla de Símbolos:** Implementada como una pila de mapas (`Stack<Map<String, SymbolB>>`) para gestionar de manera sencilla los ámbitos (global, funciones, bucles, condicionales).
*   **Generación de TAC:** Utiliza un enfoque recursivo sobre los nodos del AST. Los temporales se nombran como `t0`, `t1`, etc., y las etiquetas como `L0`, `L1`, etc.
*   **Traducción a Ensamblador (M68K):** El traductor (`TACToM68K`) hace un preprocesado para identificar variables y arrays globales, separa el código de las funciones del flujo principal (`START`), y realiza una traducción instrucción por instrucción. Gestiona los registros de datos (D0-D7), registros de dirección (A0-A6) y la pila del sistema para las llamadas a funciones.

## Tecnologías y Herramientas

*   **Lenguaje:** Java
*   **Generador Léxico:** JFlex
*   **Generador Sintáctico:** Java CUP (Constructor of Useful Parsers)
*   **Ensamblador Objetivo:** Motorola 68000 (vía EASy68K)
*   **Entorno de Desarrollo:** NetBeans / Ant