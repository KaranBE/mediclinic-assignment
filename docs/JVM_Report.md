# JVM Architecture Report

## 1. Overview

The **Java Virtual Machine (JVM)** is a virtual machine that provides a runtime environment to execute Java bytecode. It is the cornerstone of Java's platform independence. The JVM is responsible for loading, verifying, and executing compiled `.class` files.

```
┌─────────────────────────────────────────────────┐
│                Java Source Code (.java)          │
│                      │                           │
│               javac (Compiler)                   │
│                      │                           │
│              Bytecode (.class)                   │
│                      │                           │
│         ┌────────────▼────────────┐              │
│         │     Java Virtual Machine│              │
│         │  ┌───────────────────┐  │              │
│         │  │   Class Loader    │  │              │
│         │  └────────┬──────────┘  │              │
│         │  ┌────────▼──────────┐  │              │
│         │  │ Runtime Data Areas│  │              │
│         │  └────────┬──────────┘  │              │
│         │  ┌────────▼──────────┐  │              │
│         │  │ Execution Engine  │  │              │
│         │  └───────────────────┘  │              │
│         └─────────────────────────┘              │
└─────────────────────────────────────────────────┘
```

---

## 2. Class Loader Subsystem

The Class Loader is responsible for dynamically loading Java classes into the JVM at runtime.

### 2.1 Phases of Class Loading

| Phase           | Description                                                                 |
|-----------------|-----------------------------------------------------------------------------|
| **Loading**     | Reads the `.class` file and generates a `Class` object in the Method Area.  |
| **Linking**     | Verification (bytecode integrity), Preparation (default values), Resolution (symbolic → direct references). |
| **Initialization** | Executes static initializers and `static {}` blocks.                     |

### 2.2 Types of Class Loaders

1. **Bootstrap ClassLoader** — Loads core Java classes (`java.lang`, `java.util`) from `rt.jar`. Written in native code (C/C++).
2. **Extension (Platform) ClassLoader** — Loads classes from `jre/lib/ext` or `java.ext.dirs`.
3. **Application (System) ClassLoader** — Loads classes from the application classpath (`-cp` or `CLASSPATH`).

### 2.3 Delegation Model

Class loaders follow the **Parent Delegation Model**: a child loader delegates to its parent before attempting to load a class itself. This prevents duplicate class definitions and ensures core classes are always loaded by the Bootstrap loader.

```
Bootstrap ClassLoader
      ▲
      │ delegates
Extension ClassLoader
      ▲
      │ delegates
Application ClassLoader
      ▲
      │ delegates
Custom ClassLoader (if any)
```

---

## 3. Runtime Data Areas

When the JVM starts, it allocates memory into several distinct regions:

### 3.1 Heap

- **Shared** across all threads.
- Stores **all object instances** and arrays.
- Managed by the **Garbage Collector** (GC).
- Divided into:
  - **Young Generation** (Eden + Survivor spaces) — short-lived objects.
  - **Old Generation (Tenured)** — long-lived objects promoted from Young Gen.
- Configured via `-Xms` (initial) and `-Xmx` (maximum) flags.

### 3.2 Stack (JVM Stack)

- **Per-thread** — each thread gets its own stack.
- Stores **stack frames**, one per method invocation. Each frame contains:
  - **Local Variables Array** — method parameters and local variables.
  - **Operand Stack** — workspace for intermediate computations.
  - **Frame Data** — reference to the constant pool, exception table, return address.
- Throws `StackOverflowError` if recursion is too deep.
- Size configured via `-Xss`.

### 3.3 Method Area (Metaspace in Java 8+)

- **Shared** across all threads.
- Stores **class-level data**: class structures, method metadata, field info, constant pool, static variables.
- In Java 8+ this is called **Metaspace** and uses native memory (not heap).
- Configured via `-XX:MetaspaceSize` and `-XX:MaxMetaspaceSize`.

### 3.4 PC (Program Counter) Register

- **Per-thread**.
- Holds the **address of the current instruction** being executed.
- For native methods, the PC register is undefined.

### 3.5 Native Method Stack

- **Per-thread**.
- Supports execution of **native (non-Java) methods** via JNI (Java Native Interface).

