# Java Subscriber Manager

A Swing desktop program for a small internet service provider. It records subscribers, their plans and monthly fees, and shows the total monthly revenue.

## Project structure

```
java-subscriber-manager/
├── pom.xml
├── README.md
└── src/main/java/com/hvs0/subscribermanager/
    ├── Main.java              # Swing window
    └── SubscriberStore.java   # subscriber model and CSV storage
```

## Requirements

- JDK 17 or newer (JDK 21 was used for testing)
- Maven 3.6 or newer (optional; the build also works with plain `javac`)

## Build

With Maven (produces `target/java-subscriber-manager-1.0.0.jar`):

```sh
mvn clean package
```

Without Maven, compile the sources into an `out` folder:

```sh
mkdir -p out
javac -d out src/main/java/com/hvs0/subscribermanager/*.java
```

## Run

With the jar built by Maven:

```sh
java -jar target/java-subscriber-manager-1.0.0.jar
```

Or from the compiled `out` folder:

```sh
java -cp out com.hvs0.subscribermanager.Main
```

Fill in the name, plan and monthly fee, then press **Add**. Select a row and press **Remove selected** to delete a subscriber. Every change is saved to `subscribers.csv` in the folder you start the program from, and loaded again next time.

## Notes

- The main class is `com.hvs0.subscribermanager.Main`. It is set in `pom.xml` so the jar starts on its own.
- Standard library only. There are no external dependencies.

## License

No license is granted. All rights are reserved by the author.
