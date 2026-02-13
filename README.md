# 🏥 MediTrack — Medical Clinic Management System

A comprehensive console-based medical clinic management application built with **Java 21**, demonstrating core OOP principles, design patterns, and advanced Java features.

---

## 📋 Table of Contents

- [Features](#-features)
- [Project Structure](#-project-structure)
- [Setup & Run](#-setup--run)
- [OOP Concepts Demonstrated](#-oop-concepts-demonstrated)
- [Design Patterns](#-design-patterns)
- [Bonus Features](#-bonus-features)
- [Testing](#-testing)
- [Documentation](#-documentation)

---

## ✨ Features

- **Patient Management** — Add, view, update, delete, search patients
- **Doctor Management** — Full CRUD with specialization-based filtering
- **Appointment System** — Book, view, cancel appointments with slot management
- **Billing System** — Generate bills with tax calculation, multiple bill types
- **AI Doctor Recommendation** — Rule-based symptom → specialization mapping
- **Data Persistence** — CSV-based save/load with `--loadData` CLI support
- **Analytics Dashboard** — Appointments per doctor, fee statistics, revenue tracking

---

## 📁 Project Structure

```
mediclinic/
├── pom.xml
├── docs/
│   ├── Setup_Instructions.md          # Environment setup guide
│   └── JVM_Report.md                  # JVM architecture report
└── src/main/java/com/airtribe/meditrack/
    ├── Main.java                      # Menu-driven console UI
    ├── constants/
    │   └── Constants.java             # App-wide constants, static block
    ├── entity/
    │   ├── MedicalEntity.java         # Abstract base class
    │   ├── Person.java                # Base person class
    │   ├── Doctor.java                # Extends Person, implements Searchable
    │   ├── Patient.java               # Extends Person, Cloneable (deep copy)
    │   ├── Appointment.java           # Cloneable with deep copy
    │   ├── Bill.java                  # Implements Payable
    │   ├── BillSummary.java           # Immutable class
    │   ├── Specialization.java        # Enum
    │   └── AppointmentStatus.java     # Enum
    ├── exception/
    │   ├── AppointmentNotFoundException.java
    │   └── InvalidDataException.java
    ├── interfaces/
    │   ├── Searchable.java            # Interface + default method
    │   └── Payable.java               # Interface + default applyTax
    ├── service/
    │   ├── DoctorService.java         # CRUD + Streams analytics
    │   ├── PatientService.java        # CRUD + overloaded search
    │   ├── AppointmentService.java    # CRUD + Observer pattern
    │   ├── BillingService.java        # Billing + BillSummary
    │   ├── BillFactory.java           # Factory pattern
    │   ├── AppointmentObserver.java   # Observer interface
    │   └── ConsoleNotifier.java       # Observer implementation
    ├── util/
    │   ├── Validator.java             # Centralized validation
    │   ├── DateUtil.java              # java.time helpers
    │   ├── IdGenerator.java           # Singleton (eager + lazy)
    │   ├── DataStore.java             # Generic storage <T>
    │   ├── CSVUtil.java               # File I/O with try-with-resources
    │   └── AIHelper.java              # Rule-based doctor recommendation
    └── test/
        └── TestRunner.java            # Manual test harness (57 tests)
```

---

## 🚀 Setup & Run

### Prerequisites

- **Java JDK 17+** (tested with Java 21)

### Compile

```bash
javac -d out -sourcepath src/main/java src/main/java/com/airtribe/meditrack/**/*.java
```

### Run the Application

```bash
java -cp out com.airtribe.meditrack.Main
```

### Run with Persisted Data

```bash
java -cp out com.airtribe.meditrack.Main --loadData
```

### Run Tests

```bash
java -cp out com.airtribe.meditrack.test.TestRunner
```

> For detailed setup instructions (JDK installation, IDE setup), see [`docs/Setup_Instructions.md`](docs/Setup_Instructions.md).

---

## 🎯 OOP Concepts Demonstrated

| Concept | Implementation |
|---|---|
| **Encapsulation** | Private fields + getters/setters in all entities; centralized `Validator` |
| **Inheritance** | `MedicalEntity` → `Person` → `Doctor`/`Patient`; `super()`, `this()`, constructor chaining |
| **Polymorphism** | Overloaded `searchPatient()` by ID/name/age; overridden `generateBill()` with dynamic dispatch |
| **Abstraction** | `MedicalEntity` abstract class; `Searchable` and `Payable` interfaces with default methods |
| **Deep Copy** | `Patient.clone()` and `Appointment.clone()` with deep-copied nested objects |
| **Immutability** | `BillSummary` — final class, final fields, no setters, thread-safe |
| **Enums** | `Specialization` (8 values), `AppointmentStatus` (4 values) |
| **Static Blocks** | Config initialization in `Constants`, `MedicalEntity`, `Person`, `IdGenerator` |
| **Generics** | `DataStore<T>` — type-safe storage with CRUD and lambda filtering |
| **Primitive Casting** | Widening/narrowing demos in `Person.getAgeAsDouble()` / `getAgeAsByte()` |

---

## 🏗 Design Patterns

| Pattern | Class | Description |
|---|---|---|
| **Singleton** | `IdGenerator` | Eager (`INSTANCE`) + Lazy (`LazyHolder`) with `AtomicInteger` |
| **Factory** | `BillFactory` | Creates Consultation/Procedure/FollowUp bills |
| **Observer** | `AppointmentObserver` / `ConsoleNotifier` | Notifications on appointment changes |

---

## 🌟 Bonus Features

### A. File I/O & Persistence
- `CSVUtil` saves/loads Doctors, Patients, Appointments as CSV
- `try-with-resources` for safe resource management
- `--loadData` CLI argument to restore persisted data on startup

### B. Design Patterns
- Singleton, Factory, and Observer patterns (see table above)

### C. AI Feature
- `AIHelper` maps symptoms → specializations (30+ symptom rules)
- Recommends matching doctors sorted by fee
- Suggests available appointment slots for upcoming days

### D. Java Streams & Lambdas
- Filter doctors by specialization
- Compute average/min/max consultation fees
- Group doctors by specialization
- Count appointments per doctor
- Revenue analytics

---

## 🧪 Testing

The `TestRunner` includes **57 manual tests** covering:

- Entity creation & validation
- Inheritance & polymorphism (overloading, overriding, dynamic dispatch)
- Deep vs shallow copy verification
- Immutability check (`BillSummary` class is final)
- Enum behavior
- Singleton identity
- Generic `DataStore<T>` operations
- Service CRUD operations
- Observer pattern notification
- Factory pattern bill creation
- Streams & Lambdas analytics
- AI Helper recommendations
- Static blocks & variables

**Result: ✅ 57 / 57 tests passed**

---

## 📚 Documentation

| Document | Description |
|---|---|
| [`docs/Setup_Instructions.md`](docs/Setup_Instructions.md) | JDK/Maven installation, build & run instructions |
| [`docs/JVM_Report.md`](docs/JVM_Report.md) | Class Loader, Runtime Data Areas, Execution Engine, JIT vs Interpreter, WORA |

---

## 👤 Author

**Karan** — Java Assignment for Airtribe

---

## 📄 License

This project is for educational purposes as part of the Airtribe Java course.