```
┌──────────────────────────────────────────────┐
│              Runtime Data Areas              │
│                                              │
│  ┌──────────┐  ┌──────────┐  ┌───────────┐  │
│  │   Heap   │  │  Method  │  │  Native   │  │
│  │ (shared) │  │   Area   │  │  Method   │  │
│  │          │  │ (shared) │  │  Stacks   │  │
│  └──────────┘  └──────────┘  └───────────┘  │
│                                              │
│  Per Thread:                                 │
│  ┌──────┐  ┌──────┐  ┌──────┐               │
│  │Stack │  │Stack │  │Stack │  ...           │
│  │  +PC │  │  +PC │  │  +PC │               │
│  └──────┘  └──────┘  └──────┘               │
└──────────────────────────────────────────────┘
```

---

## 4. Execution Engine

The Execution Engine reads bytecode and converts it into machine-level instructions.

### 4.1 Interpreter

- Reads and executes bytecode instructions **one at a time**.
- **Fast startup** but **slow overall** for frequently executed code.
- No optimization is applied.

### 4.2 JIT (Just-In-Time) Compiler

- Identifies **hot spots** — frequently executed methods/loops.
- Compiles entire methods to **native machine code** at runtime.
- Cached compiled code is reused, making subsequent calls much faster.
- Sub-components:
  - **C1 Compiler** — quick compilation, basic optimizations (client).
  - **C2 Compiler** — aggressive optimizations, slower compilation (server).
  - **Tiered Compilation** (default) — starts with C1, promotes hot code to C2.

### 4.3 JIT vs Interpreter Comparison

| Aspect             | Interpreter                  | JIT Compiler                     |
|--------------------|------------------------------|----------------------------------|
| **Speed**          | Slower for repeated code     | Much faster for hot code         |
| **Startup Time**   | Fast                         | Slight delay (compilation cost)  |
| **Memory**         | Low                          | Higher (caches native code)      |
| **Optimization**   | None                         | Inlining, loop unrolling, etc.   |
| **When Used**      | Cold code, first execution   | Hot methods after threshold hits |

### 4.4 Garbage Collector

Part of the Execution Engine, the GC automatically reclaims memory from unreachable objects. Common collectors:
- **Serial GC** — single-threaded, for small apps.
- **Parallel GC** — multi-threaded, throughput-oriented.
- **G1 GC** (default in Java 9+) — region-based, balances throughput and latency.
- **ZGC / Shenandoah** — ultra-low-latency collectors.

---

## 5. "Write Once, Run Anywhere" (WORA)

### How It Works

1. **Compilation**: Java source code (`.java`) is compiled by `javac` into **platform-independent bytecode** (`.class` files), not native machine code.
2. **Execution**: The JVM on each target platform interprets/compiles the bytecode into platform-specific machine code.
3. **Abstraction**: The JVM acts as an **abstraction layer** between bytecode and the underlying OS/hardware.

### Why It Works

- The **bytecode is standardized** — the same `.class` file runs on any compliant JVM.
- Each platform (Windows, macOS, Linux, etc.) has its **own JVM implementation** that handles the actual native translation.
- System-level operations (file I/O, threading) are abstracted by the Java standard library.

### Practical Example

```
Developer's Machine (Windows):
  HelloWorld.java  →  javac  →  HelloWorld.class (bytecode)

Deployment Targets:
  Windows JVM  →  executes HelloWorld.class  ✓
  Linux JVM    →  executes HelloWorld.class  ✓
  macOS JVM    →  executes HelloWorld.class  ✓
```

### Limitations

- Minor behavioral differences can exist (e.g., file path separators, line endings).
- Native code (JNI) breaks portability.
- GUI frameworks (AWT/Swing) may render differently across platforms.

---

## 6. Summary

| Component             | Purpose                                                      |
|-----------------------|--------------------------------------------------------------|
| **Class Loader**      | Loads, links, and initializes classes dynamically            |
| **Heap**              | Stores all object instances (shared, GC-managed)             |
| **Stack**             | Per-thread method call frames and local variables            |
| **Method Area**       | Class metadata, static variables, constant pool (shared)     |
| **PC Register**       | Tracks current instruction per thread                        |
| **Interpreter**       | Executes bytecode line-by-line                               |
| **JIT Compiler**      | Compiles hot code to native for performance                  |
| **Garbage Collector** | Automatic memory reclamation                                 |
| **WORA**              | Platform-independent bytecode runs on any JVM implementation |
