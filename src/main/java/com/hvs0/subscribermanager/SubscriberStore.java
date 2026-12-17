package com.hvs0.subscribermanager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Keeps internet service subscribers in memory and saves them to a CSV file.
 *
 * <p>Each line of the file holds one subscriber as
 * {@code id,name,plan,monthlyFee}. Names must not contain commas.
 */
public class SubscriberStore {

    /** One subscriber on a service plan. */
    public record Subscriber(int id, String name, String plan, int monthlyFee) {
        String toCsv() {
            return id + "," + name + "," + plan + "," + monthlyFee;
        }

        static Subscriber fromCsv(String line) {
            String[] parts = line.split(",");
            if (parts.length != 4) {
                throw new IllegalArgumentException("Bad line: " + line);
            }
            return new Subscriber(Integer.parseInt(parts[0].trim()), parts[1].trim(),
                    parts[2].trim(), Integer.parseInt(parts[3].trim()));
        }
    }

    private final Path file;
    private final List<Subscriber> subscribers = new ArrayList<>();

    /**
     * Opens the store at {@code file}, loading any subscribers already saved there.
     */
    public SubscriberStore(Path file) throws IOException {
        this.file = file;
        if (Files.exists(file)) {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (!line.isBlank()) {
                    subscribers.add(Subscriber.fromCsv(line));
                }
            }
        }
    }

    /** Adds a subscriber with the next free id and saves the file. */
    public Subscriber add(String name, String plan, int monthlyFee) throws IOException {
        if (name.isBlank() || name.contains(",") || plan.contains(",")) {
            throw new IllegalArgumentException("Name and plan must not be blank or contain commas");
        }
        if (monthlyFee < 0) {
            throw new IllegalArgumentException("Monthly fee cannot be negative");
        }
        int id = subscribers.stream().mapToInt(Subscriber::id).max().orElse(0) + 1;
        Subscriber s = new Subscriber(id, name, plan, monthlyFee);
        subscribers.add(s);
        save();
        return s;
    }

    /** Removes the subscriber with the given id and saves the file. */
    public boolean remove(int id) throws IOException {
        boolean removed = subscribers.removeIf(s -> s.id() == id);
        if (removed) {
            save();
        }
        return removed;
    }

    public Optional<Subscriber> find(int id) {
        return subscribers.stream().filter(s -> s.id() == id).findFirst();
    }

    /** Returns an unmodifiable copy of all subscribers. */
    public List<Subscriber> all() {
        return List.copyOf(subscribers);
    }

    /** Sum of the monthly fees of all subscribers. */
    public long monthlyRevenue() {
        return subscribers.stream().mapToLong(Subscriber::monthlyFee).sum();
    }

    private void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Subscriber s : subscribers) {
            lines.add(s.toCsv());
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }
}
