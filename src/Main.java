import java.nio.file.Path;
import java.util.Scanner;

/**
 * Console front end for {@link SubscriberStore}. Data is saved to subscribers.csv
 * in the current directory.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        SubscriberStore store = new SubscriberStore(Path.of("subscribers.csv"));
        Scanner in = new Scanner(System.in);
        System.out.println("Internet subscriber manager");
        while (true) {
            System.out.println("\n1) Add  2) Remove  3) List  4) Monthly revenue  5) Quit");
            System.out.print("Choose: ");
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Name: ");
                        String name = in.nextLine();
                        System.out.print("Plan (e.g. 50Mbps): ");
                        String plan = in.nextLine();
                        System.out.print("Monthly fee: ");
                        int fee = Integer.parseInt(in.nextLine().trim());
                        SubscriberStore.Subscriber s = store.add(name.trim(), plan.trim(), fee);
                        System.out.println("Added subscriber #" + s.id());
                    }
                    case "2" -> {
                        System.out.print("Subscriber id: ");
                        int id = Integer.parseInt(in.nextLine().trim());
                        System.out.println(store.remove(id) ? "Removed." : "No subscriber with that id.");
                    }
                    case "3" -> store.all().forEach(s ->
                            System.out.printf("#%d  %-20s %-10s %d%n", s.id(), s.name(), s.plan(), s.monthlyFee()));
                    case "4" -> System.out.println("Monthly revenue: " + store.monthlyRevenue());
                    case "5" -> {
                        System.out.println("Goodbye.");
                        return;
                    }
                    default -> System.out.println("Unknown option.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: please enter a whole number.");
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
