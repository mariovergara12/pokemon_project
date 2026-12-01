# Pokémon Game

A console-based Pokémon battle game written in Java.

## Requirements

- Java Development Kit (JDK)
- Bash

## How to Run

Clone the repository and navigate to the project directory.

Run the game:

```bash
./run.sh
```

If you encounter a permission error, run:

```bash
chmod +x run.sh
```

Alternatively, you can also compile and run manually:

```bash
mkdir -p build
javac -d build *.java
java -cp build Main
```
