# MediTrack — Setup Instructions

## Prerequisites

- **Operating System**: Windows 10/11, macOS, or Linux
- **Java Development Kit (JDK)**: Version 17 or higher
- **Apache Maven**: Version 3.8+

---

## Step 1: Install JDK 17

### Windows

1. Download the JDK 17 installer from [Oracle](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html) or [Adoptium](https://adoptium.net/).
2. Run the installer and follow the prompts.
3. Set the `JAVA_HOME` environment variable:
   - Open **System Properties** → **Advanced** → **Environment Variables**.
   - Under **System Variables**, click **New**:
     - Variable name: `JAVA_HOME`
     - Variable value: `C:\Program Files\Java\jdk-17` (adjust to your install path)
   - Edit the **Path** variable to append `%JAVA_HOME%\bin`.

### macOS

```bash
brew install openjdk@17
sudo ln -sfn /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk-17.jdk
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
```

### Linux (Ubuntu/Debian)

```bash
sudo apt update
sudo apt install openjdk-17-jdk
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
```

### Verify Installation

Open a terminal and run:

```bash
java -version
# Expected output:
# openjdk version "17.x.x" ...

javac -version
# Expected output:
# javac 17.x.x
```

**Screenshot Reference:**

```
C:\Users\karan> java -version
openjdk version "17.0.2" 2022-01-18
OpenJDK Runtime Environment (build 17.0.2+8-86)
OpenJDK 64-Bit Server VM (build 17.0.2+8-86, mixed mode, sharing)

C:\Users\karan> javac -version
javac 17.0.2
```

---

## Step 2: Install Apache Maven

### Windows

1. Download Maven from [https://maven.apache.org/download.cgi](https://maven.apache.org/download.cgi).
2. Extract to `C:\Program Files\Maven`.
3. Set environment variables:
   - `MAVEN_HOME` = `C:\Program Files\Maven\apache-maven-3.9.x`
   - Append `%MAVEN_HOME%\bin` to `Path`.

### macOS / Linux

```bash
# macOS
brew install maven

# Linux
sudo apt install maven
```

### Verify Installation

```bash
mvn -version
# Expected output:
# Apache Maven 3.9.x ...
# Java version: 17.x.x ...
```

---

## Step 3: Clone & Build the Project

```bash
cd c:\Users\karan\Downloads\mediclinic

# Compile the project
mvn compile

# Run the application
mvn exec:java -Dexec.mainClass="com.airtribe.meditrack.Main"

# Run with persisted data
mvn exec:java -Dexec.mainClass="com.airtribe.meditrack.Main" -Dexec.args="--loadData"

# Run manual tests
mvn exec:java -Dexec.mainClass="com.airtribe.meditrack.test.TestRunner"

# Package as JAR
mvn package
java -jar target/meditrack-1.0-SNAPSHOT.jar
```

---

## Step 4: Project Structure

```
mediclinic/
├── pom.xml
├── docs/
│   ├── Setup_Instructions.md
│   └── JVM_Report.md
└── src/main/java/com/airtribe/meditrack/
    ├── Main.java
    ├── entity/        — Person, Doctor, Patient, Appointment, Bill, BillSummary, Enums
    ├── service/       — DoctorService, PatientService, AppointmentService, BillingService
    ├── util/          — Validator, DateUtil, IdGenerator, CSVUtil, DataStore, AIHelper
    ├── exception/     — AppointmentNotFoundException, InvalidDataException
    ├── interfaces/    — Searchable, Payable
    ├── constants/     — Constants
    └── test/          — TestRunner
```

---

## IDE Setup (Optional)

### IntelliJ IDEA
1. Open IntelliJ → **File** → **Open** → select the `mediclinic` folder.
2. IntelliJ auto-detects `pom.xml` and imports as Maven project.
3. Set Project SDK to JDK 17 under **File** → **Project Structure**.

### VS Code
1. Install the **Extension Pack for Java**.
2. Open the `mediclinic` folder.
3. The Java extension auto-detects the Maven project.
