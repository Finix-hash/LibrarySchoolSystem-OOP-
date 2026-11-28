# Library School System (OOP)

Console-based library management system written in Java, split into layers:

| Package   | Responsibility                          |
|-----------|-----------------------------------------|
| `Console` | Entry point (`Main`) and menus          |
| `Logic`   | Features (add/remove/search, borrowing) |
| `Data`    | File storage (`FileHandler`)            |
| `model`   | `Book`, `LibraryMember` and subclasses  |

Data is stored in plain text files in the project root: `staff.txt`, `books.txt`, `members.txt`, `borrows.txt`.

## Requirements

- **JDK 21 or newer** (developed and tested on JDK 27)
- **Apache Maven 3.9+** (tested on 3.10.2)

## Build and run with Maven

Run all commands from the project root — the `.txt` data files are read relative to the working directory.

```bash
mvn compile        # compile into target/classes
mvn exec:java      # run the app (main class: Console.Main, set in pom.xml)
mvn package        # build target/library-school-system-oop-1.0.0.jar
```

The jar is not self-contained; run it against the compiled classes:

```bash
java -cp target/classes Console.Main
```

### If the build fails with "release version 21 not supported"

Maven is using a JDK older than 21. Point `JAVA_HOME` at a 21+ JDK first, then rerun:

```bash
set JAVA_HOME=C:\Program Files\Java\jdk-27.0.1.1   # cmd
export JAVA_HOME="/c/Program Files/Java/jdk-27.0.1.1"   # Git Bash
```

## Run and debug in VS Code

1. Install the **Extension Pack for Java**.
2. Open the project folder (the one containing `pom.xml`).
3. Open `Console/Main.java` and press `F5` (or Debug). Breakpoints work normally.

If the Java extension runs on an older JDK, set in your user settings:

```json
"java.jdt.ls.java.home": "C:\\Program Files\\Java\\jdk-27.0.1.1",
"java.configuration.runtimes": [
    { "name": "JavaSE-21", "path": "C:\\Program Files\\Java\\jdk-27.0.1.1", "default": true }
]
```