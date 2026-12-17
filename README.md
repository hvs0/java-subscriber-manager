# Java Subscriber Manager

A Swing desktop program for a small internet service provider. It records
subscribers, their plans and monthly fees, and totals the monthly revenue.

- Data is saved to `subscribers.csv` in the directory you start the program from.
- Standard library only.

## Requirements

- JDK 17 or newer

## Build and run

```sh
mkdir -p out
javac -d out src/*.java
java -cp out Main
```

## Files

- `src/SubscriberStore.java`: the subscriber model and CSV storage.
- `src/Main.java`: the Swing window.

## License

No license is granted. All rights are reserved by the author.
